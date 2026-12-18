package com.pharmacy.inventory.ui;

import com.pharmacy.inventory.server.PharmacyServer;
import com.pharmacy.inventory.service.*;
import com.pharmacy.inventory.util.UserSession;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class Inventory {
    @Autowired private ItemService itemService;
    @Autowired private BatchService batchService;
    @Autowired private SalesService salesService;
    @Autowired private SupplierService supplierService;
    @Autowired private CustomerService customerService;
    @Autowired private UserService userService;
    @Autowired private AuditService auditService;
    @Autowired private WasteService wasteService;
    @Autowired private ReportService reportService;
    @Autowired private PurchaseService purchaseService;
    @Autowired private PharmacyServer pharmacyServer;
    @Autowired private RFIDService rfidService;
    @Autowired private EnvironmentService environmentService;

    private static BatchDetailsPanel batchDetailView;
    private JFrame frame;
    private static JPanel mainContent;
    private static CardLayout cardLayout;

    private HomePanel homePage;
    private SupplierPanel supplierPage;
    private ProductsPanel productsPage;
    private StockEntryPanel stockPage;
    private CustomerPanel customerPage;
    private SalesHistoryPanel historyPage;
    private AuditLogPanel auditPage;
    private WastePanel wastePage;
    private UserManagementPanel userManagementPage;
    private ReportPanel reportPage;
    private PurchaseOrderPanel purchaseOrderPage;

    @PostConstruct
    public void init() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();

            // Global Typography & Shapes
            UIManager.put("defaultFont", new Font("Inter", Font.PLAIN, 14));
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);

            // Table Styling
            UIManager.put("Table.font", new Font("Inter", Font.PLAIN, 13));
            UIManager.put("Table.alternateRowColor", new Color(248, 249, 250));
            UIManager.put("Table.rowHeight", 35);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.gridColor", new Color(230, 230, 230));
            UIManager.put("Table.selectionBackground", new Color(52, 152, 219, 40));
            UIManager.put("Table.selectionForeground", Color.BLACK);

            // Scrollbars
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf");
        }

        SwingUtilities.invokeLater(this::showLogin);
    }

    private void showLogin() {
        LoginFrame login = new LoginFrame(userService, this);
        login.setVisible(true);
    }

    public void prepareGUI() {
        frame = new JFrame("Pharmacy Management System v1.0");
        frame.setSize(1350, 850);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);

        String role = UserSession.getUserRole();

        // Initialize Specialized Panels (services only, no direct DAO access)
        homePage = new HomePanel(salesService, batchService);
        productsPage = new ProductsPanel(itemService);
        SalesPanel salesPage = new SalesPanel(salesService, itemService, customerService, pharmacyServer);
        customerPage = new CustomerPanel(customerService);

        JScrollPane homeScroll = new JScrollPane(homePage);
        homeScroll.setBorder(null);
        homeScroll.getVerticalScrollBar().setUnitIncrement(16);

        batchDetailView = new BatchDetailsPanel(batchService);

        mainContent.add(batchDetailView, "BatchDetails");
        mainContent.add(homeScroll, "Home");
        mainContent.add(productsPage, "Products");
        mainContent.add(salesPage, "Sales");
        mainContent.add(customerPage, "Customers");

        // Role-restricted panels: hiding sidebar buttons is only UI convenience;
        // actual authorization is enforced inside the service layer.
        if (role.equals("admin")) {
            userManagementPage = new UserManagementPanel(userService);
            mainContent.add(userManagementPage, "Manage Users");
        }
        if (role.equals("admin") || role.equals("pharmacist") || role.equals("manager")) {
            supplierPage = new SupplierPanel(supplierService, purchaseService);
            stockPage = new StockEntryPanel(batchService, supplierService, purchaseService);
            purchaseOrderPage = new PurchaseOrderPanel(purchaseService, supplierService, itemService);
            wastePage = new WastePanel(wasteService);

            mainContent.add(supplierPage, "Suppliers");
            mainContent.add(stockPage, "Stock");
            mainContent.add(purchaseOrderPage, "Purchase Orders");
            mainContent.add(wastePage, "Waste");
        }
        if (role.equals("admin") || role.equals("manager")) {
            historyPage = new SalesHistoryPanel(salesService);
            auditPage = new AuditLogPanel(auditService);
            reportPage = new ReportPanel(reportService);

            mainContent.add(historyPage, "History");
            mainContent.add(auditPage, "Audit");
            mainContent.add(reportPage, "Reports");
        }

        frame.add(createHeader(), BorderLayout.NORTH);
        frame.add(createSidebar(), BorderLayout.WEST);
        frame.add(mainContent, BorderLayout.CENTER);

        cardLayout.show(mainContent, "Home");
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        if (!role.equals("cashier")) {
            Timer timer = new Timer(1500, e ->
                    NotificationManager.checkExpirations(wasteService, frame));
            timer.setRepeats(false);
            timer.start();
        }

        rfidService.start();
        environmentService.start();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(0, 50));

        JLabel title = new JLabel("  PHARMACY OS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        String userInfo = "User: " + UserSession.getCurrentUser().getName() +
                " [" + UserSession.getUserRole().toUpperCase() + "]  ";
        JLabel userLabel = new JLabel(userInfo);
        userLabel.setForeground(new Color(189, 195, 199));

        header.add(title, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(45, 52, 54));

        String role = UserSession.getUserRole();

        addSidebarButton(sidebar, "Home");

        // Sidebar visibility is a UI convenience only; authorization is enforced in services.
        if (role.equals("admin")) {
            addSidebarButton(sidebar, "Manage Users");
        }

        addSidebarButton(sidebar, "Products");
        addSidebarButton(sidebar, "Sales");
        addSidebarButton(sidebar, "Customers");

        if (role.equals("admin") || role.equals("pharmacist") || role.equals("manager")) {
            addSidebarButton(sidebar, "Stock");
            addSidebarButton(sidebar, "Purchase Orders");
            addSidebarButton(sidebar, "Suppliers");
            addSidebarButton(sidebar, "Waste");
        }

        if (role.equals("admin") || role.equals("manager")) {
            addSidebarButton(sidebar, "History");
            addSidebarButton(sidebar, "Reports");
            addSidebarButton(sidebar, "Audit");
        }

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(180, 40));
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> {
            pharmacyServer.setSalesPanel(null);
            UserSession.logout();
            frame.dispose();
            showLogin();
        });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private void addSidebarButton(JPanel container, String item) {
        JButton btn = new JButton(item);
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> {
            cardLayout.show(mainContent, item);
            refreshPanelData(item);
        });
        container.add(btn);
    }

    private void refreshPanelData(String item) {
        if (item.equals("Home") && homePage != null) homePage.refreshData();
        if (item.equals("Manage Users") && userManagementPage != null) userManagementPage.refreshData();
        if (item.equals("Products") && productsPage != null) productsPage.refreshData();
        if (item.equals("Suppliers") && supplierPage != null) supplierPage.refreshData();
        if (item.equals("Stock") && stockPage != null) stockPage.refreshData();
        if (item.equals("Purchase Orders") && purchaseOrderPage != null) purchaseOrderPage.refreshData();
        if (item.equals("Customers") && customerPage != null) customerPage.loadData();
        if (item.equals("History") && historyPage != null) historyPage.refreshData();
        if (item.equals("Audit") && auditPage != null) auditPage.refreshData();
        if (item.equals("Waste") && wastePage != null) wastePage.refreshData();
        if (item.equals("Reports") && reportPage != null) reportPage.refreshData();
    }

    public static void showBatchPanel(int itemId, String itemName) {
        batchDetailView.loadBatches(itemId, itemName);
        cardLayout.show(mainContent, "BatchDetails");
    }

    public static void showPage(String pageName) {
        if (cardLayout != null && mainContent != null) {
            cardLayout.show(mainContent, pageName);
        }
    }
}
