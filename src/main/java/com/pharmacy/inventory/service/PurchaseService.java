package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.PurchaseDAO;
import com.pharmacy.inventory.model.PurchaseOrder;
import com.pharmacy.inventory.model.PurchaseOrderItem;
import com.pharmacy.inventory.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseDAO purchaseDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public PurchaseService(PurchaseDAO purchaseDAO, CurrentUserProvider currentUserProvider) {
        this.purchaseDAO = purchaseDAO;
        this.currentUserProvider = currentUserProvider;
    }

    public boolean createBulkPurchaseOrder(int supplierId, List<PurchaseOrderItem> items) {
        User currentUser = AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Purchase order must contain at least one item.");
        }
        return purchaseDAO.createBulkPurchaseOrder(supplierId, items, currentUser.getUserId(), currentUser.getRole());
    }

    public boolean approveOrder(long purchaseId) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return purchaseDAO.approveOrder(purchaseId);
    }

    public boolean rejectOrder(long purchaseId) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return purchaseDAO.rejectOrder(purchaseId);
    }

    public boolean fulfillItemAndCheckClosure(long purchaseId, int itemId, double lineTotal) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.fulfillItemAndCheckClosure(purchaseId, itemId, lineTotal);
    }

    public List<Long> getMyApprovedOrders() {
        User user = AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getMyApprovedOrders(user.getUserId());
    }

    public List<PurchaseOrderItem> getPendingItemsInPO(long purchaseId) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getPendingItemsInPO(purchaseId);
    }

    public List<PurchaseOrder> getPurchaseHistory() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getPurchaseHistory();
    }

    public List<PurchaseOrder> getActiveOrders() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getActiveOrders();
    }

    public List<PurchaseOrder> getOrdersByStatus(String filterType) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getOrdersByStatus(filterType);
    }

    public int getSupplierIdByPurchase(long purchaseId) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getSupplierIdByPurchase(purchaseId);
    }

    public int getAwaitingApprovalCount() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getAwaitingApprovalCount();
    }

    public int getAwaitingDeliveryCount() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return purchaseDAO.getAwaitingDeliveryCount();
    }
}
