package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.service.WasteService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NotificationManager {

    public static void checkExpirations(WasteService wasteService, Component parent) {
        List<Batch> expired = wasteService.getExpiredBatches();

        if (!expired.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(parent,
                    "System found " + expired.size() + " expired batches. Move them to waste records?",
                    "Expiration Alert", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                wasteService.moveExpiredBatchesToWaste(expired);
                JOptionPane.showMessageDialog(parent, "Expired items moved to Waste Management.");
            }
        }
    }
}
