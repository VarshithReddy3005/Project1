package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.StoreSettings;
import com.ecommerce.ui.theme.ProductArtworkPanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernCheckBox;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * NEXUS LUXE Admin Settings Module.
 * Configures Store branding, contact details, theme presentation & display options in Demo Mode.
 */
public class AdminSettingsPanel extends JPanel {

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;
    private final Runnable onSettingsSaved;

    private final ModernField storeNameField = new ModernField("Store Name", ModernField.IconType.NONE);
    private final ModernField taglineField = new ModernField("Brand Tagline", ModernField.IconType.NONE);
    private final ModernField phoneField = new ModernField("Store Contact Number", ModernField.IconType.PHONE);
    private final ModernField emailField = new ModernField("Concierge Email", ModernField.IconType.MAIL);
    private final ModernField addressField = new ModernField("Flagship Store Address", ModernField.IconType.LOCATION);
    private final ModernField infoField = new ModernField("Storefront Footer Description", ModernField.IconType.NONE);
    private final JComboBox<String> logoBox = AdminUiHelpers.styledCombo(new String[]{
        "/images/banners/hero_seasonal.jpg",
        "/images/banners/banner_women.jpg",
        "/images/banners/banner_men.jpg",
        "/images/banners/banner_trending.jpg"
    });
    private final JComboBox<String> themePresetBox = AdminUiHelpers.styledCombo(new String[]{
        "Warm Ivory & Deep Burgundy (Default)",
        "Editorial Cream & Rose Atelier",
        "Classic Flagship Minimalist"
    });
    private final JComboBox<String> gridColsBox = AdminUiHelpers.styledCombo(new String[]{"4 Cards per Row (Desktop)", "3 Cards per Row (Editorial)"});
    private final ModernCheckBox discountBadgeChk = new ModernCheckBox("Display Discount Percentage Badges on Product Cards");
    private final ModernCheckBox lowStockTagChk = new ModernCheckBox("Display Low Stock Alerts on Product Detail Pages");
    private final ProductArtworkPanel logoPreview = ProductArtworkPanel.forBanner("/images/banners/hero_seasonal.jpg", 12, false);

    public AdminSettingsPanel(StatusToastBanner statusBanner, Runnable onSettingsSaved) {
        this.statusBanner = statusBanner;
        this.onSettingsSaved = onSettingsSaved;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(4, 4, 24, 8));

