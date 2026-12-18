package com.pharmacy.inventory.model;

import java.sql.Timestamp;

public class AuditLog {
    private long logId;
    private int userId;
    private String staffName;
    private String action;
    private String tableAffected;
    private Integer recordId;
    private Timestamp timestamp;

    public AuditLog() {
    }

    public AuditLog(long logId, String staffName, String action, String tableAffected, Integer recordId, Timestamp timestamp) {
        this.logId = logId;
        this.staffName = staffName;
        this.action = action;
        this.tableAffected = tableAffected;
        this.recordId = recordId;
        this.timestamp = timestamp;
    }

    public long getLogId() {
        return logId;
    }

    public void setLogId(long logId) {
        this.logId = logId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTableAffected() {
        return tableAffected;
    }

    public void setTableAffected(String tableAffected) {
        this.tableAffected = tableAffected;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
