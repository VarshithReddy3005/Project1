package com.ecommerce.ui.admin;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CategoryRecord;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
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
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * NEXUS LUXE Admin Product Management Module.
 * Supports full Create, Edit, Delete, View Details, Search, and Multi-Facet Filters synchronized with Demo Storefront.
 */
public class AdminProductsPanel extends JPanel {

    private static final String[] SAMPLE_IMAGES = {
        "/images/women/nxw_101_dress.jpg",
        "/images/women/nxw_102_saree.jpg",
        "/images/women/nxw_103_kurti.jpg",
        "/images/women/nxw_104_coord.jpg",
        "/images/women/nxw_105_skirt.jpg",
        "/images/women/nxw_106_shirt.jpg",
        "/images/women/nxw_107_coat.jpg",
        "/images/women/nxw_108_jeans.jpg",
        "/images/women/nxw_109_jumpsuit.jpg",
        "/images/women/nxw_110_activewear.jpg",
        "/images/men/nxm_201_blazer.jpg",
        "/images/men/nxm_202_suit.jpg",
        "/images/men/nxm_203_formal_shirt.jpg",
        "/images/men/nxm_204_casual_shirt.jpg",
        "/images/men/nxm_205_kurta.jpg",
        "/images/men/nxm_206_hoodie.jpg",
        "/images/men/nxm_207_jacket.jpg",
        "/images/men/nxm_208_chinos.jpg",
        "/images/men/nxm_209_jeans.jpg",
        "/images/men/nxm_210_tshirt.jpg",
        "/images/footwear/nxf_301_heels.jpg",
        "/images/footwear/nxf_302_sneakers.jpg",
        "/images/footwear/nxf_303_formal.jpg",
        "/images/footwear/nxf_304_boots.jpg",
        "/images/footwear/nxf_305_sandals.jpg",
        "/images/footwear/nxf_306_sports.jpg",
        "/images/accessories/nxa_401_handbag.jpg",
        "/images/accessories/nxa_402_watch.jpg",
        "/images/accessories/nxa_403_sunglasses.jpg",
        "/images/accessories/nxa_404_jewelry.jpg",
        "/images/accessories/nxa_405_scarf.jpg",
        "/images/accessories/nxa_406_belt.jpg",
        "/images/accessories/nxa_407_perfume.jpg",
        "/images/women/nxw_112_champagne_dress.jpg",
        "/images/women/nxw_115_cashmere_sweater.jpg",
        "/images/women/nxw_125_cashmere_skirt.jpg",
        "/images/women/nxw_126_bow_blouse.jpg",
        "/images/men/nxm_211_polo_tshirt.jpg",
        "/images/men/nxm_215_leather_jacket.jpg",
        "/images/men/nxm_227_navy_blazer.jpg",
        "/images/accessories/nxa_408_crossbody.jpg",
        "/images/accessories/nxa_409_chronograph.jpg",
        "/images/accessories/nxa_419_noir_oud.jpg"
    };

    private final UiMockStore store = UiMockStore.getInstance();
    private final StatusToastBanner statusBanner;
    private final Runnable onDataChanged;

    private final ModernField searchField = new ModernField("Search product name, SKU, or brand...", ModernField.IconType.SEARCH);
    private final JComboBox<String> genderFilter = AdminUiHelpers.styledCombo(new String[]{"All Genders", "WOMEN", "MEN", "UNISEX"});
    private final JComboBox<String> deptFilter = AdminUiHelpers.styledCombo(new String[]{"All Categories", "WOMEN", "MEN", "FOOTWEAR", "ACCESSORIES"});
    private final JComboBox<String> statusFilter = AdminUiHelpers.styledCombo(new String[]{"All Statuses", "Active", "Inactive"});

    private DefaultTableModel tableModel;
    private JTable productTable;

