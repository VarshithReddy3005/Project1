package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CategoryRecord;
import com.ecommerce.ui.theme.ProductArtworkPanel;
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
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * NEXUS LUXE Admin Category Management Module.
 * Supports Add, Edit, Delete, Image Selection, Gender Mapping, and Active/Inactive Storefront Sync.
 */
public class AdminCategoriesPanel extends JPanel {

    private static final String[] BANNER_CHOICES = {
        "/images/banners/banner_women.jpg",
        "/images/banners/banner_men.jpg",
        "/images/banners/banner_footwear.jpg",
        "/images/banners/banner_trending.jpg",
        "/images/banners/hero_seasonal.jpg",
        "/images/accessories/nxa_401_handbag.jpg",
        "/images/accessories/nxa_402_watch.jpg"
    };

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;
    private final Runnable onDataChanged;

    private final JComboBox<String> genderFilter = AdminUiHelpers.styledCombo(new String[]{"All Sections", "WOMEN", "MEN", "OTHER"});
    private DefaultTableModel model;
    private JTable table;
    private ProductArtworkPanel previewImg;
    private JLabel previewTitle = new JLabel("Select a category");
    private JLabel previewDesc = new JLabel();

    public AdminCategoriesPanel(StatusToastBanner statusBanner, Runnable onDataChanged) {
        this.statusBanner = statusBanner;
        this.onDataChanged = onDataChanged;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        // Top Filter & Add Bar
        RoundedPanel top = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        top.setLayout(new BorderLayout(12, 0));
        top.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(AdminUiHelpers.fieldLabel("SECTION FILTER:"));
        genderFilter.addActionListener(e -> refreshData());
        left.add(genderFilter);
        top.add(left, BorderLayout.WEST);

        PrimaryButton addBtn = new PrimaryButton("+ Add Category");
        addBtn.addActionListener(e -> openCategoryDialog(null));
        top.add(addBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Split Center: Table + Visual Preview Card
        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);

        String[] cols = {"ID", "Category Name", "Gender / Section", "Description", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = AdminUiHelpers.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(72);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setPreferredWidth(320);
        table.getColumnModel().getColumn(4).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> updateSelectionPreview());
        split.add(AdminUiHelpers.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel previewCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        previewCard.setPreferredSize(new Dimension(280, 400));
        previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));
        previewCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        previewImg = ProductArtworkPanel.forBanner(BANNER_CHOICES[0], 12, false);
        previewImg.setPreferredSize(new Dimension(246, 175));
        previewImg.setMaximumSize(new Dimension(246, 175));
        previewImg.setAlignmentX(0f);
        previewCard.add(previewImg);
        previewCard.add(Box.createVerticalStrut(12));

        previewTitle.setFont(ThemePalette.FONT_H2);
        previewTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        previewTitle.setAlignmentX(0f);
        previewCard.add(previewTitle);
        previewCard.add(Box.createVerticalStrut(6));

        previewDesc.setFont(ThemePalette.FONT_SMALL);
        previewDesc.setForeground(ThemePalette.TEXT_MUTED);
        previewDesc.setAlignmentX(0f);
        previewCard.add(previewDesc);
        split.add(previewCard, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        SecondaryButton editBtn = new SecondaryButton("Edit Category", ThemePalette.ACCENT_BURGUNDY);
        editBtn.addActionListener(e -> {
            CategoryRecord sel = getSelectedCategory();
            if (sel != null) openCategoryDialog(sel);
        });
        SecondaryButton toggleBtn = new SecondaryButton("Toggle Active/Inactive", ThemePalette.BORDER_BEIGE);
        toggleBtn.addActionListener(e -> {
            CategoryRecord sel = getSelectedCategory();
            if (sel != null) {
                sel.setActive(!sel.isActive());
                refreshData();
                onDataChanged.run();
                statusBanner.showMessage("Category '" + sel.getName() + "' set to " + (sel.isActive() ? "ACTIVE" : "INACTIVE"), StatusToastBanner.Type.SUCCESS);
            }
        });
        SecondaryButton delBtn = new SecondaryButton("Delete Category", ThemePalette.SEMANTIC_CRIMSON);
        delBtn.setForeground(ThemePalette.SEMANTIC_CRIMSON);
        delBtn.addActionListener(e -> {
            CategoryRecord sel = getSelectedCategory();
            if (sel != null && JOptionPane.showConfirmDialog(this, "Delete category '" + sel.getName() + "'?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                store.deleteCategory(sel.getId());
                refreshData();
                onDataChanged.run();
                statusBanner.showMessage("Removed category '" + sel.getName() + "'.", StatusToastBanner.Type.INFO);
            }
        });
        actions.add(editBtn);
        actions.add(toggleBtn);
        actions.add(delBtn);
        add(actions, BorderLayout.SOUTH);

        refreshData();
    }

    private void updateSelectionPreview() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        String id = (String) model.getValueAt(r, 0);
        for (CategoryRecord c : store.getCategories()) {
            if (c.getId().equals(id)) {
                previewImg.setImagePath(c.getImagePath());
                previewTitle.setText(c.getName());
                previewDesc.setText("<html><body style='width:230px;'><b>" + c.getGender() + "</b> • "
                    + (c.isActive() ? "Active on Storefront" : "Inactive") + "<br/><br/>" + c.getDescription() + "</body></html>");
                break;
            }
        }
    }

