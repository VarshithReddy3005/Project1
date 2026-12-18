package com.ecommerce.ui;

import com.ecommerce.model.User;
import com.ecommerce.service.AuthService;
import com.ecommerce.ui.admin.AdminCategoriesPanel;
import com.ecommerce.ui.admin.AdminCouponsPanel;
import com.ecommerce.ui.admin.AdminCustomersPanel;
import com.ecommerce.ui.admin.AdminInventoryPanel;
import com.ecommerce.ui.admin.AdminOrdersPanel;
import com.ecommerce.ui.admin.AdminOverviewPanel;
import com.ecommerce.ui.admin.AdminProductsPanel;
import com.ecommerce.ui.admin.AdminReportsPanel;
import com.ecommerce.ui.admin.AdminSettingsPanel;
import com.ecommerce.ui.admin.AdminUiHelpers;
import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.StoreSettings;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * NEXUS LUXE Fashion Platform • Complete Executive Admin Console.
 * Left sidebar navigation covering Dashboard, Products, Categories, Inventory, Orders,
 * Customers, Discounts & Coupons, Reports & Analytics, Settings, and Logout.
 */
public class AdminDashboard extends JFrame {

    private final User adminUser;
    private final AuthService authService;
    private final UiMockStore store = UiMockStore.getInstance();

    private int realCustomerCount = 0;
    private boolean dbOnline = false;

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageHost = new JPanel(pageLayout);
    private final StatusToastBanner statusBanner = new StatusToastBanner();

    private final JLabel brandLabel = new JLabel("NEXUS LUXE");
    private final JLabel activePageTitle = new JLabel("Dashboard Overview");
    private final JLabel activePageSubtitle = new JLabel("Store metrics, order analytics, and fashion catalog performance");
    private final JLabel envBadge = new JLabel();

    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();

    private final AdminOverviewPanel overviewPanel;
    private final AdminProductsPanel productsPanel;
    private final AdminCategoriesPanel categoriesPanel;
    private final AdminInventoryPanel inventoryPanel;
    private final AdminOrdersPanel ordersPanel;
    private final AdminCustomersPanel customersPanel;
    private final AdminCouponsPanel couponsPanel;
    private final AdminReportsPanel reportsPanel;
    private final AdminSettingsPanel settingsPanel;

    private static final String[][] SIDEBAR_ITEMS = {
        {"DASHBOARD",  "Dashboard",            "DASHBOARD"},
        {"PRODUCTS",   "Products",             "PRODUCTS"},
        {"CATEGORIES", "Categories",           "CATEGORIES"},
        {"INVENTORY",  "Inventory",            "INVENTORY"},
        {"ORDERS",     "Orders",               "ORDERS"},
        {"CUSTOMERS",  "Customers",            "CUSTOMERS"},
        {"COUPONS",    "Discounts & Coupons",  "COUPONS"},
        {"REPORTS",    "Reports & Analytics",  "REPORTS"},
        {"SETTINGS",   "Settings",             "SETTINGS"}
    };

