package com.pharmacy.inventory.service;

@FunctionalInterface
public interface AuditLogger {
    void log(String action, String table, Integer recordId);
}
