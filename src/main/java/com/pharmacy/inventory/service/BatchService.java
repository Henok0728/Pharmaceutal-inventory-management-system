package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.BatchRepository;
import com.pharmacy.inventory.model.Batch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BatchService {

    private final BatchRepository batchRepository;
    private final AuditLogger auditLogger;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public BatchService(BatchRepository batchRepository, AuditLogger auditLogger, CurrentUserProvider currentUserProvider) {
        this.batchRepository = batchRepository;
        this.auditLogger = auditLogger;
        this.currentUserProvider = currentUserProvider;
    }

    public boolean addBatch(Batch batch) {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        boolean added = batchRepository.addBatch(batch);
        if (added) {
            auditLogger.log("GRN_ITEM_RECEIVED", "batches", batch.getItemId());
        }
        return added;
    }

    public List<Batch> getLowStockBatches() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return batchRepository.getLowStockBatches();
    }

    public List<Batch> getExpiringBatches() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return batchRepository.getExpiringBatches();
    }

    public List<Batch> getBatchesByItem(int itemId) {
        AccessControl.requireAuthenticated(currentUserProvider);
        return batchRepository.getBatchesByItem(itemId);
    }
}
