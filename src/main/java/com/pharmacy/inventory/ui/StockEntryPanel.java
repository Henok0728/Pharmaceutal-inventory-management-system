package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.PurchaseOrderItem;
import com.pharmacy.inventory.model.Supplier;
import com.pharmacy.inventory.service.BatchService;
import com.pharmacy.inventory.service.PurchaseService;
import com.pharmacy.inventory.service.SupplierService;
import com.pharmacy.inventory.util.UserSession;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StockEntryPanel extends JPanel {

    private final BatchService batchService;
    private final SupplierService supplierService;
    private final PurchaseService purchaseService;

    private JComboBox<PurchaseOrderItem> itemCombo;
    private JComboBox<Supplier> supplierCombo;
    private JComboBox<String> pendingOrderCombo;
    private JTextField batchNumF = new JTextField();
    private JTextField qtyF = new JTextField();
    private JTextField purchasePriceF = new JTextField();
    private JTextField sellingPriceF = new JTextField();
    private JTextField mfgDateF = new JTextField("YYYY-MM-DD");
    private JTextField expDateF = new JTextField("YYYY-MM-DD");
    private JTextField storageF = new JTextField();

    public StockEntryPanel(BatchService batchService,
                           SupplierService supplierService,
                           PurchaseService purchaseService) {
        this.batchService = batchService;
        this.supplierService = supplierService;
        this.purchaseService = purchaseService;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(240, 242, 245));

        initializeUI();
    }

    private void initializeUI() {
        JLabel header = new JLabel("📦 GRN Verification & Stock Receipt");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(header, BorderLayout.NORTH);

        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formContainer.add(new JLabel("1. Select PO Number:"), gbc);
        gbc.gridx = 1;
        pendingOrderCombo = new JComboBox<>();
        pendingOrderCombo.addActionListener(e -> onOrderSelected());
        formContainer.add(pendingOrderCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formContainer.add(new JLabel("2. Select Item from PO:"), gbc);
        gbc.gridx = 1;
        itemCombo = new JComboBox<>();
        itemCombo.addActionListener(e -> onItemFromPOSelected());
        formContainer.add(itemCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formContainer.add(new JLabel("Supplier:"), gbc);
        gbc.gridx = 1;
        supplierCombo = new JComboBox<>();
        supplierCombo.setEnabled(false);
        formContainer.add(supplierCombo, gbc);

        addFormField(formContainer, gbc, 3, "Batch Number:", batchNumF);
        addFormField(formContainer, gbc, 4, "Qty to Receive:", qtyF);
        qtyF.setEditable(false);
        addFormField(formContainer, gbc, 5, "Purchase Price (Locked):", purchasePriceF);
        purchasePriceF.setEditable(false);

        addFormField(formContainer, gbc, 6, "Set Selling Price:", sellingPriceF);
        addFormField(formContainer, gbc, 7, "Mfg Date:", mfgDateF);
        addFormField(formContainer, gbc, 8, "Expiry Date:", expDateF);
        addFormField(formContainer, gbc, 9, "Storage Area:", storageF);

        JButton saveBtn = new JButton("Verify & Add to Inventory");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(220, 40));
        saveBtn.addActionListener(e -> handleSave());

        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        formContainer.add(saveBtn, gbc);

        add(new JScrollPane(formContainer), BorderLayout.CENTER);
        refreshData();
    }

    private void addFormField(JPanel p, GridBagConstraints gbc, int row, String lab, JTextField f) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        p.add(new JLabel(lab), gbc);
        gbc.gridx = 1;
        p.add(f, gbc);
    }

    private void onOrderSelected() {
        Object selected = pendingOrderCombo.getSelectedItem();
        itemCombo.removeAllItems();

        if (selected != null && !selected.toString().equals("Select PO...")) {
            long pId = Long.parseLong(selected.toString());

            int sId = purchaseService.getSupplierIdByPurchase(pId);
            for (int i = 0; i < supplierCombo.getItemCount(); i++) {
                if (supplierCombo.getItemAt(i).getSupplierId() == sId) {
                    supplierCombo.setSelectedIndex(i);
                    break;
                }
            }

            List<PurchaseOrderItem> pendingItems = purchaseService.getPendingItemsInPO(pId);
            for (PurchaseOrderItem item : pendingItems) {
                itemCombo.addItem(item);
            }
        }
    }

    private void onItemFromPOSelected() {
        Object selected = itemCombo.getSelectedItem();
        if (selected instanceof PurchaseOrderItem item) {
            qtyF.setText(String.valueOf(item.getQuantity()));
            purchasePriceF.setText(String.valueOf(item.getUnitPrice()));
        } else {
            qtyF.setText("");
            purchasePriceF.setText("");
        }
    }

    private void handleSave() {
        try {
            PurchaseOrderItem itemData = (PurchaseOrderItem) itemCombo.getSelectedItem();
            String poIdStr = (String) pendingOrderCombo.getSelectedItem();

            if (itemData == null || poIdStr == null || poIdStr.equals("Select PO...")) {
                throw new Exception("Please select a PO and an Item.");
            }

            int itemId = itemData.getItemId();
            int qty = Integer.parseInt(qtyF.getText());
            double pPrice = Double.parseDouble(purchasePriceF.getText());

            Batch b = new Batch();
            b.setItemId(itemId);
            b.setBatchNumber(batchNumF.getText());
            b.setQuantityReceived(qty);
            b.setQuantityRemaining(qty);
            b.setPurchasePrice(pPrice);
            b.setSellingPrice(Double.parseDouble(sellingPriceF.getText()));
            b.setManufacturedDate(mfgDateF.getText());
            b.setExpirationDate(expDateF.getText());
            b.setStorageLocation(storageF.getText());
            b.setStatus("active");
            b.setReceivedDate(new java.sql.Date(System.currentTimeMillis()).toString());

            if (batchService.addBatch(b)) {
                long poId = Long.parseLong(poIdStr);
                purchaseService.fulfillItemAndCheckClosure(poId, itemId, (qty * pPrice));

                JOptionPane.showMessageDialog(this, "Item received and added to inventory!");
                clearForm();
                refreshData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void refreshData() {
        supplierCombo.removeAllItems();
        supplierService.getAllSuppliers().forEach(supplierCombo::addItem);

        pendingOrderCombo.removeAllItems();
        pendingOrderCombo.addItem("Select PO...");

        if (UserSession.getCurrentUser() != null) {
            purchaseService.getMyApprovedOrders()
                    .forEach(id -> pendingOrderCombo.addItem(String.valueOf(id)));
        }
    }

    private void clearForm() {
        batchNumF.setText(""); sellingPriceF.setText("");
        mfgDateF.setText("YYYY-MM-DD"); expDateF.setText("YYYY-MM-DD");
        storageF.setText("");
    }
}
