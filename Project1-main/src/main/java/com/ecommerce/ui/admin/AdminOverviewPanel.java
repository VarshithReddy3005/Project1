package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * NEXUS LUXE Admin Dashboard Overview • 6 Metric Cards + 6 Live Analytics Charts.
 */
public class AdminOverviewPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();
    private final Consumer<String> navigateCallback;

    private final JLabel valRevenue = new JLabel();
    private final JLabel valOrders = new JLabel();
    private final JLabel valProducts = new JLabel();
    private final JLabel valCustomers = new JLabel();
    private final JLabel valPending = new JLabel();
    private final JLabel valLowStock = new JLabel();

    private final AdminCharts.AreaLineChartPanel salesOverviewChart = new AdminCharts.AreaLineChartPanel();
    private final AdminCharts.BarChartPanel weeklySalesChart = new AdminCharts.BarChartPanel(false, true);
    private final AdminCharts.BarChartPanel monthlyRevenueChart = new AdminCharts.BarChartPanel(false, true);
    private final AdminCharts.DonutChartPanel ordersStatusChart = new AdminCharts.DonutChartPanel("ORDERS");
    private final AdminCharts.BarChartPanel bestSellersChart = new AdminCharts.BarChartPanel(true, false);
    private final AdminCharts.BarChartPanel categorySalesChart = new AdminCharts.BarChartPanel(true, true);

    public AdminOverviewPanel(Consumer<String> navigateCallback) {
        this.navigateCallback = navigateCallback;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(4, 4, 24, 8));

        // Top Demo Context + Quick Navigation Strip
        RoundedPanel notice = new RoundedPanel(14, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        notice.setShadowEnabled(false);
        notice.setLayout(new BorderLayout(12, 0));
        notice.setBorder(new EmptyBorder(10, 16, 10, 16));
        notice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        notice.setAlignmentX(0f);

        JLabel info = new JLabel("DEMO MODE OVERVIEW  •  Metrics and charts reflect live demo storefront & admin operations.");
        info.setFont(ThemePalette.FONT_SMALL);
        info.setForeground(ThemePalette.ACCENT_BURGUNDY);
        notice.add(info, BorderLayout.CENTER);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickBtns.setOpaque(false);
        SecondaryButton goPending = new SecondaryButton("Review Pending Orders", ThemePalette.BORDER_BEIGE);
        goPending.addActionListener(e -> navigateCallback.accept("ORDERS"));
        SecondaryButton goLowStock = new SecondaryButton("Low Stock Alerts", ThemePalette.ACCENT_ROSE);
        goLowStock.addActionListener(e -> navigateCallback.accept("INVENTORY"));
        quickBtns.add(goPending);
        quickBtns.add(goLowStock);
        notice.add(quickBtns, BorderLayout.EAST);

        add(notice);
        add(Box.createVerticalStrut(16));

        // 6 Dashboard Metric Cards (3x2 grid)
        JPanel metricsGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        metricsGrid.setOpaque(false);
        metricsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        metricsGrid.setAlignmentX(0f);

        metricsGrid.add(AdminUiHelpers.createMetricCard("TOTAL REVENUE", valRevenue, new JLabel("Atelier Demo Sales Ledger"), ThemePalette.ACCENT_BURGUNDY));
        metricsGrid.add(AdminUiHelpers.createMetricCard("TOTAL ORDERS", valOrders, new JLabel("All Customer Orders"), ThemePalette.SEMANTIC_SAGE));
        metricsGrid.add(AdminUiHelpers.createMetricCard("TOTAL PRODUCTS", valProducts, new JLabel("Active & Catalog Styles"), ThemePalette.ACCENT_BURGUNDY));
        metricsGrid.add(AdminUiHelpers.createMetricCard("TOTAL CUSTOMERS", valCustomers, new JLabel("Registered Demo Profiles"), ThemePalette.SEMANTIC_SAGE));
        metricsGrid.add(AdminUiHelpers.createMetricCard("PENDING ORDERS", valPending, new JLabel("Awaiting Confirmation"), ThemePalette.SEMANTIC_AMBER));
        metricsGrid.add(AdminUiHelpers.createMetricCard("LOW STOCK PRODUCTS", valLowStock, new JLabel("Total or Size Qty <= 3"), ThemePalette.SEMANTIC_CRIMSON));

        add(metricsGrid);
        add(Box.createVerticalStrut(18));

        // Row 1 Charts: Sales Overview + Weekly Sales
        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 16));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        row1.setAlignmentX(0f);
        row1.add(AdminUiHelpers.wrapChartCard("Sales Overview", "6-Month Trajectory (Demo + Live Orders)", salesOverviewChart));
        row1.add(AdminUiHelpers.wrapChartCard("Weekly Sales", "Daily Gross Merchandise Value (INR)", weeklySalesChart));
        add(row1);
        add(Box.createVerticalStrut(16));

        // Row 2 Charts: Monthly Revenue + Orders by Status
        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 16));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        row2.setAlignmentX(0f);
        row2.add(AdminUiHelpers.wrapChartCard("Monthly Revenue", "Revenue Breakdown Across Recent Months", monthlyRevenueChart));
        row2.add(AdminUiHelpers.wrapChartCard("Orders by Status", "Fulfillment Stage Distribution", ordersStatusChart));
        add(row2);
        add(Box.createVerticalStrut(16));

        // Row 3 Charts: Best-Selling Products + Category Sales
        JPanel row3 = new JPanel(new GridLayout(1, 2, 16, 16));
        row3.setOpaque(false);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));
        row3.setAlignmentX(0f);
        row3.add(AdminUiHelpers.wrapChartCard("Best-Selling Products", "Units & Client Demand Index", bestSellersChart));
        row3.add(AdminUiHelpers.wrapChartCard("Category Sales", "Department Revenue Contribution (INR)", categorySalesChart));
        add(row3);

        refreshData(0);
    }

    public void refreshData(int externalCustomerCount) {
        int custCount = Math.max(externalCustomerCount, store.getAllCustomerRecords().size());
        valRevenue.setText(ThemePalette.formatInr(store.getSampleRevenue()));
        valOrders.setText(store.getAllSampleOrders().size() + " Orders");
        valProducts.setText(store.getAllAdminProducts().size() + " Styles");
        valCustomers.setText(custCount + " Members");
        valPending.setText(store.getPendingOrdersCount() + " Pending");
        valLowStock.setText(store.getLowStockProductsCount() + " Alerts");

        Map<String, Integer> monthly = store.getMonthlyRevenueSeries();
        salesOverviewChart.setData(monthly);
        monthlyRevenueChart.setData(monthly);
        weeklySalesChart.setData(store.getWeeklySalesSeries());
        ordersStatusChart.setData(store.getOrderCountByStatus());
        categorySalesChart.setData(store.getRevenueByDepartment());

        Map<String, Integer> bestMap = new LinkedHashMap<>();
        List<ProductItem> top = store.getBestSellingProducts(5);
        for (ProductItem p : top) {
            bestMap.put(p.getName(), p.getReviewCount());
        }
        bestSellersChart.setData(bestMap);
    }
}