    public AdminProductsPanel(StatusToastBanner statusBanner, Runnable onDataChanged) {
        this.statusBanner = statusBanner;
        this.onDataChanged = onDataChanged;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomActions(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        bar.setLayout(new BorderLayout(12, 10));
        bar.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        searchField.setPreferredSize(new Dimension(255, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });

        genderFilter.addActionListener(e -> refreshData());
        deptFilter.addActionListener(e -> refreshData());
        statusFilter.addActionListener(e -> refreshData());

        filters.add(searchField);
        filters.add(genderFilter);
        filters.add(deptFilter);
        filters.add(statusFilter);
        bar.add(filters, BorderLayout.CENTER);

        PrimaryButton addBtn = new PrimaryButton("+ Add New Product");
        addBtn.addActionListener(e -> openProductFormDialog(null));
        bar.add(addBtn, BorderLayout.EAST);

        return bar;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        String[] cols = {"SKU", "Product Name", "Brand", "Gender", "Department", "Category", "Price", "Discount", "Stock", "Status", "Highlights"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        productTable = AdminUiHelpers.createStyledTable(tableModel);
        productTable.getColumnModel().getColumn(0).setPreferredWidth(78);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(235);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(115);
        productTable.getColumnModel().getColumn(9).setCellRenderer(AdminUiHelpers.createStatusBadgeRenderer());
        p.add(AdminUiHelpers.wrapTable(productTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBottomActions() {
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);

        JLabel hint = new JLabel("Changes immediately update the live Customer Storefront in Demo Mode.");
        hint.setFont(ThemePalette.FONT_SMALL);
        hint.setForeground(ThemePalette.TEXT_MUTED);
        actions.add(hint, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        SecondaryButton viewBtn = new SecondaryButton("View Product Details", ThemePalette.BORDER_BEIGE);
        viewBtn.addActionListener(e -> {
            ProductItem p = getSelectedProduct();
            if (p != null) openProductDetailsDialog(p);
        });

        SecondaryButton editBtn = new SecondaryButton("Edit Product", ThemePalette.ACCENT_BURGUNDY);
        editBtn.addActionListener(e -> {
            ProductItem p = getSelectedProduct();
            if (p != null) openProductFormDialog(p);
        });

        SecondaryButton toggleBtn = new SecondaryButton("Toggle Active/Inactive", ThemePalette.BORDER_BEIGE);
        toggleBtn.addActionListener(e -> {
            ProductItem p = getSelectedProduct();
            if (p != null) {
                p.setActive(!p.isActive());
                refreshData();
                onDataChanged.run();
                statusBanner.showMessage(p.getName() + " marked " + (p.isActive() ? "ACTIVE" : "INACTIVE") + " in storefront.", StatusToastBanner.Type.SUCCESS);
            }
        });

        SecondaryButton delBtn = new SecondaryButton("Delete Product", ThemePalette.SEMANTIC_CRIMSON);
        delBtn.setForeground(ThemePalette.SEMANTIC_CRIMSON);
        delBtn.addActionListener(e -> {
            ProductItem p = getSelectedProduct();
            if (p != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Remove '" + p.getName() + "' (" + p.getSku() + ") from the Demo catalog?",
                    "Delete Product", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    store.deleteProduct(p.getSku());
                    refreshData();
                    onDataChanged.run();
                    statusBanner.showMessage("Deleted product " + p.getSku() + ".", StatusToastBanner.Type.INFO);
                }
            }
        });

        btns.add(viewBtn);
        btns.add(editBtn);
        btns.add(toggleBtn);
        btns.add(delBtn);
        actions.add(btns, BorderLayout.EAST);
        return actions;
    }

    private ProductItem getSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            statusBanner.showMessage("Please select a product row first.", StatusToastBanner.Type.INFO);
            return null;
        }
        String sku = (String) tableModel.getValueAt(row, 0);
        return store.findBySku(sku);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String g = (String) genderFilter.getSelectedItem();
        String d = (String) deptFilter.getSelectedItem();
        String st = (String) statusFilter.getSelectedItem();

        for (ProductItem p : store.getAllAdminProducts()) {
            if (!q.isEmpty()) {
                boolean match = p.getName().toLowerCase(Locale.ROOT).contains(q)
                    || p.getSku().toLowerCase(Locale.ROOT).contains(q)
                    || p.getBrand().toLowerCase(Locale.ROOT).contains(q)
                    || p.getSubcategory().toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            if (g != null && !"All Genders".equals(g) && !g.equalsIgnoreCase(p.getGender())) continue;
            if (d != null && !"All Categories".equals(d) && !d.equalsIgnoreCase(p.getDepartment())) continue;
            if ("Active".equals(st) && !p.isActive()) continue;
            if ("Inactive".equals(st) && p.isActive()) continue;

            StringBuilder flags = new StringBuilder();
            if (p.isNewArrival()) flags.append("New Arrival");
            if (p.isBestSeller()) {
                if (flags.length() > 0) flags.append(", ");
                flags.append("Best Seller");
            }
            if (flags.length() == 0) flags.append("Standard");

            tableModel.addRow(new Object[]{
                p.getSku(),
                p.getName(),
                p.getBrand(),
                p.getGender(),
                p.getDepartment(),
                p.getSubcategory(),
                ThemePalette.formatInr(p.getPrice()),
                p.getDiscountPercent() > 0 ? p.getDiscountPercent() + "%" : "-",
                p.getStockQty(),
                p.isActive() ? "ACTIVE" : "INACTIVE",
                flags.toString()
            });
        }
    }

    private void openProductFormDialog(ProductItem existing) {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Add New Fashion Product" : "Edit Product • " + existing.getSku(), true);
        dlg.setSize(860, 660);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(16, 14));
        root.setBackground(ThemePalette.BG_IVORY);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        dlg.setContentPane(root);

        JLabel title = new JLabel(existing == null ? "Create Product Listing" : "Update Product (" + existing.getSku() + ")");
        title.setFont(ThemePalette.FONT_H2);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        root.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);

        // Left: Image Preview + Image Selector
        RoundedPanel imgCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        imgCard.setLayout(new BoxLayout(imgCard, BoxLayout.Y_AXIS));
        imgCard.setPreferredSize(new Dimension(250, 440));
        imgCard.setBorder(new EmptyBorder(14, 14, 14, 14));

        final String initialImg = existing != null ? existing.getImagePath() : SAMPLE_IMAGES[0];
        final ProductArtworkPanel preview = new ProductArtworkPanel(initialImg, 12);
        preview.setPreferredSize(new Dimension(220, 260));
        preview.setMaximumSize(new Dimension(220, 260));
        preview.setAlignmentX(0f);
        imgCard.add(preview);
        imgCard.add(Box.createVerticalStrut(10));

        imgCard.add(AdminUiHelpers.fieldLabel("STUDIO CATALOG IMAGE"));
        imgCard.add(Box.createVerticalStrut(4));
        JComboBox<String> imgPresetBox = AdminUiHelpers.styledCombo(SAMPLE_IMAGES);
        imgPresetBox.setMaximumSize(new Dimension(220, 34));
        imgPresetBox.setAlignmentX(0f);
        for (int i = 0; i < SAMPLE_IMAGES.length; i++) {
            if (SAMPLE_IMAGES[i].equals(initialImg)) imgPresetBox.setSelectedIndex(i);
        }
        final String[] chosenImgPath = {initialImg};
        imgPresetBox.addActionListener(e -> {
            String sel = (String) imgPresetBox.getSelectedItem();
            if (sel != null) {
                chosenImgPath[0] = sel;
                preview.setImagePath(sel);
            }
        });
        imgCard.add(imgPresetBox);
        imgCard.add(Box.createVerticalStrut(8));

        SecondaryButton browseBtn = new SecondaryButton("Browse Image File...", ThemePalette.BORDER_BEIGE);
        browseBtn.setAlignmentX(0f);
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG)", "jpg", "jpeg", "png"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                chosenImgPath[0] = f.getAbsolutePath();
                preview.setImagePath(chosenImgPath[0]);
            }
        });
        imgCard.add(browseBtn);
        body.add(imgCard, BorderLayout.WEST);

        // Right: Complete 16-field Form
        RoundedPanel formCard = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        ModernField nameF = new ModernField("Product Name", ModernField.IconType.NONE);
        ModernField skuF = new ModernField("Product ID / SKU (leave blank for auto)", ModernField.IconType.NONE);
        ModernField brandF = new ModernField("Brand Name", ModernField.IconType.NONE);
        JComboBox<String> genderBox = AdminUiHelpers.styledCombo(new String[]{"WOMEN", "MEN", "OTHER"});
        JComboBox<String> subcatBox = AdminUiHelpers.styledCombo(new String[]{"Dresses"});
        ModernField origPriceF = new ModernField("Original Price (INR, < ₹5,000)", ModernField.IconType.NONE);
        ModernField sellPriceF = new ModernField("Selling Price (INR, < ₹5,000)", ModernField.IconType.NONE);
        JLabel discountPreview = new JLabel("Discount: 0%");
        discountPreview.setFont(ThemePalette.FONT_LABEL);
        discountPreview.setForeground(ThemePalette.ACCENT_BURGUNDY);

        ModernField sizesF = new ModernField("Sizes (e.g., S, M, L, XL)", ModernField.IconType.NONE);
        ModernField colorsF = new ModernField("Colors (e.g., Burgundy, Ivory)", ModernField.IconType.NONE);
        ModernField stockF = new ModernField("Stock Quantity", ModernField.IconType.NONE);
        JComboBox<String> statusBox = AdminUiHelpers.styledCombo(new String[]{"Active", "Inactive"});
        ModernCheckBox newArrChk = new ModernCheckBox("Mark as New Arrival");
        ModernCheckBox bestSellerChk = new ModernCheckBox("Mark as Best Seller");

        JTextArea descArea = new JTextArea(3, 30);
        descArea.setFont(ThemePalette.FONT_SMALL);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(javax.swing.BorderFactory.createLineBorder(ThemePalette.BORDER_BEIGE, 1));

        Runnable populateSubcats = () -> {
            String selGender = (String) genderBox.getSelectedItem();
            Set<String> opts = new LinkedHashSet<>();
            if ("WOMEN".equals(selGender)) {
                opts.addAll(Arrays.asList("Dresses", "Tops", "Jeans", "Kurtis", "Sarees", "Ethnic Wear", "Party Wear", "Skirts", "Co-ord Sets", "Winter Wear", "Activewear", "Jumpsuits"));
            } else if ("MEN".equals(selGender)) {
                opts.addAll(Arrays.asList("T-Shirts", "Shirts", "Jeans", "Trousers", "Jackets", "Hoodies", "Blazers", "Ethnic Wear", "Kurta Sets", "Suits", "Chinos"));
            } else {
                opts.addAll(Arrays.asList("Footwear", "Accessories", "Bags", "Watches", "Sneakers", "Heels", "Formal Shoes", "Boots", "Sunglasses", "Fine Jewelry", "Fragrance"));
            }
            for (CategoryRecord c : store.getCategories()) {
                if (c.isActive() && c.getGender().equalsIgnoreCase(selGender)) opts.add(c.getName());
            }
            subcatBox.removeAllItems();
            for (String s : opts) subcatBox.addItem(s);
        };

        genderBox.addActionListener(e -> populateSubcats.run());

        Runnable updateDiscountBadge = () -> {
            try {
                int op = origPriceF.getText().trim().isEmpty() ? 0 : Integer.parseInt(origPriceF.getText().trim());
                int sp = Integer.parseInt(sellPriceF.getText().trim());
                if (op > sp && sp > 0) {
                    int pct = (int) Math.round(((op - sp) * 100.0) / op);
                    discountPreview.setText("Discount: " + pct + "% OFF");
                } else {
                    discountPreview.setText("Discount: None");
                }
            } catch (NumberFormatException ignored) {
                discountPreview.setText("Discount: -");
            }
        };
        DocumentListener priceDoc = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateDiscountBadge.run(); }
            @Override public void removeUpdate(DocumentEvent e) { updateDiscountBadge.run(); }
            @Override public void changedUpdate(DocumentEvent e) { updateDiscountBadge.run(); }
        };
        origPriceF.getDocument().addDocumentListener(priceDoc);
        sellPriceF.getDocument().addDocumentListener(priceDoc);

        if (existing != null) {
            nameF.setText(existing.getName());
            skuF.setText(existing.getSku());
            skuF.setEditable(false);
            brandF.setText(existing.getBrand());
            String mappedG = ("FOOTWEAR".equalsIgnoreCase(existing.getDepartment()) || "ACCESSORIES".equalsIgnoreCase(existing.getDepartment()))
                ? "OTHER" : existing.getGender();
            if (!"WOMEN".equals(mappedG) && !"MEN".equals(mappedG)) mappedG = "OTHER";
            genderBox.setSelectedItem(mappedG);
            populateSubcats.run();
            subcatBox.setSelectedItem(existing.getSubcategory());
            origPriceF.setText(String.valueOf(existing.getOriginalPrice()));
            sellPriceF.setText(String.valueOf(existing.getPrice()));
            sizesF.setText(String.join(", ", existing.getSizes()));
            colorsF.setText(String.join(", ", existing.getColors()));
            stockF.setText(String.valueOf(existing.getStockQty()));
            statusBox.setSelectedItem(existing.isActive() ? "Active" : "Inactive");
            newArrChk.setSelected(existing.isNewArrival());
            bestSellerChk.setSelected(existing.isBestSeller());
            descArea.setText(existing.getDescription());
            updateDiscountBadge.run();
        } else {
            brandF.setText("NEXUS LUXE");
            sizesF.setText("S, M, L, XL");
            colorsF.setText("Burgundy, Dusty Rose, Ivory");
            stockF.setText("15");
            newArrChk.setSelected(true);
            populateSubcats.run();
        }

        formCard.add(pairRow("PRODUCT NAME", nameF, "PRODUCT ID / SKU", skuF));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(pairRow("BRAND", brandF, "GENDER / SECTION", genderBox));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(pairRow("CATEGORY / SUBCATEGORY", subcatBox, "PRODUCT STATUS", statusBox));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(pairRow("ORIGINAL PRICE (INR, < ₹5,000)", origPriceF, "SELLING PRICE (INR, < ₹5,000)", sellPriceF));
        formCard.add(Box.createVerticalStrut(4));
        discountPreview.setAlignmentX(0f);
        formCard.add(discountPreview);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(pairRow("AVAILABLE SIZES", sizesF, "AVAILABLE COLORS", colorsF));
        formCard.add(Box.createVerticalStrut(8));

        JPanel stockFlags = new JPanel(new GridLayout(1, 2, 12, 0));
        stockFlags.setOpaque(false);
        stockFlags.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        stockFlags.setAlignmentX(0f);
        stockFlags.add(labeledBox("STOCK QUANTITY", stockF));
        JPanel chkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        chkPanel.setOpaque(false);
        chkPanel.add(newArrChk);
        chkPanel.add(bestSellerChk);
        stockFlags.add(chkPanel);
        formCard.add(stockFlags);
        formCard.add(Box.createVerticalStrut(8));

        formCard.add(AdminUiHelpers.fieldLabel("DESCRIPTION"));
        formCard.add(Box.createVerticalStrut(4));
        JScrollPane descSp = new JScrollPane(descArea);
        descSp.setPreferredSize(new Dimension(500, 68));
        descSp.setAlignmentX(0f);
        formCard.add(descSp);

        body.add(formCard, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        SecondaryButton cancelBtn = new SecondaryButton("Cancel", ThemePalette.BORDER_BEIGE);
        cancelBtn.addActionListener(e -> dlg.dispose());

        PrimaryButton saveBtn = new PrimaryButton(existing == null ? "Publish Product" : "Save Changes");
        saveBtn.addActionListener(e -> {
            String nm = nameF.getText().trim();
            if (nm.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Product Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int origP, sellP, stock;
            try {
                origP = origPriceF.getText().trim().isEmpty() ? 0 : Integer.parseInt(origPriceF.getText().trim());
                sellP = Integer.parseInt(sellPriceF.getText().trim());
                stock = Integer.parseInt(stockF.getText().trim());
                if (sellP <= 0 || origP < 0 || stock < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Enter valid numeric Selling Price (>0), Original Price, and Stock (>=0).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (sellP >= 5000) {
                JOptionPane.showMessageDialog(dlg, "Product price must be below ₹5,000 (maximum allowed is ₹4,999).", "Price Limit Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (origP >= 5000) {
                JOptionPane.showMessageDialog(dlg, "Original price must be below ₹5,000 (maximum allowed is ₹4,999).", "Price Limit Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (origP > 0 && origP <= sellP) {
                JOptionPane.showMessageDialog(dlg, "Original price must be greater than Selling Price (or leave blank for no discount).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String gSel = (String) genderBox.getSelectedItem();
            String subSel = (String) subcatBox.getSelectedItem();
            String deptResolved = gSel;
            if ("OTHER".equals(gSel)) {
                deptResolved = ("Bags".equalsIgnoreCase(subSel) || "Watches".equalsIgnoreCase(subSel)
                    || "Accessories".equalsIgnoreCase(subSel) || "Sunglasses".equalsIgnoreCase(subSel)
                    || "Fine Jewelry".equalsIgnoreCase(subSel) || "Fragrance".equalsIgnoreCase(subSel))
                    ? "ACCESSORIES" : "FOOTWEAR";
            }
            List<String> sizeList = splitCsv(sizesF.getText());
            List<String> colorList = splitCsv(colorsF.getText());
            boolean isActive = "Active".equals(statusBox.getSelectedItem());

            if (existing == null) {
                ProductItem created = store.createAdminProduct(
                    skuF.getText().trim(), nm, brandF.getText().trim(), gSel, deptResolved,
                    subSel, origP, sellP, sizeList, colorList, stock,
                    chosenImgPath[0], isActive, newArrChk.isSelected(), bestSellerChk.isSelected(),
                    descArea.getText().trim()
                );
                statusBanner.showMessage("Created product " + created.getSku() + " — now live on Demo Storefront.", StatusToastBanner.Type.SUCCESS);
            } else {
                existing.setName(nm);
                existing.setBrand(brandF.getText().trim());
                existing.setGender(gSel);
                existing.setDepartment(deptResolved);
                existing.setSubcategory(subSel);
                existing.setOriginalPrice(origP);
                existing.setPrice(sellP);
                existing.setSizes(sizeList);
                existing.setColors(colorList);
                existing.setStockQty(stock);
                existing.setCustomImagePath(chosenImgPath[0]);
                existing.setActive(isActive);
                existing.setNewArrival(newArrChk.isSelected());
                existing.setBestSeller(bestSellerChk.isSelected());
                existing.setTrending(bestSellerChk.isSelected());
                existing.setBadge(bestSellerChk.isSelected() ? "BESTSELLER" : (newArrChk.isSelected() ? "NEW ARRIVAL" : "ATELIER"));
                existing.setDescription(descArea.getText().trim());
                store.updateAdminProduct(existing);
                statusBanner.showMessage("Updated product " + existing.getSku() + " cleanly.", StatusToastBanner.Type.SUCCESS);
            }
            refreshData();
            onDataChanged.run();
            dlg.dispose();
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);
        root.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void openProductDetailsDialog(ProductItem p) {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Product Specifications • " + p.getSku(), true);
        dlg.setSize(680, 460);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(18, 0));
        root.setBackground(ThemePalette.CARD_WHITE);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        ProductArtworkPanel art = new ProductArtworkPanel(p, 14);
        art.setPreferredSize(new Dimension(240, 320));
        root.add(art, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(p.getName());
        name.setFont(ThemePalette.FONT_H2);
        name.setForeground(ThemePalette.TEXT_CHARCOAL);
        info.add(name);
        info.add(Box.createVerticalStrut(6));
        info.add(detailLine("SKU & Brand:", p.getSku() + " • " + p.getBrand()));
        info.add(detailLine("Department / Category:", p.getDepartment() + " / " + p.getSubcategory() + " (" + p.getGender() + ")"));
        info.add(detailLine("Selling / Original:", ThemePalette.formatInr(p.getPrice()) + " / " + (p.hasDiscount() ? ThemePalette.formatInr(p.getOriginalPrice()) + " (" + p.getDiscountPercent() + "% off)" : "N/A")));
        info.add(detailLine("Colors:", String.join(", ", p.getColors())));
        info.add(detailLine("Status & Flags:", (p.isActive() ? "Active" : "Inactive") + (p.isNewArrival() ? " • New Arrival" : "") + (p.isBestSeller() ? " • Best Seller" : "")));
        info.add(Box.createVerticalStrut(8));
        info.add(AdminUiHelpers.fieldLabel("SIZE-WISE INVENTORY (" + p.getStockQty() + " TOTAL)"));
        StringBuilder szTxt = new StringBuilder();
        p.getSizeStock().forEach((k, v) -> szTxt.append(k).append(": ").append(v).append("   "));
        JLabel szLbl = new JLabel(szTxt.toString());
        szLbl.setFont(ThemePalette.FONT_BODY_BOLD);
        szLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        info.add(szLbl);
        info.add(Box.createVerticalStrut(10));
        JLabel desc = new JLabel("<html><body style='width:360px;'>" + p.getDescription() + "</body></html>");
        desc.setFont(ThemePalette.FONT_SMALL);
        desc.setForeground(ThemePalette.TEXT_MUTED);
        info.add(desc);

        root.add(info, BorderLayout.CENTER);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private JLabel detailLine(String k, String v) {
        JLabel l = new JLabel("<html><b>" + k + "</b> " + v + "</html>");
        l.setFont(ThemePalette.FONT_SMALL);
        l.setForeground(ThemePalette.TEXT_CHARCOAL);
        l.setAlignmentX(0f);
        return l;
    }

    private JPanel pairRow(String l1, java.awt.Component c1, String l2, java.awt.Component c2) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.setAlignmentX(0f);
        p.add(labeledBox(l1, c1));
        p.add(labeledBox(l2, c2));
        return p;
    }

    private JPanel labeledBox(String label, java.awt.Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(AdminUiHelpers.fieldLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private List<String> splitCsv(String txt) {
        List<String> list = new ArrayList<>();
        for (String part : txt.split(",")) {
            if (!part.trim().isEmpty()) list.add(part.trim());
        }
        return list;
    }
}
