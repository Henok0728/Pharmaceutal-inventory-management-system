package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.ReportDAO;
import com.pharmacy.inventory.model.PurchaseSummary;
import com.pharmacy.inventory.model.Sale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ReportDAO reportDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public ReportService(ReportDAO reportDAO, CurrentUserProvider currentUserProvider) {
        this.reportDAO = reportDAO;
        this.currentUserProvider = currentUserProvider;
    }

    public Map<String, Double> getFinancialSummary() {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return reportDAO.getFinancialSummary();
    }

    public List<Sale> getRecentSalesSummary() {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return reportDAO.getRecentSalesSummary();
    }

    public List<PurchaseSummary> getRecentPurchasesSummary() {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return reportDAO.getRecentPurchasesSummary();
    }
}