    public AdminDashboard(User adminUser) {
        this.adminUser = adminUser;
        this.authService = new AuthService();

        loadRealDatabaseMetrics();

        setTitle("NEXUS LUXE • Fashion Business Admin Console (" + adminUser.getUsername() + ")");
        setSize(1340, 840);
        setMinimumSize(new Dimension(1040, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(ThemePalette.BG_IVORY);
        setContentPane(root);

        // Initialize all modular panels with mutual refresh hook
        Runnable syncAll = this::refreshAllViews;
        overviewPanel = new AdminOverviewPanel(this::showPage);
        productsPanel = new AdminProductsPanel(statusBanner, syncAll);
        categoriesPanel = new AdminCategoriesPanel(statusBanner, syncAll);
        inventoryPanel = new AdminInventoryPanel(statusBanner, syncAll);
        ordersPanel = new AdminOrdersPanel(statusBanner, syncAll);
        customersPanel = new AdminCustomersPanel(statusBanner);
        couponsPanel = new AdminCouponsPanel(statusBanner);
        reportsPanel = new AdminReportsPanel();
        settingsPanel = new AdminSettingsPanel(statusBanner, syncAll);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout(0, 12));
        mainArea.setBackground(ThemePalette.BG_IVORY);
        mainArea.setBorder(new EmptyBorder(16, 20, 18, 22));

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(buildHeaderBar(), BorderLayout.NORTH);
        statusBanner.setPreferredSize(new Dimension(800, 34));
        north.add(statusBanner, BorderLayout.SOUTH);
        mainArea.add(north, BorderLayout.NORTH);

        pageHost.setOpaque(false);
        pageHost.add(AdminUiHelpers.wrapScrollablePage(overviewPanel), "DASHBOARD");
        pageHost.add(productsPanel, "PRODUCTS");
        pageHost.add(categoriesPanel, "CATEGORIES");
        pageHost.add(inventoryPanel, "INVENTORY");
        pageHost.add(ordersPanel, "ORDERS");
        pageHost.add(customersPanel, "CUSTOMERS");
        pageHost.add(couponsPanel, "COUPONS");
        pageHost.add(AdminUiHelpers.wrapScrollablePage(reportsPanel), "REPORTS");
        pageHost.add(AdminUiHelpers.wrapScrollablePage(settingsPanel), "SETTINGS");
        mainArea.add(pageHost, BorderLayout.CENTER);

        root.add(mainArea, BorderLayout.CENTER);

        showPage("DASHBOARD");
        refreshAllViews();
    }

    private void loadRealDatabaseMetrics() {
        if (AdminDashboard.class.getClassLoader().getResource("db.properties") == null) {
            dbOnline = false;
            realCustomerCount = store.getAllCustomerRecords().size();
            return;
        }
        try {
            dbOnline = authService.isDatabaseConnected();
            realCustomerCount = Math.max(authService.getCustomerCount(), store.getAllCustomerRecords().size());
        } catch (Throwable ex) {
            dbOnline = false;
            realCustomerCount = store.getAllCustomerRecords().size();
        }
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout(0, 16));
        side.setBackground(ThemePalette.BG_CREAM);
        side.setPreferredSize(new Dimension(238, 800));
        side.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, ThemePalette.BORDER_BEIGE),
            new EmptyBorder(20, 14, 18, 14)
        ));

        // Brand Identity Block
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(new EmptyBorder(0, 8, 12, 8));

        brandLabel.setFont(ThemePalette.FONT_BRAND);
        brandLabel.setForeground(ThemePalette.ACCENT_BURGUNDY);
        brandLabel.setAlignmentX(0f);
        brandBox.add(brandLabel);

        JLabel adminSub = new JLabel("EXECUTIVE ADMIN CONSOLE");
        adminSub.setFont(ThemePalette.FONT_BADGE);
        adminSub.setForeground(ThemePalette.TEXT_MUTED);
        adminSub.setAlignmentX(0f);
        brandBox.add(Box.createVerticalStrut(3));
        brandBox.add(adminSub);
        side.add(brandBox, BorderLayout.NORTH);

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        for (String[] item : SIDEBAR_ITEMS) {
            SidebarNavButton btn = new SidebarNavButton(item[2], item[1]);
            final String key = item[0];
            btn.addActionListener(e -> showPage(key));
            navButtons.put(key, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(5));
        }
        side.add(navList, BorderLayout.CENTER);

        // Bottom Pinned Logout Button
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JLabel adminTag = new JLabel("Signed in: " + adminUser.getUsername());
        adminTag.setFont(ThemePalette.FONT_SMALL);
        adminTag.setForeground(ThemePalette.TEXT_MUTED);
        adminTag.setBorder(new EmptyBorder(0, 8, 0, 8));
        bottom.add(adminTag, BorderLayout.NORTH);

        SidebarNavButton logoutBtn = new SidebarNavButton("LOGOUT", "Logout");
        logoutBtn.setDangerStyle(true);
        logoutBtn.addActionListener(e -> performLogout());
        bottom.add(logoutBtn, BorderLayout.SOUTH);
        side.add(bottom, BorderLayout.SOUTH);

        return side;
    }

    private JPanel buildHeaderBar() {
        RoundedPanel header = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        activePageTitle.setFont(ThemePalette.FONT_H2);
        activePageTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        activePageSubtitle.setFont(ThemePalette.FONT_SMALL);
        activePageSubtitle.setForeground(ThemePalette.TEXT_MUTED);
        left.add(activePageTitle);
        left.add(activePageSubtitle);
        header.add(left, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        envBadge.setFont(ThemePalette.FONT_BADGE);
        envBadge.setOpaque(true);
        envBadge.setBackground(ThemePalette.BG_CREAM);
        envBadge.setForeground(ThemePalette.ACCENT_BURGUNDY);
        envBadge.setBorder(new EmptyBorder(5, 10, 5, 10));
        envBadge.setText(dbOnline ? "MYSQL LIVE" : "DEMO SYNC MODE");
        right.add(envBadge);

        SecondaryButton refreshBtn = new SecondaryButton("Refresh Metrics", ThemePalette.BORDER_BEIGE);
        refreshBtn.addActionListener(e -> {
            loadRealDatabaseMetrics();
            refreshAllViews();
            statusBanner.showMessage("Refreshed catalog, inventory, orders, and analytics.", StatusToastBanner.Type.INFO);
        });
        right.add(refreshBtn);

        SecondaryButton outBtn = new SecondaryButton("Sign Out", ThemePalette.ACCENT_ROSE);
        outBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
        outBtn.addActionListener(e -> performLogout());
        right.add(outBtn);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    public void showPage(String key) {
        if (key == null) return;
        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
        switch (key) {
            case "DASHBOARD":
                activePageTitle.setText("Dashboard Overview");
                activePageSubtitle.setText("Revenue telemetry, order status breakdown, weekly sales & bestsellers");
                overviewPanel.refreshData(realCustomerCount);
                break;
            case "PRODUCTS":
                activePageTitle.setText("Product Management");
                activePageSubtitle.setText("Add, edit, inspect & organize Women's, Men's, Footwear & Accessories products");
                productsPanel.refreshData();
                break;
            case "CATEGORIES":
                activePageTitle.setText("Category Management");
                activePageSubtitle.setText("Manage gender sections, descriptions, editorial images & storefront visibility");
                categoriesPanel.refreshData();
                break;
            case "INVENTORY":
                activePageTitle.setText("Inventory & Size-Wise Stock");
                activePageSubtitle.setText("Monitor low-stock alerts and adjust size-by-size fashion quantities");
                inventoryPanel.refreshData();
                break;
            case "ORDERS":
                activePageTitle.setText("Order Management");
                activePageSubtitle.setText("Track customer orders, inspect items, update fulfillment & payment statuses");
                ordersPanel.refreshData();
                break;
            case "CUSTOMERS":
                activePageTitle.setText("Customer Management");
                activePageSubtitle.setText("Inspect client profiles, order history & membership statuses");
                customersPanel.refreshData();
                break;
            case "COUPONS":
                activePageTitle.setText("Discounts & Coupons");
                activePageSubtitle.setText("Create promotional percentage/fixed codes validated live at checkout");
                couponsPanel.refreshData();
                break;
            case "REPORTS":
                activePageTitle.setText("Reports & Analytics");
                activePageSubtitle.setText("Demo-transaction revenue reports, category insights & CSV preview");
                reportsPanel.refreshData();
                break;
            case "SETTINGS":
                activePageTitle.setText("Storefront & Admin Settings");
                activePageSubtitle.setText("Configure demo store name, concierge contact, theme & display options");
                settingsPanel.loadFromStore();
                break;
            default:
                break;
        }
        pageLayout.show(pageHost, key);
    }

    public void refreshAllViews() {
        StoreSettings settings = store.getStoreSettings();
        brandLabel.setText(settings.getStoreName().toUpperCase());
        envBadge.setText(dbOnline ? "MYSQL LIVE" : "DEMO SYNC MODE");

        overviewPanel.refreshData(realCustomerCount);
        productsPanel.refreshData();
        categoriesPanel.refreshData();
        inventoryPanel.refreshData();
        ordersPanel.refreshData();
        customersPanel.refreshData();
        couponsPanel.refreshData();
        reportsPanel.refreshData();
    }

    private void performLogout() {
        new AdminLoginFrame().setVisible(true);
        dispose();
    }

    private static class SidebarNavButton extends JButton {
        private final String iconKey;
        private boolean active = false;
        private boolean hovered = false;
        private boolean danger = false;

        SidebarNavButton(String iconKey, String label) {
            super(label);
            this.iconKey = iconKey;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(208, 40));
            setMaximumSize(new Dimension(208, 40));
            setBorder(new EmptyBorder(8, 38, 8, 12));
            setForeground(ThemePalette.TEXT_CHARCOAL);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setDangerStyle(boolean danger) {
            this.danger = danger;
            setForeground(danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.TEXT_CHARCOAL);
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : (danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.TEXT_CHARCOAL));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            } else if (hovered) {
                g2.setColor(danger ? new Color(0xA9, 0x32, 0x45, 28) : new Color(0xD9, 0xA5, 0xA5, 95));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            }

            // Crisp custom vector mini-icon (14x14) so Windows never shows missing-glyph boxes
            Color ic = active ? Color.WHITE : (danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.ACCENT_BURGUNDY);
            g2.setColor(ic);
            g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            int ix = 14;
            int iy = (getHeight() - 14) / 2;
            switch (iconKey) {
                case "DASHBOARD":
                    g2.fillRoundRect(ix, iy, 6, 6, 2, 2);
                    g2.fillRoundRect(ix + 8, iy, 6, 6, 2, 2);
                    g2.fillRoundRect(ix, iy + 8, 6, 6, 2, 2);
                    g2.fillRoundRect(ix + 8, iy + 8, 6, 6, 2, 2);
                    break;
                case "PRODUCTS":
                    g2.drawRoundRect(ix + 1, iy + 3, 12, 10, 3, 3);
                    g2.drawArc(ix + 4, iy, 6, 6, 0, 180);
                    break;
                case "CATEGORIES":
                    g2.drawLine(ix + 1, iy + 3, ix + 13, iy + 3);
                    g2.drawLine(ix + 1, iy + 7, ix + 13, iy + 7);
                    g2.drawLine(ix + 1, iy + 11, ix + 10, iy + 11);
                    break;
                case "INVENTORY":
                    g2.drawRect(ix + 1, iy + 2, 12, 11);
                    g2.drawLine(ix + 1, iy + 6, ix + 13, iy + 6);
                    g2.drawLine(ix + 5, iy + 9, ix + 9, iy + 9);
                    break;
                case "ORDERS":
                    g2.drawRoundRect(ix + 2, iy + 1, 10, 12, 2, 2);
                    g2.drawLine(ix + 4, iy + 5, ix + 10, iy + 5);
                    g2.drawLine(ix + 4, iy + 9, ix + 8, iy + 9);
                    break;
                case "CUSTOMERS":
                    g2.drawOval(ix + 4, iy + 1, 6, 6);
                    g2.drawArc(ix + 1, iy + 8, 12, 8, 0, 180);
                    break;
                case "COUPONS":
                    g2.drawLine(ix + 2, iy + 12, ix + 12, iy + 2);
                    g2.drawOval(ix + 2, iy + 2, 4, 4);
                    g2.drawOval(ix + 8, iy + 8, 4, 4);
                    break;
                case "REPORTS":
                    g2.fillRect(ix + 1, iy + 8, 3, 5);
                    g2.fillRect(ix + 6, iy + 4, 3, 9);
                    g2.fillRect(ix + 11, iy + 1, 3, 12);
                    break;
                case "SETTINGS":
                    g2.drawOval(ix + 2, iy + 2, 10, 10);
                    g2.drawOval(ix + 5, iy + 5, 4, 4);
                    break;
                default: // LOGOUT
                    g2.drawLine(ix + 2, iy + 2, ix + 2, iy + 12);
                    g2.drawLine(ix + 2, iy + 7, ix + 13, iy + 7);
                    g2.drawLine(ix + 10, iy + 4, ix + 13, iy + 7);
                    g2.drawLine(ix + 10, iy + 10, ix + 13, iy + 7);
                    break;
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
