package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.ItemDAO;
import com.pharmacy.inventory.dao.PurchaseDAO;
import com.pharmacy.inventory.model.Item;
import com.pharmacy.inventory.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ServiceAuthorizationTest {

    @Test
    void purchaseApproval_isEnforcedInServiceNotJustSidebar() {
        PurchaseDAO purchaseDAO = mock(PurchaseDAO.class);
        User pharmacist = new User(3L, "Pharmacist", "pharmacist@pharmacy.com", "pharmacist");
        PurchaseService pharmacistService = new PurchaseService(purchaseDAO, () -> pharmacist);

        assertThrows(AuthorizationException.class, () -> pharmacistService.approveOrder(100L));
        assertThrows(AuthorizationException.class, () -> pharmacistService.rejectOrder(100L));
        verifyNoInteractions(purchaseDAO);

        User manager = new User(2L, "Manager", "manager@pharmacy.com", "manager");
        PurchaseService managerService = new PurchaseService(purchaseDAO, () -> manager);
        when(purchaseDAO.approveOrder(100L)).thenReturn(true);

        assertTrue(managerService.approveOrder(100L));
        verify(purchaseDAO).approveOrder(100L);
    }

    @Test
    void itemMutation_isDeniedForCashierInService() {
        ItemDAO itemDAO = mock(ItemDAO.class);
        User cashier = new User(4L, "Cashier", "cashier@pharmacy.com", "cashier");
        ItemService itemService = new ItemService(itemDAO, (a, t, r) -> {}, () -> cashier);

        assertThrows(AuthorizationException.class, () -> itemService.addItem(new Item()));
        assertThrows(AuthorizationException.class, () -> itemService.updateItem(new Item()));
        assertThrows(AuthorizationException.class, () -> itemService.removeItem(1));
        verifyNoInteractions(itemDAO);
    }
}
