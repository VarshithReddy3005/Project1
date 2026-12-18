package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CustomerRecord;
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
import java.util.List;
import java.util.Locale;

/**
 * NEXUS LUXE Admin Customer Management Module.
 * Never exposes customer passwords; supports search, filtering, account status management, and order history inspection.
 */
public class AdminCustomersPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;

    private final ModernField searchField = new ModernField("Search customer ID, name, email, or phone...", ModernField.IconType.SEARCH);
    private final JComboBox<String> statusFilter = AdminUiHelpers.styledCombo(new String[]{"All Accounts", "Active", "VIP", "Suspended"});

    private DefaultTableModel model;
    private JTable table;
    private CustomerRecord selectedCustomer;

    private final JLabel detName = new JLabel("Select a Customer");
    private final JLabel detMeta = new JLabel();
    private final JComboBox<String> accountStatusBox = AdminUiHelpers.styledCombo(new String[]{"Active", "VIP", "Suspended"});
    private final JPanel ordersHistoryPanel = new JPanel();

    public AdminCustomersPanel(StatusToastBanner statusBanner) {
        this.statusBanner = statusBanner;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        RoundedPanel top = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        statusFilter.addActionListener(e -> refreshData());
        top.add(searchField);
        top.add(statusFilter);
        JLabel privNote = new JLabel("  •  Privacy Protected: Credentials hidden");
        privNote.setFont(ThemePalette.FONT_SMALL);
        privNote.setForeground(ThemePalette.TEXT_MUTED);
        top.add(privNote);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        String[] cols = {"Customer ID", "Name", "Email", "Phone", "Registered", "Orders", "Total Spend", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = AdminUiHelpers.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(135);
        table.getColumnModel().getColumn(2).setPreferredWidth(175);
        table.getColumnModel().getColumn(5).setPreferredWidth(56);
        table.getColumnModel().getColumn(7).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> loadCustomerDetails());
        center.add(AdminUiHelpers.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel drawer = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        drawer.setPreferredSize(new Dimension(330, 460));
        drawer.setLayout(new BorderLayout(0, 10));
        drawer.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel dTop = new JPanel();
        dTop.setOpaque(false);
        dTop.setLayout(new BoxLayout(dTop, BoxLayout.Y_AXIS));
        JLabel eye = new JLabel("CUSTOMER PROFILE & HISTORY");
        eye.setFont(ThemePalette.FONT_BADGE);
        eye.setForeground(ThemePalette.ACCENT_BURGUNDY);
        dTop.add(eye);
        detName.setFont(ThemePalette.FONT_H2);
        detName.setForeground(ThemePalette.TEXT_CHARCOAL);
        dTop.add(detName);
        dTop.add(Box.createVerticalStrut(6));
        detMeta.setFont(ThemePalette.FONT_SMALL);
        detMeta.setForeground(ThemePalette.TEXT_MUTED);
        dTop.add(detMeta);
        dTop.add(Box.createVerticalStrut(10));
        dTop.add(AdminUiHelpers.fieldLabel("CUSTOMER ORDER HISTORY"));
        drawer.add(dTop, BorderLayout.NORTH);

        ordersHistoryPanel.setOpaque(false);
        ordersHistoryPanel.setLayout(new BoxLayout(ordersHistoryPanel, BoxLayout.Y_AXIS));
        JScrollPane hSp = new JScrollPane(ordersHistoryPanel);
        hSp.setBorder(null);
        hSp.getViewport().setBackground(ThemePalette.CARD_WHITE);
        drawer.add(hSp, BorderLayout.CENTER);

        JPanel dFoot = new JPanel();
        dFoot.setOpaque(false);
        dFoot.setLayout(new BoxLayout(dFoot, BoxLayout.Y_AXIS));
        dFoot.add(AdminUiHelpers.fieldLabel("ACCOUNT STATUS"));
        dFoot.add(Box.createVerticalStrut(4));
        accountStatusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        accountStatusBox.setAlignmentX(0f);
        dFoot.add(accountStatusBox);
        dFoot.add(Box.createVerticalStrut(10));
        PrimaryButton saveSt = new PrimaryButton("Update Account Status");
        saveSt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveSt.setAlignmentX(0f);
        saveSt.addActionListener(e -> {
            if (selectedCustomer == null) return;
            selectedCustomer.setAccountStatus((String) accountStatusBox.getSelectedItem());
            refreshData();
            statusBanner.showMessage("Customer " + selectedCustomer.getFullName() + " marked " + selectedCustomer.getAccountStatus() + ".", StatusToastBanner.Type.SUCCESS);
        });
        dFoot.add(saveSt);
        drawer.add(dFoot, BorderLayout.SOUTH);

        center.add(drawer, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        refreshData();
    }

    private void loadCustomerDetails() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        String cid = (String) model.getValueAt(r, 0);
        selectedCustomer = null;
        for (CustomerRecord c : store.getAllCustomerRecords()) {
            if (c.getCustomerId().equals(cid)) {
                selectedCustomer = c;
                break;
            }
        }
        ordersHistoryPanel.removeAll();
        if (selectedCustomer != null) {
            detName.setText(selectedCustomer.getFullName());
            int cnt = store.getCustomerOrderCount(selectedCustomer.getUsername());
            int spend = store.getCustomerTotalSpend(selectedCustomer.getUsername());
            detMeta.setText("<html>"
                + "<b>ID:</b> " + selectedCustomer.getCustomerId() + " (@" + selectedCustomer.getUsername() + ")<br/>"
                + "<b>Email:</b> " + selectedCustomer.getEmail() + "<br/>"
                + "<b>Phone:</b> " + selectedCustomer.getPhone() + "<br/>"
                + "<b>Member Since:</b> " + selectedCustomer.getRegistrationDate() + "<br/>"
                + "<b>Orders:</b> " + cnt + "  •  <b>Lifetime Spend:</b> " + ThemePalette.formatInr(spend)
                + "</html>");
            accountStatusBox.setSelectedItem(selectedCustomer.getAccountStatus());

            List<OrderPreview> orders = store.getOrdersForCustomer(selectedCustomer.getUsername());
            if (orders.isEmpty()) {
                JLabel empty = new JLabel("No orders placed yet in this session.");
                empty.setFont(ThemePalette.FONT_SMALL);
                empty.setForeground(ThemePalette.TEXT_MUTED);
                ordersHistoryPanel.add(empty);
            } else {
                for (OrderPreview o : orders) {
                    RoundedPanel card = new RoundedPanel(10, ThemePalette.BG_IVORY, ThemePalette.BORDER_BEIGE);
                    card.setShadowEnabled(false);
                    card.setLayout(new BorderLayout(6, 2));
                    card.setBorder(new EmptyBorder(8, 10, 8, 10));
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
                    card.setAlignmentX(0f);
                    JLabel top = new JLabel("<html><b>#" + o.getOrderNumber() + "</b> • " + o.getStatus() + "<br/>" + o.getCreatedAt() + "</html>");
                    top.setFont(ThemePalette.FONT_SMALL);
                    JLabel tot = new JLabel(ThemePalette.formatInr(o.getTotalAmount()));
                    tot.setFont(ThemePalette.FONT_BODY_BOLD);
                    tot.setForeground(ThemePalette.ACCENT_BURGUNDY);
                    card.add(top, BorderLayout.CENTER);
                    card.add(tot, BorderLayout.EAST);
                    ordersHistoryPanel.add(card);
                    ordersHistoryPanel.add(Box.createVerticalStrut(6));
                }
            }
        }
        ordersHistoryPanel.revalidate();
        ordersHistoryPanel.repaint();
    }

    public void refreshData() {
        String prevId = selectedCustomer != null ? selectedCustomer.getCustomerId() : null;
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String sf = (String) statusFilter.getSelectedItem();

        for (CustomerRecord c : store.getAllCustomerRecords()) {
            if (!q.isEmpty()) {
                boolean match = c.getCustomerId().toLowerCase(Locale.ROOT).contains(q)
                    || c.getFullName().toLowerCase(Locale.ROOT).contains(q)
                    || c.getEmail().toLowerCase(Locale.ROOT).contains(q)
                    || c.getPhone().toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            if (sf != null && !"All Accounts".equals(sf) && !sf.equalsIgnoreCase(c.getAccountStatus())) continue;

            int cnt = store.getCustomerOrderCount(c.getUsername());
            int spend = store.getCustomerTotalSpend(c.getUsername());
            model.addRow(new Object[]{
                c.getCustomerId(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                c.getRegistrationDate(),
                cnt,
                ThemePalette.formatInr(spend),
                c.getAccountStatus()
            });
        }
        if (prevId != null) {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (prevId.equals(model.getValueAt(r, 0))) {
                    table.setRowSelectionInterval(r, r);
                    loadCustomerDetails();
                    return;
                }
            }
        }
        if (model.getRowCount() > 0 && table.getSelectedRow() < 0) {
            table.setRowSelectionInterval(0, 0);
            loadCustomerDetails();
        }
    }
}
