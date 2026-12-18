package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.SaleActivity;
import com.pharmacy.inventory.service.BatchService;
import com.pharmacy.inventory.service.EnvironmentService;
import com.pharmacy.inventory.service.SalesService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HomePanel extends JPanel {
    private final SalesService salesService;
    private final BatchService batchService;
    private Timer refreshTimer;

    public HomePanel(SalesService salesService, BatchService batchService) {
        this.salesService = salesService;
        this.batchService = batchService;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initializeUI();

        refreshTimer = new Timer(5000, e -> refreshData());
        refreshTimer.start();
    }

    private void initializeUI() {
        this.removeAll();

        JPanel kpiContainer = new JPanel(new GridLayout(1, 6, 10, 0));
        kpiContainer.setOpaque(false);
        kpiContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        double profit = salesService.getTodaysProfit();
        kpiContainer.add(createKpiCard("Today's Profit", String.format("%.2f ETB", profit), new Color(40, 167, 69)));

        double revenue = salesService.getTodaysSalesRevenue();
        kpiContainer.add(createKpiCard("Today's Revenue", String.format("%.2f ETB", revenue), new Color(0, 123, 255)));

        List<Batch> expiringBatches = batchService.getExpiringBatches();
        kpiContainer.add(createKpiCard("Expiring Soon", expiringBatches.size() + " Batches", new Color(220, 53, 69)));

        List<Batch> lowStockBatches = batchService.getLowStockBatches();
        kpiContainer.add(createKpiCard("Low Stock", lowStockBatches.size() + " Items", new Color(255, 193, 7)));

        boolean sensorConnected = EnvironmentService.isSensorConnected();
        double temp = EnvironmentService.getTemp();
        double hum = EnvironmentService.getHum();

        String tempText = sensorConnected ? String.format("%.1f °C", temp) : "Offline";
        String humText = sensorConnected ? String.format("%.1f %%", hum) : "Offline";
        Color tempColor = !sensorConnected
                ? new Color(108, 117, 125)
                : ((temp > 25.0 || temp < 15.0) ? new Color(220, 53, 69) : new Color(40, 167, 69));

        kpiContainer.add(createKpiCard("Warehouse Temp", tempText, tempColor));
        kpiContainer.add(createKpiCard("Humidity", humText, new Color(23, 162, 184)));

        add(kpiContainer);
        add(Box.createRigidArea(new Dimension(0, 15)));

        if (sensorConnected && temp > 25.0) {
            add(createAlertBar("CRITICAL TEMPERATURE ALERT: WAREHOUSE EXCEEDS 25°C - MEDICINE QUALITY AT RISK!"));
            add(Box.createRigidArea(new Dimension(0, 15)));
        }

        add(createSectionPanel("Expiration Alerts (Within 30 days)", toExpiringTableModel(expiringBatches)));
        add(Box.createRigidArea(new Dimension(0, 20)));

        add(createSectionPanel("Reorder Alerts (Low Stock)", toLowStockTableModel(lowStockBatches)));
        add(Box.createRigidArea(new Dimension(0, 20)));

        add(createSectionPanel("Today's Sales Activity", toSalesActivityTableModel(salesService.getTodaysSalesDetails())));

        add(Box.createVerticalGlue());

        this.revalidate();
        this.repaint();
    }

    private DefaultTableModel toExpiringTableModel(List<Batch> batches) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Item Name", "Batch #", "Expiry Date"}, 0);
        for (Batch b : batches) {
            model.addRow(new Object[]{b.getItemName(), b.getBatchNumber(), b.getExpirationDate()});
        }
        return model;
    }

    private DefaultTableModel toLowStockTableModel(List<Batch> batches) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Item Name", "Batch #", "Qty Left"}, 0);
        for (Batch b : batches) {
            model.addRow(new Object[]{b.getItemName(), b.getBatchNumber(), b.getQuantityRemaining()});
        }
        return model;
    }

    private DefaultTableModel toSalesActivityTableModel(List<SaleActivity> activities) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Time", "Item Name", "Qty", "Total Price"}, 0);
        for (SaleActivity activity : activities) {
            model.addRow(new Object[]{
                    activity.getTime(),
                    activity.getItemName(),
                    activity.getQuantity(),
                    "ETB " + String.format("%.2f", activity.getSubtotal())
            });
        }
        return model;
    }

    private JPanel createKpiCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel tL = new JLabel(title);
        tL.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tL.setForeground(Color.GRAY);

        JLabel vL = new JLabel(value);
        vL.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel bar = new JPanel();
        bar.setPreferredSize(new Dimension(4, 0));
        bar.setBackground(accent);

        card.add(bar, BorderLayout.WEST);
        card.add(tL, BorderLayout.NORTH);
        card.add(vL, BorderLayout.CENTER);
        return card;
    }

    private JPanel createAlertBar(String message) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(255, 235, 238));
        bar.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JLabel label = new JLabel(message);
        label.setForeground(new Color(184, 28, 28));
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        bar.add(label, BorderLayout.CENTER);
        return bar;
    }

    private JPanel createSectionPanel(String title, DefaultTableModel model) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        container.setPreferredSize(new Dimension(0, 220));

        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)), title);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        container.setBorder(border);

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r, int c) {
                String text = (v == null) ? "" : v.toString().replace("$", "ETB ");
                return super.getTableCellRendererComponent(t, text, isS, hasF, r, c);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        container.add(scroll, BorderLayout.CENTER);
        return container;
    }

    public void refreshData() {
        initializeUI();
    }
}
