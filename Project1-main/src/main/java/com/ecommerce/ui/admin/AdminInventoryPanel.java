package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * NEXUS LUXE Admin Inventory Management Module.
 * Features size-wise stock tracking (e.g., S-8, M-12, L-6, XL-3), low-stock alerts, and live storefront updates.
 */
public class AdminInventoryPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;
    private final Runnable onDataChanged;

    private final JLabel lblTotalUnits = new JLabel();
    private final JLabel lblHealthy = new JLabel();
    private final JLabel lblLowStock = new JLabel();
    private final JLabel lblOutStock = new JLabel();
    private final JLabel alertBannerLabel = new JLabel();

    private final ModernField searchField = new ModernField("Filter inventory by product ID or name...", ModernField.IconType.SEARCH);
    private final JComboBox<String> statusFilter = AdminUiHelpers.styledCombo(new String[]{"All Stock", "IN STOCK", "LOW STOCK", "OUT OF STOCK"});

    private DefaultTableModel model;
    private JTable table;
    private final JPanel sizeEditorBody = new JPanel();
    private final JLabel sizeEditorHeader = new JLabel("Select a Product Row");
    private final Map<String, JSpinner> sizeSpinners = new LinkedHashMap<>();
    private ProductItem currentSelected;

    public AdminInventoryPanel(StatusToastBanner statusBanner, Runnable onDataChanged) {
        this.statusBanner = statusBanner;
        this.onDataChanged = onDataChanged;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));

        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 14, 0));
        summaryRow.setOpaque(false);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        summaryRow.setAlignmentX(0f);
        summaryRow.add(AdminUiHelpers.createMetricCard("TOTAL INVENTORY UNITS", lblTotalUnits, new JLabel("Across All Sizes & Colors"), ThemePalette.ACCENT_BURGUNDY));
        summaryRow.add(AdminUiHelpers.createMetricCard("IN STOCK STYLES", lblHealthy, new JLabel("Available Quantity > 3"), ThemePalette.SEMANTIC_SAGE));
        summaryRow.add(AdminUiHelpers.createMetricCard("LOW STOCK ALERTS", lblLowStock, new JLabel("SKU or Size Qty <= 3"), ThemePalette.SEMANTIC_AMBER));
        summaryRow.add(AdminUiHelpers.createMetricCard("OUT OF STOCK", lblOutStock, new JLabel("Requires Restock"), ThemePalette.SEMANTIC_CRIMSON));
        north.add(summaryRow);
        north.add(Box.createVerticalStrut(10));

        RoundedPanel alertBox = new RoundedPanel(12, new java.awt.Color(0xFD, 0xF3, 0xEA), ThemePalette.SEMANTIC_AMBER);
        alertBox.setShadowEnabled(false);
        alertBox.setLayout(new BorderLayout());
        alertBox.setBorder(new EmptyBorder(8, 14, 8, 14));
        alertBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        alertBox.setAlignmentX(0f);
        alertBannerLabel.setFont(ThemePalette.FONT_SMALL);
        alertBannerLabel.setForeground(ThemePalette.SEMANTIC_AMBER);
        alertBox.add(alertBannerLabel, BorderLayout.CENTER);
        north.add(alertBox);
        north.add(Box.createVerticalStrut(10));

        RoundedPanel filterBar = new RoundedPanel(14, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        filterBar.setAlignmentX(0f);
        searchField.setPreferredSize(new Dimension(280, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        statusFilter.addActionListener(e -> refreshData());
        filterBar.add(searchField);
        filterBar.add(statusFilter);
        north.add(filterBar);

        add(north, BorderLayout.NORTH);

        // Split Center: Inventory Table + Size-Wise Stock Editor Drawer
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        String[] cols = {"Product ID", "Product Name", "Category", "Sizes Breakdown", "Colors", "Available Qty", "Stock Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = AdminUiHelpers.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(76);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(185);
        table.getColumnModel().getColumn(6).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> loadSizeEditorForSelection());
        center.add(AdminUiHelpers.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel drawer = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        drawer.setPreferredSize(new Dimension(320, 420));
        drawer.setLayout(new BorderLayout(0, 12));
        drawer.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel drawerTop = new JPanel();
        drawerTop.setOpaque(false);
        drawerTop.setLayout(new BoxLayout(drawerTop, BoxLayout.Y_AXIS));
        JLabel dEye = new JLabel("SIZE-WISE STOCK MANAGEMENT");
        dEye.setFont(ThemePalette.FONT_BADGE);
        dEye.setForeground(ThemePalette.ACCENT_BURGUNDY);
        drawerTop.add(dEye);
        sizeEditorHeader.setFont(ThemePalette.FONT_CARD_TITLE);
        sizeEditorHeader.setForeground(ThemePalette.TEXT_CHARCOAL);
        drawerTop.add(sizeEditorHeader);
        drawer.add(drawerTop, BorderLayout.NORTH);

        sizeEditorBody.setOpaque(false);
        sizeEditorBody.setLayout(new BoxLayout(sizeEditorBody, BoxLayout.Y_AXIS));
        drawer.add(sizeEditorBody, BorderLayout.CENTER);

        JPanel drawerBtns = new JPanel(new GridLayout(2, 1, 0, 8));
        drawerBtns.setOpaque(false);
        PrimaryButton saveSizeBtn = new PrimaryButton("Save Size Quantities");
        saveSizeBtn.addActionListener(e -> saveSizeQuantities());
        SecondaryButton quickRestockBtn = new SecondaryButton("+5 Units Per Size", ThemePalette.BORDER_BEIGE);
        quickRestockBtn.addActionListener(e -> {
            if (currentSelected == null) return;
            for (JSpinner sp : sizeSpinners.values()) {
                sp.setValue(((Number) sp.getValue()).intValue() + 5);
            }
            saveSizeQuantities();
        });
        drawerBtns.add(saveSizeBtn);
        drawerBtns.add(quickRestockBtn);
        drawer.add(drawerBtns, BorderLayout.SOUTH);

        center.add(drawer, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        refreshData();
    }

    private void loadSizeEditorForSelection() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        String sku = (String) model.getValueAt(r, 0);
        currentSelected = store.findBySku(sku);
        sizeEditorBody.removeAll();
        sizeSpinners.clear();

        if (currentSelected != null) {
            sizeEditorHeader.setText(currentSelected.getSku() + " • " + currentSelected.getName());
            for (Map.Entry<String, Integer> entry : currentSelected.getSizeStock().entrySet()) {
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                row.setBorder(new EmptyBorder(4, 0, 4, 0));

                int qty = entry.getValue();
                JLabel szLbl = new JLabel(entry.getKey() + (qty == 0 ? "  (OUT)" : (qty <= 3 ? "  (LOW)" : "")));
                szLbl.setFont(ThemePalette.FONT_BODY_BOLD);
                szLbl.setForeground(qty == 0 ? ThemePalette.SEMANTIC_CRIMSON : (qty <= 3 ? ThemePalette.SEMANTIC_AMBER : ThemePalette.TEXT_CHARCOAL));

                JSpinner spin = new JSpinner(new SpinnerNumberModel(qty, 0, 999, 1));
                spin.setPreferredSize(new Dimension(88, 30));
                sizeSpinners.put(entry.getKey(), spin);

                row.add(szLbl, BorderLayout.CENTER);
                row.add(spin, BorderLayout.EAST);
                sizeEditorBody.add(row);
            }
        }
        sizeEditorBody.revalidate();
        sizeEditorBody.repaint();
    }

    private void saveSizeQuantities() {
        if (currentSelected == null) {
            statusBanner.showMessage("Select a product row first.", StatusToastBanner.Type.INFO);
            return;
        }
        Map<String, Integer> updated = new LinkedHashMap<>();
        for (Map.Entry<String, JSpinner> e : sizeSpinners.entrySet()) {
            updated.put(e.getKey(), ((Number) e.getValue().getValue()).intValue());
        }
        currentSelected.setAllSizeStock(updated);
        refreshData();
        onDataChanged.run();
        statusBanner.showMessage("Updated size-wise stock for " + currentSelected.getSku() + " (Total: " + currentSelected.getStockQty() + " units).", StatusToastBanner.Type.SUCCESS);
    }

    public void refreshData() {
        int totalUnits = 0, healthy = 0, low = 0, out = 0;
        StringBuilder lowNames = new StringBuilder();
        for (ProductItem p : store.getAllAdminProducts()) {
            totalUnits += p.getStockQty();
            if (p.getStockQty() <= 0) {
                out++;
            } else if (p.getStockQty() <= 3 || p.hasLowStockSize()) {
                low++;
                if (low <= 4) {
                    if (lowNames.length() > 0) lowNames.append(", ");
                    lowNames.append(p.getSku()).append(" (").append(p.getName()).append(")");
                }
            } else {
                healthy++;
            }
        }
        lblTotalUnits.setText(String.valueOf(totalUnits));
        lblHealthy.setText(healthy + " SKUs");
        lblLowStock.setText(low + " Alerts");
        lblOutStock.setText(out + " SKUs");
        alertBannerLabel.setText(low == 0 && out == 0
            ? "All fashion inventory levels are healthy across every size."
            : "LOW STOCK ALERT (" + (low + out) + " SKUs): " + lowNames + (low > 4 ? " ..." : ""));

        String selectedSku = currentSelected != null ? currentSelected.getSku() : null;
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String st = (String) statusFilter.getSelectedItem();

        for (ProductItem p : store.getAllAdminProducts()) {
            if (!q.isEmpty() && !p.getSku().toLowerCase(Locale.ROOT).contains(q) && !p.getName().toLowerCase(Locale.ROOT).contains(q)) continue;
            if (st != null && !"All Stock".equals(st) && !st.equalsIgnoreCase(p.getStockStatusLabel())) continue;

            StringBuilder szSummary = new StringBuilder();
            p.getSizeStock().forEach((k, v) -> {
                if (szSummary.length() > 0) szSummary.append(" | ");
                szSummary.append(k).append("-").append(v);
            });

            model.addRow(new Object[]{
                p.getSku(), p.getName(), p.getSubcategory(), szSummary.toString(),
                String.join(", ", p.getColors()), p.getStockQty(), p.getStockStatusLabel()
            });
        }

        if (selectedSku != null) {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (selectedSku.equals(model.getValueAt(r, 0))) {
                    table.setRowSelectionInterval(r, r);
                    loadSizeEditorForSelection();
                    return;
                }
            }
        }
        if (model.getRowCount() > 0 && table.getSelectedRow() < 0) {
            table.setRowSelectionInterval(0, 0);
            loadSizeEditorForSelection();
        }
    }
}
