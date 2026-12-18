package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.BatchRepository;
import com.pharmacy.inventory.dao.SalesRepository;
import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.Sale;
import com.pharmacy.inventory.model.SaleActivity;
import com.pharmacy.inventory.model.SaleItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;

/**
 * In-memory transactional stand-in for SalesRepository and BatchRepository used in tests.
 * Snapshots state on transaction entry and restores it on any RuntimeException.
 */
public class InMemoryPharmacyStore implements SalesRepository, BatchRepository, TransactionRunner {

    private long nextBatchId = 1;
    private int nextSaleId = 1;
    private long nextSaleItemId = 1;

    private final Map<Long, Batch> batches = new LinkedHashMap<>();
    private final Map<Integer, Sale> sales = new LinkedHashMap<>();
    private final List<SaleItem> saleItems = new ArrayList<>();

    public Batch addTestBatch(int itemId, String batchNumber, int qtyRemaining,
                              LocalDate expirationDate, String status, double purchasePrice, double sellingPrice) {
        Batch b = new Batch();
        b.setBatchId(nextBatchId++);
        b.setItemId(itemId);
        b.setBatchNumber(batchNumber);
        b.setQuantityReceived(qtyRemaining);
        b.setQuantityRemaining(qtyRemaining);
        b.setExpirationDate(expirationDate.toString());
        b.setStatus(status);
        b.setPurchasePrice(purchasePrice);
        b.setSellingPrice(sellingPrice);
        b.setReceivedDate(LocalDate.now().toString());
        batches.put(b.getBatchId(), copyBatch(b));
        return b;
    }

    public Batch getBatch(long batchId) {
        Batch b = batches.get(batchId);
        return b == null ? null : copyBatch(b);
    }

    public List<Sale> getAllSales() {
        List<Sale> copy = new ArrayList<>();
        for (Sale s : sales.values()) {
            copy.add(copySale(s));
        }
        return copy;
    }

    public List<SaleItem> getAllSaleItems() {
        List<SaleItem> copy = new ArrayList<>();
        for (SaleItem item : saleItems) {
            copy.add(copySaleItem(item));
        }
        return copy;
    }

    @Override
    public <T> T executeInTransaction(Supplier<T> action) {
        Map<Long, Batch> batchSnapshot = new LinkedHashMap<>();
        for (Map.Entry<Long, Batch> entry : batches.entrySet()) {
            batchSnapshot.put(entry.getKey(), copyBatch(entry.getValue()));
        }
        Map<Integer, Sale> saleSnapshot = new LinkedHashMap<>();
        for (Map.Entry<Integer, Sale> entry : sales.entrySet()) {
            saleSnapshot.put(entry.getKey(), copySale(entry.getValue()));
        }
        List<SaleItem> saleItemSnapshot = new ArrayList<>();
        for (SaleItem item : saleItems) {
            saleItemSnapshot.add(copySaleItem(item));
        }
        int savedNextSaleId = nextSaleId;
        long savedNextSaleItemId = nextSaleItemId;

        try {
            return action.get();
        } catch (RuntimeException ex) {
            batches.clear();
            batches.putAll(batchSnapshot);
            sales.clear();
            sales.putAll(saleSnapshot);
            saleItems.clear();
            saleItems.addAll(saleItemSnapshot);
            nextSaleId = savedNextSaleId;
            nextSaleItemId = savedNextSaleItemId;
            throw ex;
        }
    }

    @Override
    public long createSale(Long customerId, String paymentMethod, double totalAmount, double discount) {
        int id = nextSaleId++;
        Sale sale = new Sale();
        sale.setSaleId(id);
        sale.setCustomerId(customerId != null ? customerId.intValue() : 0);
        sale.setPaymentMethod(paymentMethod);
        sale.setTotalAmount(totalAmount);
        sale.setDiscount(discount);
        sale.setSaleDate(LocalDateTime.now());
        sales.put(id, sale);
        return id;
    }

    @Override
    public void insertSaleItem(SaleItem item) {
        SaleItem copy = copySaleItem(item);
        copy.setSaleItemId(nextSaleItemId++);
        saleItems.add(copy);
    }

    @Override
    public Sale findSaleById(int saleId) {
        Sale s = sales.get(saleId);
        return s == null ? null : copySale(s);
    }

