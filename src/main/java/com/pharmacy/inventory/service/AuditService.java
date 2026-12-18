package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.AuditDAO;
import com.pharmacy.inventory.model.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService implements AuditLogger {

    private final AuditDAO auditDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public AuditService(AuditDAO auditDAO, CurrentUserProvider currentUserProvider) {
        this.auditDAO = auditDAO;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public void log(String action, String table, Integer recordId) {
        auditDAO.log(action, table, recordId);
    }

    public void logAction(long userId, String action, String description) {
        auditDAO.logAction(userId, action, description);
    }

    public List<AuditLog> getAllLogs() {
        AccessControl.requireRole(currentUserProvider, "admin", "manager");
        return auditDAO.getAllLogs();
    }
}
