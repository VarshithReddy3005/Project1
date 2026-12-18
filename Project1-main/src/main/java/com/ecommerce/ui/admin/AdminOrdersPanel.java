package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.OrderLinePreview;
import com.ecommerce.ui.customer.UiMockStore.OrderPreview;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Locale;

/**
 * NEXUS LUXE Admin Order Management Module.
 * Displays complete order ledger with status/payment updates reflected in Customer Order History.
 */
public class AdminOrdersPanel extends JPanel {

    private static final String[] ORDER_STATUSES = {"Pending", "Confirmed", "Processing", "Shipped", "Delivered", "Cancelled"};
    private static final String[] PAYMENT_STATUSES = {"Paid", "Pending", "Refunded"};

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;
    private final Runnable onDataChanged;

    private final ModernField searchField = new ModernField("Search order ID, customer, or city...", ModernField.IconType.SEARCH);
    private final JComboBox<String> statusFilter = AdminUiHelpers.styledCombo(
        new String[]{"All Order Statuses", "Pending", "Confirmed", "Processing", "Shipped", "Delivered", "Cancelled"});
    private final JComboBox<String> payFilter = AdminUiHelpers.styledCombo(
        new String[]{"All Payments", "Paid", "Pending", "Refunded"});

    private DefaultTableModel model;
    private JTable table;
    private OrderPreview selectedOrder;

    private final JLabel detHeader = new JLabel("Select an Order");
    private final JLabel detCustomer = new JLabel();
    private final JLabel detAddress = new JLabel();
    private final JLabel detPayment = new JLabel();
    private final JPanel detItemsPanel = new JPanel();
    private final JComboBox<String> editStatusBox = AdminUiHelpers.styledCombo(ORDER_STATUSES);
    private final JComboBox<String> editPayBox = AdminUiHelpers.styledCombo(PAYMENT_STATUSES);

