package com.pharmacy.inventory.service;

import com.pharmacy.inventory.model.SaleItem;

import java.util.List;

public record SaleResult(
        long saleId,
        double totalAmount,
        List<SaleItem> allocatedItems
) {
}
