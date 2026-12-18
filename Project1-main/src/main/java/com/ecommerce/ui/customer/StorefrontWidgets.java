package com.ecommerce.ui.customer;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ProductArtworkPanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;

/**
 * Shared Warm Ivory & Deep Burgundy UI widgets for NEXUS LUXE Fashion Storefront.
 */
public final class StorefrontWidgets {

    private StorefrontWidgets() {}

    public interface ProductCardListener {
        void onViewDetails(ProductItem product);
        void onAddToCart(ProductItem product);
        void onToggleWishlist(ProductItem product);
    }

    public static RoundedPanel createProductCard(ProductItem product, boolean wishlisted, ProductCardListener listener) {
        RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.enableHoverBorder(ThemePalette.ACCENT_ROSE);
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(280, 445));
        card.setBorder(new EmptyBorder(12, 12, 14, 12));

        // Top Fashion Studio Photograph + Badges
        JPanel artWrap = new JPanel(new BorderLayout());
        artWrap.setOpaque(false);
        artWrap.setPreferredSize(new Dimension(256, 215));
        artWrap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ProductArtworkPanel artwork = new ProductArtworkPanel(product, 12);
        artwork.setLayout(new BorderLayout());
        artwork.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel badgeRow = new JPanel(new BorderLayout());
        badgeRow.setOpaque(false);
        boolean showDisc = UiMockStore.getInstance().getStoreSettings().isShowDiscountBadges();
        if (showDisc && product.hasDiscount()) {
            badgeRow.add(createTagLabel("-" + product.getDiscountPercent() + "% OFF", ThemePalette.ACCENT_BURGUNDY, Color.WHITE), BorderLayout.WEST);
        } else if (product.getBadge() != null && !product.getBadge().isEmpty()) {
            badgeRow.add(createTagLabel(product.getBadge(), ThemePalette.ACCENT_ROSE, ThemePalette.TEXT_CHARCOAL), BorderLayout.WEST);
        }

        SecondaryButton wishBtn = new SecondaryButton(wishlisted ? "♥" : "♡",
            wishlisted ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.BORDER_BEIGE);
        wishBtn.setForeground(wishlisted ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.TEXT_CHARCOAL);
        wishBtn.setPreferredSize(new Dimension(34, 30));
        wishBtn.setBorder(new EmptyBorder(2, 6, 2, 6));
        wishBtn.addActionListener(e -> listener.onToggleWishlist(product));
        badgeRow.add(wishBtn, BorderLayout.EAST);