        RoundedPanel notice = new RoundedPanel(14, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        notice.setShadowEnabled(false);
        notice.setLayout(new BorderLayout());
        notice.setBorder(new EmptyBorder(10, 16, 10, 16));
        notice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        notice.setAlignmentX(0f);
        JLabel nLbl = new JLabel("DEMO CONFIGURATION  •  Settings apply cleanly to the active session UI without modifying backend or server files.");
        nLbl.setFont(ThemePalette.FONT_SMALL);
        nLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        notice.add(nLbl, BorderLayout.CENTER);
        add(notice);
        add(Box.createVerticalStrut(14));

        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1020, 500));
        grid.setPreferredSize(new Dimension(960, 500));
        grid.setAlignmentX(0f);

        // Left Card: Store Identity & Contact
        RoundedPanel brandCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        brandCard.setLayout(new BoxLayout(brandCard, BoxLayout.Y_AXIS));
        brandCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel bTitle = new JLabel("Store Identity & Contact Details");
        bTitle.setFont(ThemePalette.FONT_H2);
        bTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        bTitle.setAlignmentX(0f);
        brandCard.add(bTitle);
        brandCard.add(Box.createVerticalStrut(12));

        addPair(brandCard, "STORE NAME", storeNameField);
        addPair(brandCard, "BRAND TAGLINE", taglineField);
        addPair(brandCard, "CONTACT EMAIL", emailField);
        addPair(brandCard, "CONTACT PHONE", phoneField);
        addPair(brandCard, "STORE ADDRESS", addressField);
        addPair(brandCard, "STORE INFORMATION", infoField);
        grid.add(brandCard);

        // Right Card: Store Logo, Theme & Product Display Settings
        RoundedPanel prefCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        prefCard.setLayout(new BoxLayout(prefCard, BoxLayout.Y_AXIS));
        prefCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel pTitle = new JLabel("Store Logo, Theme & Display Preferences");
        pTitle.setFont(ThemePalette.FONT_H2);
        pTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        pTitle.setAlignmentX(0f);
        prefCard.add(pTitle);
        prefCard.add(Box.createVerticalStrut(12));

        logoPreview.setPreferredSize(new Dimension(260, 115));
        logoPreview.setMaximumSize(new Dimension(420, 115));
        logoPreview.setAlignmentX(0f);
        prefCard.add(logoPreview);
        prefCard.add(Box.createVerticalStrut(10));

        logoBox.addActionListener(e -> logoPreview.setImagePath((String) logoBox.getSelectedItem()));
        addPair(prefCard, "STORE LOGO / HERO VISUAL", logoBox);
        addPair(prefCard, "STORE THEME PRESET", themePresetBox);
        addPair(prefCard, "PRODUCT DISPLAY GRID", gridColsBox);

        discountBadgeChk.setAlignmentX(0f);
        lowStockTagChk.setAlignmentX(0f);
        prefCard.add(discountBadgeChk);
        prefCard.add(Box.createVerticalStrut(6));
        prefCard.add(lowStockTagChk);
        prefCard.add(Box.createVerticalGlue());

        PrimaryButton saveBtn = new PrimaryButton("Save Demo Store Settings");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        saveBtn.setAlignmentX(0f);
        saveBtn.addActionListener(e -> saveSettings());
        prefCard.add(saveBtn);

        grid.add(prefCard);
        add(grid);

        loadFromStore();
    }

    private void addPair(JPanel parent, String lbl, java.awt.Component comp) {
        parent.add(AdminUiHelpers.fieldLabel(lbl));
        parent.add(Box.createVerticalStrut(4));
        if (comp instanceof javax.swing.JComponent) {
            javax.swing.JComponent jc = (javax.swing.JComponent) comp;
            jc.setPreferredSize(new Dimension(220, 38));
            jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            jc.setAlignmentX(0f);
        }
        parent.add(comp);
        parent.add(Box.createVerticalStrut(10));
    }

    public void loadFromStore() {
        StoreSettings s = store.getStoreSettings();
        storeNameField.setText(s.getStoreName());
        taglineField.setText(s.getTagline());
        emailField.setText(s.getContactEmail());
        phoneField.setText(s.getContactPhone());
        addressField.setText(s.getStoreAddress());
        infoField.setText(s.getStoreInfo());
        logoBox.setSelectedItem(s.getLogoImagePath());
        logoPreview.setImagePath(s.getLogoImagePath());
        themePresetBox.setSelectedItem(s.getThemePreset());
        gridColsBox.setSelectedIndex(s.getProductsPerRow() == 3 ? 1 : 0);
        discountBadgeChk.setSelected(s.isShowDiscountBadges());
        lowStockTagChk.setSelected(s.isShowLowStockTags());
    }

    private void saveSettings() {
        String name = storeNameField.getText().trim();
        String em = emailField.getText().trim();
        if (name.isEmpty() || em.isEmpty()) {
            statusBanner.showMessage("Store Name and Contact Email cannot be blank.", StatusToastBanner.Type.ERROR);
            return;
        }
        StoreSettings s = store.getStoreSettings();
        s.setStoreName(name);
        s.setTagline(taglineField.getText().trim());
        s.setContactEmail(em);
        s.setContactPhone(phoneField.getText().trim());
        s.setStoreAddress(addressField.getText().trim());
        s.setStoreInfo(infoField.getText().trim());
        s.setLogoImagePath((String) logoBox.getSelectedItem());
        s.setThemePreset((String) themePresetBox.getSelectedItem());
        s.setProductsPerRow(gridColsBox.getSelectedIndex() == 1 ? 3 : 4);
        s.setShowDiscountBadges(discountBadgeChk.isSelected());
        s.setShowLowStockTags(lowStockTagChk.isSelected());

        onSettingsSaved.run();
        statusBanner.showMessage("Store settings updated cleanly for Demo Mode.", StatusToastBanner.Type.SUCCESS);
    }
}