    public AdminOrdersPanel(StatusToastBanner statusBanner, Runnable onDataChanged) {
        this.statusBanner = statusBanner;
        this.onDataChanged = onDataChanged;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        RoundedPanel top = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchField.setPreferredSize(new Dimension(270, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        statusFilter.addActionListener(e -> refreshData());
        payFilter.addActionListener(e -> refreshData());
        top.add(searchField);
        top.add(statusFilter);
        top.add(payFilter);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        String[] cols = {"Order ID", "Customer", "Order Date", "Product Details", "Qty", "Total", "Method", "Pay Status", "Address", "Order Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = AdminUiHelpers.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(76);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setPreferredWidth(190);
        table.getColumnModel().getColumn(4).setPreferredWidth(40);
        table.getColumnModel().getColumn(7).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> loadOrderDetails());
        center.add(AdminUiHelpers.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel drawer = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        drawer.setPreferredSize(new Dimension(330, 460));
        drawer.setLayout(new BorderLayout(0, 10));
        drawer.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel dTop = new JPanel();
        dTop.setOpaque(false);
        dTop.setLayout(new BoxLayout(dTop, BoxLayout.Y_AXIS));
        JLabel eye = new JLabel("ORDER INSPECTOR & FULFILLMENT");
        eye.setFont(ThemePalette.FONT_BADGE);
        eye.setForeground(ThemePalette.ACCENT_BURGUNDY);
        dTop.add(eye);
        detHeader.setFont(ThemePalette.FONT_H2);
        detHeader.setForeground(ThemePalette.TEXT_CHARCOAL);
        dTop.add(detHeader);
        dTop.add(Box.createVerticalStrut(8));

        detCustomer.setFont(ThemePalette.FONT_SMALL);
        detAddress.setFont(ThemePalette.FONT_SMALL);
        detPayment.setFont(ThemePalette.FONT_SMALL);
        dTop.add(detCustomer);
        dTop.add(Box.createVerticalStrut(4));
        dTop.add(detAddress);
        dTop.add(Box.createVerticalStrut(4));
        dTop.add(detPayment);
        dTop.add(Box.createVerticalStrut(10));
        dTop.add(AdminUiHelpers.fieldLabel("ORDER ITEMS"));
        drawer.add(dTop, BorderLayout.NORTH);

        detItemsPanel.setOpaque(false);
        detItemsPanel.setLayout(new BoxLayout(detItemsPanel, BoxLayout.Y_AXIS));
        JScrollPane itemsSp = new JScrollPane(detItemsPanel);
        itemsSp.setBorder(null);
        itemsSp.getViewport().setBackground(ThemePalette.CARD_WHITE);
        drawer.add(itemsSp, BorderLayout.CENTER);

        JPanel dFoot = new JPanel();
        dFoot.setOpaque(false);
        dFoot.setLayout(new BoxLayout(dFoot, BoxLayout.Y_AXIS));
        dFoot.add(AdminUiHelpers.fieldLabel("UPDATE ORDER STATUS"));
        dFoot.add(Box.createVerticalStrut(4));
        editStatusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        editStatusBox.setAlignmentX(0f);
        dFoot.add(editStatusBox);
        dFoot.add(Box.createVerticalStrut(8));

        dFoot.add(AdminUiHelpers.fieldLabel("UPDATE PAYMENT STATUS (DEMO)"));
        dFoot.add(Box.createVerticalStrut(4));
        editPayBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        editPayBox.setAlignmentX(0f);
        dFoot.add(editPayBox);
        dFoot.add(Box.createVerticalStrut(12));

        PrimaryButton applyBtn = new PrimaryButton("Save Order Updates");
        applyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        applyBtn.setAlignmentX(0f);
        applyBtn.addActionListener(e -> applyOrderUpdates());
        dFoot.add(applyBtn);

        drawer.add(dFoot, BorderLayout.SOUTH);
        center.add(drawer, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        refreshData();
    }

    private void loadOrderDetails() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        String ordId = (String) model.getValueAt(r, 0);
        selectedOrder = null;
        for (OrderPreview o : store.getAllSampleOrders()) {
            if (o.getOrderNumber().equals(ordId)) {
                selectedOrder = o;
                break;
            }
        }
        detItemsPanel.removeAll();
        if (selectedOrder != null) {
            detHeader.setText("#" + selectedOrder.getOrderNumber() + "  •  " + ThemePalette.formatInr(selectedOrder.getTotalAmount()));
            detCustomer.setText("<html><b>Customer:</b> " + selectedOrder.getRecipientName() + " (@" + selectedOrder.getCustomerUsername() + ")</html>");
            detAddress.setText("<html><b>Delivery:</b> " + selectedOrder.getStreetAddress() + ", " + selectedOrder.getCity() + " " + selectedOrder.getPostalCode() + "</html>");
            String coup = selectedOrder.getAppliedCouponCode().isEmpty() ? "" : " | Coupon: " + selectedOrder.getAppliedCouponCode() + " (-" + ThemePalette.formatInr(selectedOrder.getDiscountAmount()) + ")";
            detPayment.setText("<html><b>Payment:</b> " + selectedOrder.getPaymentMethod() + coup + "</html>");

            for (OrderLinePreview line : selectedOrder.getItems()) {
                RoundedPanel itemBox = new RoundedPanel(10, ThemePalette.BG_IVORY, ThemePalette.BORDER_BEIGE);
                itemBox.setShadowEnabled(false);
                itemBox.setLayout(new BorderLayout(8, 2));
                itemBox.setBorder(new EmptyBorder(8, 10, 8, 10));
                itemBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
                itemBox.setAlignmentX(0f);
                JLabel nm = new JLabel("<html><b>" + line.getQuantity() + "× " + line.getProductName() + "</b><br/>Size: " + line.getSize() + " • Color: " + line.getColor() + "</html>");
                nm.setFont(ThemePalette.FONT_SMALL);
                nm.setForeground(ThemePalette.TEXT_CHARCOAL);
                JLabel pr = new JLabel(ThemePalette.formatInr(line.getLineTotal()));
                pr.setFont(ThemePalette.FONT_BODY_BOLD);
                pr.setForeground(ThemePalette.ACCENT_BURGUNDY);
                itemBox.add(nm, BorderLayout.CENTER);
                itemBox.add(pr, BorderLayout.EAST);
                detItemsPanel.add(itemBox);
                detItemsPanel.add(Box.createVerticalStrut(6));
            }
            editStatusBox.setSelectedItem(selectedOrder.getStatus());
            editPayBox.setSelectedItem(selectedOrder.getPaymentStatus());
        }
        detItemsPanel.revalidate();
        detItemsPanel.repaint();
    }

    private void applyOrderUpdates() {
        if (selectedOrder == null) {
            statusBanner.showMessage("Select an order row first.", StatusToastBanner.Type.INFO);
            return;
        }
        String newSt = (String) editStatusBox.getSelectedItem();
        String newPay = (String) editPayBox.getSelectedItem();
        store.updateOrderStatus(selectedOrder.getOrderNumber(), newSt);
        store.updateOrderPaymentStatus(selectedOrder.getOrderNumber(), newPay);
        refreshData();
        onDataChanged.run();
        statusBanner.showMessage("Order #" + selectedOrder.getOrderNumber() + " updated to " + newSt + " (" + newPay + ") — synced to Customer History.", StatusToastBanner.Type.SUCCESS);
    }

    public void refreshData() {
        String prevOrder = selectedOrder != null ? selectedOrder.getOrderNumber() : null;
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String sf = (String) statusFilter.getSelectedItem();
        String pf = (String) payFilter.getSelectedItem();

        for (OrderPreview o : store.getAllSampleOrders()) {
            if (!q.isEmpty()) {
                boolean match = o.getOrderNumber().toLowerCase(Locale.ROOT).contains(q)
                    || o.getRecipientName().toLowerCase(Locale.ROOT).contains(q)
                    || o.getCustomerUsername().toLowerCase(Locale.ROOT).contains(q)
                    || o.getCity().toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            if (sf != null && !"All Order Statuses".equals(sf) && !sf.equalsIgnoreCase(o.getStatus())) continue;
            if (pf != null && !"All Payments".equals(pf) && !pf.equalsIgnoreCase(o.getPaymentStatus())) continue;

            model.addRow(new Object[]{
                o.getOrderNumber(),
                o.getRecipientName(),
                o.getCreatedAt(),
                o.getItemsSummary(),
                o.getTotalQuantity(),
                ThemePalette.formatInr(o.getTotalAmount()),
                o.getPaymentMethod(),
                o.getPaymentStatus(),
                o.getStreetAddress() + ", " + o.getCity(),
                o.getStatus()
            });
        }

        if (prevOrder != null) {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (prevOrder.equals(model.getValueAt(r, 0))) {
                    table.setRowSelectionInterval(r, r);
                    loadOrderDetails();
                    return;
                }
            }
        }
        if (model.getRowCount() > 0 && table.getSelectedRow() < 0) {
            table.setRowSelectionInterval(0, 0);
            loadOrderDetails();
        }
    }
}