    @Override
    public List<SaleItem> findSaleItemsBySaleId(int saleId) {
        List<SaleItem> result = new ArrayList<>();
        for (SaleItem item : saleItems) {
            if (item.getSaleId() == saleId) {
                result.add(copySaleItem(item));
            }
        }
        return result;
    }

    @Override
    public void markSaleVoided(int saleId) {
        Sale sale = sales.get(saleId);
        if (sale != null) {
            sale.setTotalAmount(0.0);
            sale.setDiscount(0.0);
        }
    }

    @Override
    public double getTodaysProfit() {
        return 0;
    }

    @Override
    public double getTodaysSalesRevenue() {
        return 0;
    }

    @Override
    public List<SaleActivity> getTodaysSalesDetails() {
        return List.of();
    }

    @Override
    public List<Sale> getSalesHistory() {
        return getAllSales();
    }

    @Override
    public List<SaleItem> getSaleItems(int saleId) {
        return findSaleItemsBySaleId(saleId);
    }

    @Override
    public boolean addBatch(Batch batch) {
        Batch copy = copyBatch(batch);
        copy.setBatchId(nextBatchId++);
        batches.put(copy.getBatchId(), copy);
        return true;
    }

    @Override
    public List<Batch> findAvailableBatchesFefo(int itemId, LocalDate today) {
        List<Batch> matches = new ArrayList<>();
        for (Batch b : batches.values()) {
            if (b.getItemId() == itemId
                    && b.getQuantityRemaining() > 0
                    && "active".equalsIgnoreCase(b.getStatus())
                    && b.getExpirationDate() != null
                    && LocalDate.parse(b.getExpirationDate()).isAfter(today)) {
                matches.add(copyBatch(b));
            }
        }
        matches.sort(Comparator.comparing(b -> LocalDate.parse(b.getExpirationDate())));
        return matches;
    }

    @Override
    public void decrementQuantity(long batchId, int quantity) {
        Batch batch = batches.get(batchId);
        if (batch == null || batch.getQuantityRemaining() < quantity) {
            throw new IllegalStateException("Insufficient quantity in batch " + batchId);
        }
        batch.setQuantityRemaining(batch.getQuantityRemaining() - quantity);
    }

    @Override
    public void incrementQuantity(long batchId, int quantity) {
        Batch batch = batches.get(batchId);
        if (batch != null) {
            batch.setQuantityRemaining(batch.getQuantityRemaining() + quantity);
        }
    }

    @Override
    public List<Batch> getLowStockBatches() {
        return List.of();
    }

    @Override
    public List<Batch> getExpiringBatches() {
        return List.of();
    }

    @Override
    public List<Batch> getBatchesByItem(int itemId) {
        return List.of();
    }

    private Batch copyBatch(Batch b) {
        Batch copy = new Batch();
        copy.setBatchId(b.getBatchId());
        copy.setBatchNumber(b.getBatchNumber());
        copy.setItemId(b.getItemId());
        copy.setQuantityReceived(b.getQuantityReceived());
        copy.setQuantityRemaining(b.getQuantityRemaining());
        copy.setManufacturedDate(b.getManufacturedDate());
        copy.setExpirationDate(b.getExpirationDate());
        copy.setPurchasePrice(b.getPurchasePrice());
        copy.setSellingPrice(b.getSellingPrice());
        copy.setStorageLocation(b.getStorageLocation());
        copy.setStatus(b.getStatus());
        copy.setReceivedDate(b.getReceivedDate());
        copy.setItemName(b.getItemName());
        return copy;
    }

    private Sale copySale(Sale s) {
        Sale copy = new Sale();
        copy.setSaleId(s.getSaleId());
        copy.setCustomerId(s.getCustomerId());
        copy.setTotalAmount(s.getTotalAmount());
        copy.setDiscount(s.getDiscount());
        copy.setPaymentMethod(s.getPaymentMethod());
        copy.setSaleDate(s.getSaleDate());
        copy.setCustomerName(s.getCustomerName());
        copy.setPaymentStatus(s.getPaymentStatus());
        return copy;
    }

    private SaleItem copySaleItem(SaleItem item) {
        SaleItem copy = new SaleItem(
                item.getSaleId(),
                item.getItemId(),
                item.getBatchId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
        copy.setSaleItemId(item.getSaleItemId());
        copy.setItemName(item.getItemName());
        return copy;
    }
}
