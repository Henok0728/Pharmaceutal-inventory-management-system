package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.WasteDAO;
import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.User;
import com.pharmacy.inventory.model.WasteRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WasteService {

    private final WasteDAO wasteDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public WasteService(WasteDAO wasteDAO, CurrentUserProvider currentUserProvider) {
        this.wasteDAO = wasteDAO;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Batch> getExpiredBatches() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return wasteDAO.getExpiredBatches();
    }

    public void moveExpiredBatchesToWaste(List<Batch> expiredBatches) {
        User user = AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        for (Batch batch : expiredBatches) {
            if (batch.getQuantityRemaining() > 0) {
                wasteDAO.moveToWaste(
                        (int) batch.getBatchId(),
                        batch.getItemId(),
                        batch.getQuantityRemaining(),
                        "expired",
                        (int) user.getUserId()
                );
                wasteDAO.removeStockFromBatch((int) batch.getBatchId());
            }
        }
    }

    public List<WasteRecord> getWasteLogs() {
        AccessControl.requireRole(currentUserProvider, "admin", "pharmacist", "manager");
        return wasteDAO.getWasteLogs();
    }
}
