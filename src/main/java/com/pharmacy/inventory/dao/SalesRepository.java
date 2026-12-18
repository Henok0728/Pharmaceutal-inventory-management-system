package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Sale;
import com.pharmacy.inventory.model.SaleActivity;
import com.pharmacy.inventory.model.SaleItem;

import java.util.List;

public interface SalesRepository {
    long createSale(Long customerId, String paymentMethod, double totalAmount, double discount);

    void insertSaleItem(SaleItem item);

    Sale findSaleById(int saleId);

    List<SaleItem> findSaleItemsBySaleId(int saleId);

    void markSaleVoided(int saleId);

    double getTodaysProfit();

    double getTodaysSalesRevenue();

    List<SaleActivity> getTodaysSalesDetails();

    List<Sale> getSalesHistory();

    List<SaleItem> getSaleItems(int saleId);
}
