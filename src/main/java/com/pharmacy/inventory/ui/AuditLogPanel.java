package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.AuditLog;
import com.pharmacy.inventory.service.AuditService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AuditLogPanel extends JPanel {
    private final AuditService auditService;
    private JTable table;

    public AuditLogPanel(AuditService auditService) {
        this.auditService = auditService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("System Audit Trail");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        table = new JTable();
        table.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Recent Activities"));
        add(scroll, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Logs");
        refreshBtn.addActionListener(e -> refreshData());
        add(refreshBtn, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        String[] cols = {"Log ID", "Staff", "Action", "Details/Table", "Record ID", "Timestamp"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        List<AuditLog> logs = auditService.getAllLogs();
        for (AuditLog log : logs) {
            model.addRow(new Object[]{
                    log.getLogId(),
                    log.getStaffName(),
                    log.getAction(),
                    log.getTableAffected(),
                    log.getRecordId(),
                    log.getTimestamp()
            });
        }
        table.setModel(model);
    }
}
