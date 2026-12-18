package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.SupplierDAO;
import com.pharmacy.inventory.model.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierDAO supplierDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public SupplierService(SupplierDAO supplierDAO, CurrentUserProvider currentUserProvider) {
        this.supplierDAO = supplierDAO;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Supplier> getAllSuppliers() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return supplierDAO.getAllSuppliers();
    }

    public List<Supplier> searchSuppliers(String query) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return supplierDAO.searchSuppliers(query);
    }

    public boolean addSupplier(Supplier supplier) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return supplierDAO.addSupplier(supplier);
    }

    public int getTotalSuppliersCount() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return supplierDAO.getTotalSuppliersCount();
    }

    public int getActiveSuppliersCount() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return supplierDAO.getActiveSuppliersCount();
    }
}
