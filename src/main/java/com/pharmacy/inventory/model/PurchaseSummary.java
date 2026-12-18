package com.pharmacy.inventory.model;

import java.sql.Date;

public class PurchaseSummary {
    private Date receivedDate;
    private String itemName;
    private String batchNumber;
    private double totalCost;

    public PurchaseSummary() {
    }

    public PurchaseSummary(Date receivedDate, String itemName, String batchNumber, double totalCost) {
        this.receivedDate = receivedDate;
        this.itemName = itemName;
        this.batchNumber = batchNumber;
        this.totalCost = totalCost;
    }

    public Date getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(Date receivedDate) {
        this.receivedDate = receivedDate;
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

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }
}