        artwork.add(badgeRow, BorderLayout.NORTH);
        artWrap.add(artwork, BorderLayout.CENTER);
        artWrap.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { listener.onViewDetails(product); }
        });
        card.add(artWrap, BorderLayout.NORTH);

        // Middle Product Metadata
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel metaRow = new JPanel(new BorderLayout());
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(0f);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        String dept = product.getDepartment() != null && !product.getDepartment().isBlank()
            ? product.getDepartment() : "NEXUS";
        String subcat = product.getSubcategory() != null && !product.getSubcategory().isBlank()
            ? product.getSubcategory()
            : (product.getCategory() != null && !product.getCategory().isBlank() ? product.getCategory() : "Collection");
        JLabel catLbl = new JLabel(dept + " • " + subcat.toUpperCase());
        catLbl.setFont(ThemePalette.FONT_BADGE);
        catLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        metaRow.add(catLbl, BorderLayout.WEST);

        JLabel ratingLbl = new JLabel(String.format("%.1f / 5 (%d)", product.getRating(), product.getReviewCount()));
        ratingLbl.setFont(ThemePalette.FONT_BADGE);
        ratingLbl.setForeground(ThemePalette.SEMANTIC_AMBER);
        metaRow.add(ratingLbl, BorderLayout.EAST);
        info.add(metaRow);
        info.add(Box.createVerticalStrut(5));

        JLabel titleLbl = new JLabel("<html><body style='width:215px;'>" + product.getName() + "</body></html>");
        titleLbl.setFont(ThemePalette.FONT_CARD_TITLE);
        titleLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        titleLbl.setAlignmentX(0f);
        titleLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        titleLbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { listener.onViewDetails(product); }
        });
        info.add(titleLbl);
        info.add(Box.createVerticalStrut(4));

        // Color Swatch Dots + Sizes Preview
        JPanel swatchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        swatchRow.setOpaque(false);
        swatchRow.setAlignmentX(0f);
        swatchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        for (String colName : product.getColors()) {
            swatchRow.add(createColorDot(ThemePalette.colorForName(colName), 12));
        }
        String sizeSummary = product.getSizes().size() > 1
            ? product.getSizes().get(0) + "–" + product.getSizes().get(product.getSizes().size() - 1)
            : product.getSizes().get(0);
        JLabel szLbl = new JLabel("  Sizes: " + sizeSummary);
        szLbl.setFont(ThemePalette.FONT_BADGE);
        szLbl.setForeground(ThemePalette.TEXT_MUTED);
        swatchRow.add(szLbl);
        info.add(swatchRow);

        info.add(Box.createVerticalGlue());

        // Price Row
        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(0f);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel priceLbl = new JLabel(ThemePalette.formatInr(product.getPrice()));
        priceLbl.setFont(ThemePalette.FONT_PRICE);
        priceLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        priceLbl.setBorder(new EmptyBorder(0, 0, 0, 4));
        priceRow.add(priceLbl);

        if (product.hasDiscount()) {
            JLabel origLbl = new JLabel("<html><strike>" + ThemePalette.formatInr(product.getOriginalPrice()) + "</strike></html>");
            origLbl.setFont(ThemePalette.FONT_SMALL);
            origLbl.setForeground(ThemePalette.TEXT_MUTED);
            priceRow.add(origLbl);
        }
        info.add(priceRow);

        card.add(info, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);

        SecondaryButton detailsBtn = new SecondaryButton("View Details", ThemePalette.BORDER_BEIGE);
        detailsBtn.addActionListener(e -> listener.onViewDetails(product));
        btnRow.add(detailsBtn);

        boolean outOfStock = product.getStockQty() <= 0;
        PrimaryButton addBtn = new PrimaryButton(outOfStock ? "Sold Out" : "Add to Cart");
        addBtn.setFont(ThemePalette.FONT_SMALL);
        addBtn.setEnabled(!outOfStock);
        addBtn.addActionListener(e -> listener.onAddToCart(product));
        btnRow.add(addBtn);

        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    public static JPanel createColorDot(Color c, int size) {
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillOval(1, 1, size - 2, size - 2);
                g2.setColor(ThemePalette.BORDER_BEIGE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawOval(1, 1, size - 2, size - 2);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(size, size));
        return dot;
    }

    public static JLabel createTagLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(" " + text + " ");
        lbl.setFont(ThemePalette.FONT_BADGE);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setBorder(new EmptyBorder(3, 6, 3, 6));
        return lbl;
    }

    public static JPanel createSectionHeading(String eyebrow, String title, String actionLabel, Runnable onAction) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(0f);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setAlignmentX(0f);

        JLabel eye = new JLabel(eyebrow.toUpperCase());
        eye.setFont(ThemePalette.FONT_BADGE);
        eye.setForeground(ThemePalette.ACCENT_BURGUNDY);
        eye.setAlignmentX(0f);
        left.add(eye);

        JLabel h2 = new JLabel(title);
        h2.setFont(ThemePalette.FONT_H1);
        h2.setForeground(ThemePalette.TEXT_CHARCOAL);
        h2.setBorder(new EmptyBorder(0, 0, 0, 12));
        h2.setAlignmentX(0f);
        left.add(h2);
        header.add(left, BorderLayout.WEST);

        if (actionLabel != null && onAction != null) {
            SecondaryButton btn = new SecondaryButton(actionLabel + " →", ThemePalette.BORDER_BEIGE);
            btn.addActionListener(e -> onAction.run());
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
            right.setOpaque(false);
            right.add(btn);
            header.add(right, BorderLayout.EAST);
        }
        return header;
    }

    public static JPanel createFooter(Consumer<String> navigator) {
        RoundedPanel footer = new RoundedPanel(18, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        footer.setLayout(new BorderLayout(0, 18));
        footer.setAlignmentX(0f);
        footer.setBorder(new EmptyBorder(26, 28, 20, 28));

        JPanel cols = new JPanel(new GridLayout(1, 4, 22, 16));
        cols.setOpaque(false);

        JPanel col1 = new JPanel();
        col1.setOpaque(false);
        col1.setLayout(new BoxLayout(col1, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel(UiMockStore.getInstance().getStoreSettings().getStoreName());
        brand.setFont(ThemePalette.FONT_BRAND);
        brand.setForeground(ThemePalette.ACCENT_BURGUNDY);
        col1.add(brand);
        col1.add(Box.createVerticalStrut(4));
        JLabel tag = new JLabel("<html><body style='width:205px;'>Discover Your Style. Define Your Identity.</body></html>");
        tag.setFont(ThemePalette.FONT_TAGLINE);
        tag.setForeground(ThemePalette.TEXT_CHARCOAL);
        col1.add(tag);
        col1.add(Box.createVerticalStrut(8));
        JLabel about = new JLabel("<html><body style='width:205px;'>Contemporary women's &amp; men's couture, artisanal footwear, and luxury fashion accessories.</body></html>");
        about.setFont(ThemePalette.FONT_SMALL);
        about.setForeground(ThemePalette.TEXT_MUTED);
        col1.add(about);
        cols.add(col1);

        cols.add(createFooterLinksColumn("COLLECTIONS", new String[][]{
            {"Women's Fashion", "WOMEN"},
            {"Men's Fashion", "MEN"},
            {"Footwear", "FOOTWEAR"},
            {"Accessories", "ACCESSORIES"}
        }, navigator));

        cols.add(createFooterLinksColumn("CURATED EDITS", new String[][]{
            {"New Arrivals", "NEW_ARRIVALS"},
            {"Trending Now", "TRENDING"},
            {"My Wishlist", "WISHLIST"},
            {"Order History", "ORDERS"}
        }, navigator));

        JPanel col4 = new JPanel();
        col4.setOpaque(false);
        col4.setLayout(new BoxLayout(col4, BoxLayout.Y_AXIS));
        JLabel cTitle = new JLabel("FASHION CONCIERGE");
        cTitle.setFont(ThemePalette.FONT_LABEL);
        cTitle.setForeground(ThemePalette.ACCENT_BURGUNDY);
        col4.add(cTitle);
        col4.add(Box.createVerticalStrut(10));
        UiMockStore.StoreSettings cfg = UiMockStore.getInstance().getStoreSettings();
        for (String line : new String[]{
            cfg.getContactEmail(),
            cfg.getContactPhone(),
            cfg.getStoreAddress(),
            "Instagram  •  Pinterest  •  X"
        }) {
            JLabel l = new JLabel(line);
            l.setFont(ThemePalette.FONT_SMALL);
            l.setForeground(ThemePalette.TEXT_MUTED);
            col4.add(l);
            col4.add(Box.createVerticalStrut(5));
        }
        cols.add(col4);

        footer.add(cols, BorderLayout.CENTER);

        JLabel copy = new JLabel("© 2026 NEXUS LUXE Fashion House. All rights reserved.", SwingConstants.CENTER);
        copy.setFont(ThemePalette.FONT_SMALL);
        copy.setForeground(ThemePalette.TEXT_MUTED);
        copy.setBorder(new EmptyBorder(10, 0, 0, 0));
        footer.add(copy, BorderLayout.SOUTH);
        return footer;
    }

    private static JPanel createFooterLinksColumn(String heading, String[][] links, Consumer<String> navigator) {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(heading);
        title.setFont(ThemePalette.FONT_LABEL);
        title.setForeground(ThemePalette.ACCENT_BURGUNDY);
        col.add(title);
        col.add(Box.createVerticalStrut(10));

        for (String[] pair : links) {
            JLabel link = new JLabel(pair[0]);
            link.setFont(ThemePalette.FONT_SMALL);
            link.setForeground(ThemePalette.TEXT_CHARCOAL);
            link.setCursor(new Cursor(Cursor.HAND_CURSOR));
            link.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { link.setForeground(ThemePalette.ACCENT_BURGUNDY); }
                @Override public void mouseExited(MouseEvent e) { link.setForeground(ThemePalette.TEXT_CHARCOAL); }
                @Override public void mouseClicked(MouseEvent e) { navigator.accept(pair[1]); }
            });
            col.add(link);
            col.add(Box.createVerticalStrut(6));
        }
        return col;
    }
}
