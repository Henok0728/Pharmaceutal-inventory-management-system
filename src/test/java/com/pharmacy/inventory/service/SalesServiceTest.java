package com.pharmacy.inventory.service;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.Sale;
import com.pharmacy.inventory.model.SaleItem;
import com.pharmacy.inventory.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SalesServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    private InMemoryPharmacyStore store;
    private User activeUser;
    private SalesService salesService;

    @BeforeEach
    void setUp() {
        store = new InMemoryPharmacyStore();
        activeUser = new User(1L, "Counter Cashier", "cashier@pharmacy.com", "cashier");
        salesService = new SalesService(
                store,
                store,
                store,
                (action, table, recordId) -> {},
                () -> activeUser,
                () -> TODAY
        );
    }

    @Test
    void executeSale_splitsAcrossTwoBatchesInFefoOrder() {
        // Expired and damaged batches must be ignored by FEFO allocation
        Batch expired = store.addTestBatch(101, "B-EXP", 10, TODAY.minusDays(5), "active", 5.0, 10.0);
        Batch damaged = store.addTestBatch(101, "B-DMG", 10, TODAY.plusDays(30), "damaged", 5.0, 10.0);
        Batch soonest = store.addTestBatch(101, "B-SOON", 3, TODAY.plusDays(15), "active", 5.0, 10.0);
        Batch later = store.addTestBatch(101, "B-LATE", 5, TODAY.plusDays(90), "active", 5.0, 10.0);

        SaleCommand command = new SaleCommand(
                null,
                "cash",
                List.of(new SaleCommand.SaleLine(101, 5, 10.0))
        );

        SaleResult result = salesService.executeSale(command);

        assertEquals(50.0, result.totalAmount(), 0.001);
        assertEquals(2, result.allocatedItems().size());

        SaleItem first = result.allocatedItems().get(0);
        assertEquals((int) soonest.getBatchId(), first.getBatchId());
        assertEquals(3, first.getQuantity());
        assertEquals(30.0, first.getSubtotal(), 0.001);

        SaleItem second = result.allocatedItems().get(1);
        assertEquals((int) later.getBatchId(), second.getBatchId());
        assertEquals(2, second.getQuantity());
        assertEquals(20.0, second.getSubtotal(), 0.001);

        assertEquals(0, store.getBatch(soonest.getBatchId()).getQuantityRemaining());
        assertEquals(3, store.getBatch(later.getBatchId()).getQuantityRemaining());
        assertEquals(10, store.getBatch(expired.getBatchId()).getQuantityRemaining());
        assertEquals(10, store.getBatch(damaged.getBatchId()).getQuantityRemaining());
    }

    @Test
    void executeSale_rollsBackCompletelyWhenStockIsShort() {
        Batch item1Batch = store.addTestBatch(101, "B-101", 5, TODAY.plusDays(20), "active", 4.0, 8.0);
        Batch item2Batch = store.addTestBatch(102, "B-102", 2, TODAY.plusDays(20), "active", 6.0, 12.0);

        SaleCommand command = new SaleCommand(
                10L,
                "card",
                List.of(
                        new SaleCommand.SaleLine(101, 3, 8.0),
                        new SaleCommand.SaleLine(102, 4, 12.0) // Only 2 in stock
                )
        );

        assertThrows(InsufficientStockException.class, () -> salesService.executeSale(command));

        // Transaction rollback must restore item 101 stock and leave no persisted sales or sale items
        assertEquals(5, store.getBatch(item1Batch.getBatchId()).getQuantityRemaining());
        assertEquals(2, store.getBatch(item2Batch.getBatchId()).getQuantityRemaining());
        assertTrue(store.getAllSales().isEmpty());
        assertTrue(store.getAllSaleItems().isEmpty());
    }

    @Test
    void voidSale_restocksBatchesAndZerosTotalForManager() {
        Batch soonest = store.addTestBatch(101, "B-SOON", 3, TODAY.plusDays(15), "active", 5.0, 10.0);
        Batch later = store.addTestBatch(101, "B-LATE", 5, TODAY.plusDays(90), "active", 5.0, 10.0);

        SaleResult result = salesService.executeSale(new SaleCommand(
                null,
                "cash",
                List.of(new SaleCommand.SaleLine(101, 5, 10.0))
        ));
        assertEquals(0, store.getBatch(soonest.getBatchId()).getQuantityRemaining());
        assertEquals(3, store.getBatch(later.getBatchId()).getQuantityRemaining());

        activeUser = new User(2L, "Store Manager", "manager@pharmacy.com", "manager");
        salesService.voidSale((int) result.saleId());

        assertEquals(3, store.getBatch(soonest.getBatchId()).getQuantityRemaining());
        assertEquals(5, store.getBatch(later.getBatchId()).getQuantityRemaining());

        Sale voided = store.findSaleById((int) result.saleId());
        assertNotNull(voided);
        assertEquals(0.0, voided.getTotalAmount(), 0.001);

        // Voiding an already-voided sale must not restock batches a second time
        assertThrows(IllegalStateException.class, () -> salesService.voidSale((int) result.saleId()));
        assertEquals(3, store.getBatch(soonest.getBatchId()).getQuantityRemaining());
        assertEquals(5, store.getBatch(later.getBatchId()).getQuantityRemaining());
    }

    @Test
    void voidSale_isDeniedForCashierRoleInService() {
        Batch batch = store.addTestBatch(101, "B-101", 5, TODAY.plusDays(30), "active", 5.0, 10.0);
        SaleResult result = salesService.executeSale(new SaleCommand(
                null,
                "cash",
                List.of(new SaleCommand.SaleLine(101, 2, 10.0))
        ));

        // Cashier tries to void directly via service (bypassing sidebar hiding)
        assertThrows(AuthorizationException.class, () -> salesService.voidSale((int) result.saleId()));
        assertEquals(3, store.getBatch(batch.getBatchId()).getQuantityRemaining());
        assertEquals(20.0, store.findSaleById((int) result.saleId()).getTotalAmount(), 0.001);
    }

    @Test
    void executeSale_requiresAuthenticatedUser() {
        store.addTestBatch(101, "B-101", 5, TODAY.plusDays(30), "active", 5.0, 10.0);
        activeUser = null;

        SaleCommand command = new SaleCommand(null, "cash", List.of(new SaleCommand.SaleLine(101, 1, 10.0)));
        assertThrows(AuthorizationException.class, () -> salesService.executeSale(command));
    }
}