    private CategoryRecord getSelectedCategory() {
        int r = table.getSelectedRow();
        if (r < 0) {
            statusBanner.showMessage("Select a category row first.", StatusToastBanner.Type.INFO);
            return null;
        }
        String id = (String) model.getValueAt(r, 0);
        for (CategoryRecord c : store.getCategories()) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public void refreshData() {
        model.setRowCount(0);
        String g = (String) genderFilter.getSelectedItem();
        for (CategoryRecord c : store.getCategories()) {
            if (g != null && !"All Sections".equals(g) && !g.equalsIgnoreCase(c.getGender())) continue;
            model.addRow(new Object[]{
                c.getId(), c.getName(), c.getGender(), c.getDescription(), c.isActive() ? "ACTIVE" : "INACTIVE"
            });
        }
        if (model.getRowCount() > 0 && table.getSelectedRow() < 0) {
            table.setRowSelectionInterval(0, 0);
            updateSelectionPreview();
        }
    }

    private void openCategoryDialog(CategoryRecord existing) {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Add Category" : "Edit Category", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel();
        root.setBackground(ThemePalette.BG_IVORY);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        ModernField nameF = new ModernField("Category Name (e.g., Silk Evening Wear)", ModernField.IconType.NONE);
        nameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        ModernField descF = new ModernField("Category Description", ModernField.IconType.NONE);
        descF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JComboBox<String> gBox = AdminUiHelpers.styledCombo(new String[]{"WOMEN", "MEN", "OTHER"});
        gBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JComboBox<String> imgBox = AdminUiHelpers.styledCombo(BANNER_CHOICES);
        imgBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ModernCheckBox actChk = new ModernCheckBox("Active on Customer Storefront");
        actChk.setSelected(true);

        if (existing != null) {
            nameF.setText(existing.getName());
            descF.setText(existing.getDescription());
            gBox.setSelectedItem(existing.getGender());
            imgBox.setSelectedItem(existing.getImagePath());
            actChk.setSelected(existing.isActive());
        }

        root.add(AdminUiHelpers.fieldLabel("CATEGORY NAME"));
        root.add(Box.createVerticalStrut(4));
        root.add(nameF);
        root.add(Box.createVerticalStrut(10));
        root.add(AdminUiHelpers.fieldLabel("DESCRIPTION"));
        root.add(Box.createVerticalStrut(4));
        root.add(descF);
        root.add(Box.createVerticalStrut(10));

        JPanel two = new JPanel(new GridLayout(1, 2, 10, 0));
        two.setOpaque(false);
        two.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JPanel gp = new JPanel(new BorderLayout(0, 4)); gp.setOpaque(false);
        gp.add(AdminUiHelpers.fieldLabel("GENDER"), BorderLayout.NORTH); gp.add(gBox, BorderLayout.CENTER);
        JPanel ip = new JPanel(new BorderLayout(0, 4)); ip.setOpaque(false);
        ip.add(AdminUiHelpers.fieldLabel("CATEGORY IMAGE"), BorderLayout.NORTH); ip.add(imgBox, BorderLayout.CENTER);
        two.add(gp); two.add(ip);
        two.setAlignmentX(0f);
        root.add(two);
        root.add(Box.createVerticalStrut(12));
        actChk.setAlignmentX(0f);
        root.add(actChk);
        root.add(Box.createVerticalGlue());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(0f);
        SecondaryButton cancel = new SecondaryButton("Cancel", ThemePalette.BORDER_BEIGE);
        cancel.addActionListener(e -> dlg.dispose());
        PrimaryButton save = new PrimaryButton(existing == null ? "Create Category" : "Save Category");
        save.addActionListener(e -> {
            String nm = nameF.getText().trim();
            if (nm.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Category name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (existing == null) {
                store.createCategory(nm, descF.getText().trim(), (String) gBox.getSelectedItem(), (String) imgBox.getSelectedItem(), actChk.isSelected());
                statusBanner.showMessage("Added category '" + nm + "' to Demo Storefront.", StatusToastBanner.Type.SUCCESS);
            } else {
                existing.setName(nm);
                existing.setDescription(descF.getText().trim());
                existing.setGender((String) gBox.getSelectedItem());
                existing.setImagePath((String) imgBox.getSelectedItem());
                existing.setActive(actChk.isSelected());
                statusBanner.showMessage("Updated category '" + nm + "'.", StatusToastBanner.Type.SUCCESS);
            }
            refreshData();
            onDataChanged.run();
            dlg.dispose();
        });
        btns.add(cancel);
        btns.add(save);
        root.add(btns);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }
}
