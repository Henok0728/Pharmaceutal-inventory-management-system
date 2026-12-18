package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.ItemDAO;
import com.pharmacy.inventory.model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemService {

    private final ItemDAO itemDAO;
    private final AuditLogger auditLogger;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public ItemService(ItemDAO itemDAO, AuditLogger auditLogger, CurrentUserProvider currentUserProvider) {
        this.itemDAO = itemDAO;
        this.auditLogger = auditLogger;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Item> getAllItems() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return itemDAO.getAllItems();
    }

    public List<Item> searchItems(String query) {
        AccessControl.requireAuthenticated(currentUserProvider);
        return itemDAO.searchItems(query);
    }

    public List<Item> getAllItemsList() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return itemDAO.getAllItemsList();
    }

    public int addItem(Item item) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        int id = itemDAO.addItem(item);
        if (id > 0) {
            auditLogger.log("REGISTER_NEW_ITEM", "items", id);
        }
        return id;
    }

    public void updateItem(Item item) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        itemDAO.updateItem(item);
        auditLogger.log("UPDATE_ITEM_SPECS", "items", item.getItem_id());
    }

    public void removeItem(int itemId) {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        itemDAO.removeItem(itemId);
        auditLogger.log("DELETE_ITEM", "items", itemId);
    }
}
