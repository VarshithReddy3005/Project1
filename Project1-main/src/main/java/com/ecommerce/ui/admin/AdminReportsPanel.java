package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.OrderPreview;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

/**
 * NEXUS LUXE Admin Reports & Analytics Module.
 * Clearly communicates demo-mode transaction basis and renders revenue, product, category & customer reports.
 */
public class AdminReportsPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();

    private final JLabel lblGrossRev = new JLabel();
    private final JLabel lblAvgOrder = new JLabel();
    private final JLabel lblTopDept = new JLabel();
    private final JLabel lblCustStats = new JLabel();

    private final AdminCharts.AreaLineChartPanel monthlyChart = new AdminCharts.AreaLineChartPanel();
    private final AdminCharts.BarChartPanel categoryChart = new AdminCharts.BarChartPanel(false, true);

    private DefaultTableModel topProductsModel;
    private DefaultTableModel categoryPerfModel;

    public AdminReportsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(4, 4, 24, 8));

        // Explicit Demo Analytics Disclosure Banner
        RoundedPanel banner = new RoundedPanel(14, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        banner.setShadowEnabled(false);
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(new EmptyBorder(10, 16, 10, 16));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        banner.setAlignmentX(0f);

        JLabel note = new JLabel("DEMO TRANSACTION ANALYTICS  •  Reports below reflect demo seed transactions plus live orders placed during this session.");
        note.setFont(ThemePalette.FONT_SMALL);
        note.setForeground(ThemePalette.ACCENT_BURGUNDY);
        banner.add(note, BorderLayout.CENTER);

        SecondaryButton exportBtn = new SecondaryButton("Preview CSV Export", ThemePalette.ACCENT_BURGUNDY);
        exportBtn.addActionListener(e -> showCsvPreviewDialog());
        banner.add(exportBtn, BorderLayout.EAST);
        add(banner);
        add(Box.createVerticalStrut(14));

        // 4 KPI Summary Cards
        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        kpis.setAlignmentX(0f);
        kpis.add(AdminUiHelpers.createMetricCard("DEMO SESSION REVENUE", lblGrossRev, new JLabel("Excludes Cancelled Orders"), ThemePalette.ACCENT_BURGUNDY));
        kpis.add(AdminUiHelpers.createMetricCard("AVERAGE ORDER VALUE", lblAvgOrder, new JLabel("Per Confirmed Basket"), ThemePalette.SEMANTIC_SAGE));
        kpis.add(AdminUiHelpers.createMetricCard("TOP CATEGORY", lblTopDept, new JLabel("Highest Sales Share"), ThemePalette.ACCENT_BURGUNDY));
        kpis.add(AdminUiHelpers.createMetricCard("ACTIVE CLIENT BASE", lblCustStats, new JLabel("Registered Demo Profiles"), ThemePalette.SEMANTIC_AMBER));
        add(kpis);
        add(Box.createVerticalStrut(16));

        // Charts Row
        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 16));
        charts.setOpaque(false);
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 275));
        charts.setAlignmentX(0f);
        charts.add(AdminUiHelpers.wrapChartCard("Monthly Sales Revenue", "6-Month Fashion Storefront Performance (Demo Data)", monthlyChart));
        charts.add(AdminUiHelpers.wrapChartCard("Category Performance", "Department Gross Sales (INR)", categoryChart));
        add(charts);
        add(Box.createVerticalStrut(16));

        // Tables Row: Best-Selling Products + Category Performance Report
        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 16));
        tables.setOpaque(false);
        tables.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        tables.setAlignmentX(0f);

        topProductsModel = new DefaultTableModel(new String[]{"SKU", "Best-Selling Style", "Rating", "Reviews", "Price", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable topTbl = AdminUiHelpers.createStyledTable(topProductsModel);
        tables.add(AdminUiHelpers.wrapChartCard("Product Performance Leaderboard", "Ranked by Client Reviews & Demand", AdminUiHelpers.wrapTable(topTbl)));

        categoryPerfModel = new DefaultTableModel(new String[]{"Department", "Styles Count", "Total Stock Units", "Demo Sales (INR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable catTbl = AdminUiHelpers.createStyledTable(categoryPerfModel);
        tables.add(AdminUiHelpers.wrapChartCard("Category Performance Ledger", "Inventory Depth vs Demo Revenue", AdminUiHelpers.wrapTable(catTbl)));

        add(tables);
        refreshData();
    }

    public void refreshData() {
        List<OrderPreview> orders = store.getAllSampleOrders();
        int rev = store.getSampleRevenue();
        int activeOrd = 0;
        for (OrderPreview o : orders) {
            if (!"Cancelled".equalsIgnoreCase(o.getStatus())) activeOrd++;
        }
        int aov = activeOrd == 0 ? 0 : rev / activeOrd;

        Map<String, Integer> deptRev = store.getRevenueByDepartment();
        String bestDept = "WOMEN";
        int bestVal = -1;
        for (Map.Entry<String, Integer> e : deptRev.entrySet()) {
            if (e.getValue() > bestVal) {
                bestVal = e.getValue();
                bestDept = e.getKey();
            }
        }

        lblGrossRev.setText(ThemePalette.formatInr(rev));
        lblAvgOrder.setText(ThemePalette.formatInr(aov));
        lblTopDept.setText(bestDept);
        lblCustStats.setText(store.getAllCustomerRecords().size() + " Clients");

        monthlyChart.setData(store.getMonthlyRevenueSeries());
        categoryChart.setData(deptRev);

        topProductsModel.setRowCount(0);
        for (ProductItem p : store.getBestSellingProducts(8)) {
            topProductsModel.addRow(new Object[]{
                p.getSku(), p.getName(), String.format("%.1f / 5.0", p.getRating()),
                p.getReviewCount(), ThemePalette.formatInr(p.getPrice()), p.getStockQty()
            });
        }

        categoryPerfModel.setRowCount(0);
        for (Map.Entry<String, Integer> e : deptRev.entrySet()) {
            String dept = e.getKey();
            int styles = 0, units = 0;
            for (ProductItem p : store.getAllAdminProducts()) {
                if (p.getDepartment().equalsIgnoreCase(dept)) {
                    styles++;
                    units += p.getStockQty();
                }
            }
            categoryPerfModel.addRow(new Object[]{
                dept, styles, units, ThemePalette.formatInr(e.getValue())
            });
        }
    }

    private void showCsvPreviewDialog() {
        StringBuilder csv = new StringBuilder();
        csv.append("# NEXUS LUXE Demo Analytics Export\n");
        csv.append("Department,StylesCount,StockUnits,DemoRevenueINR\n");
        for (int r = 0; r < categoryPerfModel.getRowCount(); r++) {
            csv.append(categoryPerfModel.getValueAt(r, 0)).append(',')
               .append(categoryPerfModel.getValueAt(r, 1)).append(',')
               .append(categoryPerfModel.getValueAt(r, 2)).append(',')
               .append(categoryPerfModel.getValueAt(r, 3).toString().replace(",", "")).append('\n');
        }
        csv.append("\n# Best-Selling Fashion Styles\nSKU,Name,Reviews,Price\n");
        for (int r = 0; r < topProductsModel.getRowCount(); r++) {
            csv.append(topProductsModel.getValueAt(r, 0)).append(",\"")
               .append(topProductsModel.getValueAt(r, 1)).append("\",")
               .append(topProductsModel.getValueAt(r, 3)).append(',')
               .append(topProductsModel.getValueAt(r, 4)).append('\n');
        }

        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Analytics Report CSV Preview (Demo Data)", true);
        dlg.setSize(620, 420);
        dlg.setLocationRelativeTo(owner);
        JTextArea area = new JTextArea(csv.toString());
        area.setEditable(false);
        area.setFont(ThemePalette.FONT_SMALL);
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        dlg.setContentPane(new JScrollPane(area));
        dlg.setVisible(true);
    }
}
