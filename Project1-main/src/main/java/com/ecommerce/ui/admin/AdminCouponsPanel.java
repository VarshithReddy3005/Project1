package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CouponRecord;
import com.ecommerce.ui.customer.UiMockStore.CouponValidationResult;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernCheckBox;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

/**
 * NEXUS LUXE Admin Discounts & Coupons Management Module.
 * Synchronizes directly with Demo Checkout coupon validation.
 */
public class AdminCouponsPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;

    private DefaultTableModel model;
    private JTable table;

    private final ModernField codeField = new ModernField("Coupon Code (e.g., WINTER25)", ModernField.IconType.NONE);
    private final JComboBox<String> typeBox = AdminUiHelpers.styledCombo(new String[]{"PERCENT", "FIXED"});
    private final ModernField valueField = new ModernField("Discount Value (e.g., 25)", ModernField.IconType.NONE);
    private final ModernField minField = new ModernField("Min Purchase INR (e.g., 1500)", ModernField.IconType.NONE);
    private final ModernField expiryField = new ModernField("YYYY-MM-DD (e.g., 2027-06-30)", ModernField.IconType.NONE);
    private final ModernCheckBox activeChk = new ModernCheckBox("Active in Storefront Checkout");

    private final ModernField testCodeField = new ModernField("Test code (e.g., LUXE20)", ModernField.IconType.NONE);
    private final ModernField testAmtField = new ModernField("Cart subtotal INR (e.g., 2500)", ModernField.IconType.NONE);
    private final JLabel testResultLbl = new JLabel("Enter a coupon code to simulate customer checkout validation.");

    public AdminCouponsPanel(StatusToastBanner statusBanner) {
        this.statusBanner = statusBanner;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        // Top Demo Checkout Coupon Validation Simulator
        RoundedPanel tester = new RoundedPanel(14, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        tester.setShadowEnabled(false);
        tester.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        tester.add(AdminUiHelpers.fieldLabel("CHECKOUT VALIDATION TEST:"));
        testCodeField.setPreferredSize(new Dimension(180, 34));
        testAmtField.setPreferredSize(new Dimension(150, 34));
        testAmtField.setText("2500");
        SecondaryButton testBtn = new SecondaryButton("Validate Code", ThemePalette.ACCENT_BURGUNDY);
        testBtn.addActionListener(e -> runCouponTest());
        testResultLbl.setFont(ThemePalette.FONT_SMALL);
        testResultLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        tester.add(testCodeField);
        tester.add(testAmtField);
        tester.add(testBtn);
        tester.add(testResultLbl);
        add(tester, BorderLayout.NORTH);

        // Center Split: Coupons Table + Create Coupon Card
        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);

        String[] cols = {"ID", "Coupon Code", "Type", "Discount", "Min Purchase", "Expiry Date", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = AdminUiHelpers.createStyledTable(model);
        table.getColumnModel().getColumn(6).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        split.add(AdminUiHelpers.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel createCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        createCard.setPreferredSize(new Dimension(320, 440));
        createCard.setLayout(new BoxLayout(createCard, BoxLayout.Y_AXIS));
        createCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel cTitle = new JLabel("Create Promotional Coupon");
        cTitle.setFont(ThemePalette.FONT_H2);
        cTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        cTitle.setAlignmentX(0f);
        createCard.add(cTitle);
        createCard.add(Box.createVerticalStrut(12));

        codeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        typeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        valueField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        minField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        expiryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        expiryField.setText("2027-06-30");
        activeChk.setSelected(true);
        activeChk.setAlignmentX(0f);

        addField(createCard, "COUPON CODE", codeField);
        addField(createCard, "DISCOUNT TYPE", typeBox);
        addField(createCard, "DISCOUNT VALUE (% OR INR)", valueField);
        addField(createCard, "MINIMUM PURCHASE (INR)", minField);
        addField(createCard, "EXPIRY DATE (YYYY-MM-DD)", expiryField);
        createCard.add(activeChk);
        createCard.add(Box.createVerticalGlue());

        PrimaryButton createBtn = new PrimaryButton("Create Coupon");
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        createBtn.setAlignmentX(0f);
        createBtn.addActionListener(e -> handleCreateCoupon());
        createCard.add(createBtn);

        split.add(createCard, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        SecondaryButton toggleBtn = new SecondaryButton("Toggle Active/Inactive", ThemePalette.BORDER_BEIGE);
        toggleBtn.addActionListener(e -> {
            CouponRecord c = getSelectedCoupon();
            if (c != null) {
                c.setActive(!c.isActive());
                refreshData();
                statusBanner.showMessage("Coupon " + c.getCode() + " set to " + (c.isActive() ? "ACTIVE" : "INACTIVE") + ".", StatusToastBanner.Type.SUCCESS);
            }
        });
        SecondaryButton delBtn = new SecondaryButton("Delete Coupon", ThemePalette.SEMANTIC_CRIMSON);
        delBtn.setForeground(ThemePalette.SEMANTIC_CRIMSON);
        delBtn.addActionListener(e -> {
            CouponRecord c = getSelectedCoupon();
            if (c != null && JOptionPane.showConfirmDialog(this, "Delete coupon " + c.getCode() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                store.deleteCoupon(c.getId());
                refreshData();
                statusBanner.showMessage("Deleted coupon " + c.getCode() + ".", StatusToastBanner.Type.INFO);
            }
        });
        actions.add(toggleBtn);
        actions.add(delBtn);
        add(actions, BorderLayout.SOUTH);

        refreshData();
    }

    private void addField(JPanel parent, String lbl, java.awt.Component comp) {
        parent.add(AdminUiHelpers.fieldLabel(lbl));
        parent.add(Box.createVerticalStrut(4));
        if (comp instanceof javax.swing.JComponent) ((javax.swing.JComponent) comp).setAlignmentX(0f);
        parent.add(comp);
        parent.add(Box.createVerticalStrut(10));
    }

    private CouponRecord getSelectedCoupon() {
        int r = table.getSelectedRow();
        if (r < 0) {
            statusBanner.showMessage("Select a coupon row first.", StatusToastBanner.Type.INFO);
            return null;
        }
        String id = (String) model.getValueAt(r, 0);
        for (CouponRecord c : store.getCoupons()) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    private void handleCreateCoupon() {
        String code = codeField.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            statusBanner.showMessage("Coupon code is required.", StatusToastBanner.Type.ERROR);
            return;
        }
        int val, min;
        LocalDate exp;
        try {
            val = Integer.parseInt(valueField.getText().trim());
            min = minField.getText().trim().isEmpty() ? 0 : Integer.parseInt(minField.getText().trim());
            exp = LocalDate.parse(expiryField.getText().trim());
            if (val <= 0 || min < 0) throw new IllegalArgumentException();
        } catch (Exception ex) {
            statusBanner.showMessage("Enter valid numeric Discount, Min Purchase, and YYYY-MM-DD Expiry.", StatusToastBanner.Type.ERROR);
            return;
        }
        CouponRecord created = store.createCoupon(code, (String) typeBox.getSelectedItem(), val, min, exp, activeChk.isSelected());
        codeField.setText("");
        valueField.setText("");
        minField.setText("");
        refreshData();
        statusBanner.showMessage("Coupon " + created.getCode() + " is ready for customer checkout.", StatusToastBanner.Type.SUCCESS);
    }

    private void runCouponTest() {
        int sub = 2500;
        try {
            sub = Integer.parseInt(testAmtField.getText().trim());
        } catch (NumberFormatException ignored) {}
        CouponValidationResult res = store.validateCoupon(testCodeField.getText(), sub);
        testResultLbl.setForeground(res.valid ? ThemePalette.SEMANTIC_SAGE : ThemePalette.SEMANTIC_CRIMSON);
        testResultLbl.setText(res.message);
    }

    public void refreshData() {
        model.setRowCount(0);
        for (CouponRecord c : store.getCoupons()) {
            String discTxt = "PERCENT".equalsIgnoreCase(c.getDiscountType())
                ? c.getDiscountValue() + "% OFF"
                : ThemePalette.formatInr(c.getDiscountValue()) + " OFF";
            String statusTxt = !c.isActive() ? "INACTIVE" : (c.isExpired() ? "EXPIRED" : "ACTIVE");
            model.addRow(new Object[]{
                c.getId(), c.getCode(),
                "PERCENT".equalsIgnoreCase(c.getDiscountType()) ? "Percentage" : "Fixed Amount",
                discTxt, ThemePalette.formatInr(c.getMinPurchaseAmount()), c.getExpiryDate().toString(), statusTxt
            });
        }
    }
}
