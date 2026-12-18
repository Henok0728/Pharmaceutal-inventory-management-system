package com.pharmacy.inventory.model;

public class SaleActivity {
    private String time;
    private String itemName;
    private int quantity;
    private double subtotal;

    public SaleActivity() {
    }

    public SaleActivity(String time, String itemName, int quantity, double subtotal) {
        this.time = time;
        this.itemName = itemName;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
