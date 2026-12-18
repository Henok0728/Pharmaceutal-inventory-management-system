package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.service.BatchService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BatchDetailsPanel extends JPanel {
    private final BatchService batchService;
    private JTable table;
    private JLabel titleLabel;

    public BatchDetailsPanel(BatchService batchService) {
        this.batchService = batchService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Batch Details");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton backBtn = new JButton("← Back to Products");
        backBtn.addActionListener(e -> Inventory.showPage("Products"));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        table = new JTable();
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadBatches(int itemId, String itemName) {
        titleLabel.setText("Batches for: " + itemName);
        String[] columns = {"Batch ID", "Batch Number", "Qty Remaining", "Purchase Price", "Expiry Date", "Location"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<Batch> batches = batchService.getBatchesByItem(itemId);
        for (Batch b : batches) {
            model.addRow(new Object[]{
                    b.getBatchId(),
                    b.getBatchNumber(),
                    b.getQuantityRemaining(),
                    b.getPurchasePrice(),
                    b.getExpirationDate(),
                    b.getStorageLocation()
            });
        }
        table.setModel(model);
    }
}
