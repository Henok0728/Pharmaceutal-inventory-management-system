package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.BatchRepository;
import com.pharmacy.inventory.dao.SalesRepository;
import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.Sale;
import com.pharmacy.inventory.model.SaleActivity;
import com.pharmacy.inventory.model.SaleItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

@Service
public class SalesService {

    private static final Set<String> ALLOWED_PAYMENT_METHODS = Set.of("cash", "card", "insurance");

    private final SalesRepository salesRepository;
    private final BatchRepository batchRepository;
    private final TransactionRunner transactionRunner;
    private final AuditLogger auditLogger;
    private final CurrentUserProvider currentUserProvider;
    private final Supplier<LocalDate> todaySupplier;

    @Autowired
    public SalesService(SalesRepository salesRepository,
                        BatchRepository batchRepository,
                        TransactionRunner transactionRunner,
                        AuditLogger auditLogger,
                        CurrentUserProvider currentUserProvider) {
        this(salesRepository, batchRepository, transactionRunner, auditLogger, currentUserProvider, LocalDate::now);
    }

    public SalesService(SalesRepository salesRepository,
                        BatchRepository batchRepository,
                        TransactionRunner transactionRunner,
                        AuditLogger auditLogger,
                        CurrentUserProvider currentUserProvider,
                        Supplier<LocalDate> todaySupplier) {
        this.salesRepository = salesRepository;
        this.batchRepository = batchRepository;
        this.transactionRunner = transactionRunner;
        this.auditLogger = auditLogger;
        this.currentUserProvider = currentUserProvider;
        this.todaySupplier = todaySupplier;
    }

    public SaleResult executeSale(SaleCommand command) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager", "pharmacist", "cashier");
        validateCommand(command);

        double grossTotal = command.items().stream()
                .mapToDouble(line -> line.quantity() * line.unitPrice())
                .sum();
        double netTotal = grossTotal - command.discount();
        if (netTotal <= 0) {
            throw new IllegalArgumentException("Net sale total must be positive.");
        }

        String normalizedMethod = command.paymentMethod().trim().toLowerCase();

        return transactionRunner.executeInTransaction(() -> {
            long saleId = salesRepository.createSale(
                    command.customerId(),
                    normalizedMethod,
                    netTotal,
                    command.discount()
            );

            LocalDate today = todaySupplier.get();
            List<SaleItem> allocatedItems = new ArrayList<>();

            for (SaleCommand.SaleLine line : command.items()) {
                int qtyNeeded = line.quantity();
                List<Batch> batches = batchRepository.findAvailableBatchesFefo(line.itemId(), today);

                for (Batch batch : batches) {
                    if (qtyNeeded == 0) {
                        break;
                    }
                    int available = batch.getQuantityRemaining();
                    if (available <= 0) {
                        continue;
                    }
                    int take = Math.min(qtyNeeded, available);
                    batchRepository.decrementQuantity(batch.getBatchId(), take);

                    SaleItem saleItem = new SaleItem(
                            (int) saleId,
                            line.itemId(),
                            (int) batch.getBatchId(),
                            take,
                            line.unitPrice(),
                            take * line.unitPrice()
                    );
                    salesRepository.insertSaleItem(saleItem);
                    allocatedItems.add(saleItem);
                    qtyNeeded -= take;
                }

                if (qtyNeeded > 0) {
                    throw new InsufficientStockException(
                            "Insufficient unexpired stock for item ID: " + line.itemId());
                }
            }

            auditLogger.log("SALE_COMPLETED", "sales", (int) saleId);
            return new SaleResult(saleId, netTotal, List.copyOf(allocatedItems));
        });
    }

    public void voidSale(int saleId) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");

        transactionRunner.executeInTransaction(() -> {
            Sale sale = salesRepository.findSaleById(saleId);
            if (sale == null) {
                throw new IllegalArgumentException("Sale not found: " + saleId);
            }
            if (sale.getTotalAmount() == 0.0) {
                throw new IllegalStateException("Sale #" + saleId + " has already been voided.");
            }

            List<SaleItem> items = salesRepository.findSaleItemsBySaleId(saleId);
            for (SaleItem item : items) {
                batchRepository.incrementQuantity(item.getBatchId(), item.getQuantity());
            }

            salesRepository.markSaleVoided(saleId);
            auditLogger.log("SALE_VOIDED", "sales", saleId);
            return null;
        });
    }

    public double getTodaysProfit() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return salesRepository.getTodaysProfit();
    }

    public double getTodaysSalesRevenue() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return salesRepository.getTodaysSalesRevenue();
    }

    public List<SaleActivity> getTodaysSalesDetails() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return salesRepository.getTodaysSalesDetails();
    }

    public List<Sale> getSalesHistory() {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return salesRepository.getSalesHistory();
    }

    public List<SaleItem> getSaleItems(int saleId) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return salesRepository.getSaleItems(saleId);
    }

    private void validateCommand(SaleCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("SaleCommand must not be null.");
        }
        if (command.items().isEmpty()) {
            throw new IllegalArgumentException("Sale must contain at least one item.");
        }
        if (command.discount() < 0) {
            throw new IllegalArgumentException("Discount cannot be negative.");
        }
        if (command.paymentMethod() == null ||
                !ALLOWED_PAYMENT_METHODS.contains(command.paymentMethod().trim().toLowerCase())) {
            throw new IllegalArgumentException("Unsupported payment method: " + command.paymentMethod());
        }
    }
}
