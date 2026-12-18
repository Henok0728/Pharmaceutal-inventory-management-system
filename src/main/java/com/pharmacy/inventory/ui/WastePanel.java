package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.WasteRecord;
import com.pharmacy.inventory.service.WasteService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class WastePanel extends JPanel {
    private final WasteService wasteService;
    private JTable table;

    public WastePanel(WasteService wasteService) {
        this.wasteService = wasteService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Waste Management & Loss Logs");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        table = new JTable();
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("↻ Refresh Waste Log");
        refreshBtn.setBackground(new Color(231, 76, 60));
        refreshBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> refreshData());
        controls.add(refreshBtn);
        add(controls, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            String[] columns = {"Waste ID", "Product Name", "Batch #", "Qty Removed", "Reason", "Processed By", "Date"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return false; }
            };
            List<WasteRecord> records = wasteService.getWasteLogs();
            for (WasteRecord r : records) {
                model.addRow(new Object[]{
                        r.getWasteId(),
                        r.getItemName(),
                        r.getBatchNumber(),
                        r.getQuantityRemoved(),
                        r.getReason(),
                        r.getStaffName(),
                        r.getRecordedAt()
                });
            }
            table.setModel(model);
        });
    }
}
