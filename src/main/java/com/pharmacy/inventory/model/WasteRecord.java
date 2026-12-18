package com.pharmacy.inventory.model;

import java.sql.Timestamp;

public class WasteRecord {
    private long wasteId;
    private int batchId;
    private int itemId;
    private String itemName;
    private String batchNumber;
    private int quantityRemoved;
    private String reason;
    private String staffName;
    private Timestamp recordedAt;

    public WasteRecord() {
    }

    public long getWasteId() {
        return wasteId;
    }

    public void setWasteId(long wasteId) {
        this.wasteId = wasteId;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantityRemoved() {
        return quantityRemoved;
    }

    public void setQuantityRemoved(int quantityRemoved) {
        this.quantityRemoved = quantityRemoved;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public Timestamp getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Timestamp recordedAt) {
        this.recordedAt = recordedAt;
    }
}
