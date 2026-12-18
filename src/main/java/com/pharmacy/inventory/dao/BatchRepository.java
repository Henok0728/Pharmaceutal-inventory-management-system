package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Batch;

import java.time.LocalDate;
import java.util.List;

public interface BatchRepository {
    boolean addBatch(Batch batch);

    List<Batch> findAvailableBatchesFefo(int itemId, LocalDate today);

    void decrementQuantity(long batchId, int quantity);

    void incrementQuantity(long batchId, int quantity);

    List<Batch> getLowStockBatches();

    List<Batch> getExpiringBatches();

    List<Batch> getBatchesByItem(int itemId);
}
