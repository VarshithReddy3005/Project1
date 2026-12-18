package com.ecommerce.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Editorial Fashion Brand Showcase Panel for Login and Register screens.
 */
public class AuthShowcasePanel extends JPanel {

    public AuthShowcasePanel(String pillText, String headline, String subcopy) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(34, 34, 32, 34));
        setPreferredSize(new Dimension(380, 530));

        JLabel badge = new JLabel("  " + pillText + "  ");
        badge.setFont(ThemePalette.FONT_BADGE);
        badge.setForeground(ThemePalette.TEXT_CHARCOAL);
        badge.setOpaque(true);
        badge.setBackground(ThemePalette.ACCENT_ROSE);
        badge.setBorder(new EmptyBorder(5, 10, 5, 10));
        badge.setAlignmentX(LEFT_ALIGNMENT);
        add(badge);

        add(Box.createVerticalStrut(18));

        JLabel brand = new JLabel("NEXUS LUXE");
        brand.setFont(ThemePalette.FONT_BRAND);
        brand.setForeground(ThemePalette.ACCENT_BURGUNDY);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        add(brand);

        JLabel tagline = new JLabel("<html><body style='width:280px;'>Discover Your Style. Define Your Identity.</body></html>");
        tagline.setFont(ThemePalette.FONT_TAGLINE);
        tagline.setForeground(ThemePalette.TEXT_MUTED);
        tagline.setMaximumSize(new Dimension(310, 24));
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        add(tagline);

        add(Box.createVerticalStrut(18));

        JLabel heroTitle = new JLabel("<html><body style='width:255px;'>" + headline + "</body></html>");
        heroTitle.setFont(ThemePalette.FONT_H2);
        heroTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        heroTitle.setAlignmentX(LEFT_ALIGNMENT);
        add(heroTitle);

        add(Box.createVerticalStrut(8));

        JLabel heroSub = new JLabel("<html><body style='width:255px;'>" + subcopy + "</body></html>");
        heroSub.setFont(ThemePalette.FONT_SMALL);
        heroSub.setForeground(ThemePalette.TEXT_MUTED);
        heroSub.setAlignmentX(LEFT_ALIGNMENT);
        add(heroSub);

        add(Box.createVerticalGlue());

        // Minimalist Fashion Tote & Gown Emblem
        JPanel emblemStage = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2 + 4;

                g2.setColor(new Color(0xD9, 0xA5, 0xA5, 70));
                g2.fillOval(cx - 56, cy - 52, 112, 112);

                // Fashion shopping tote in Deep Burgundy
                g2.setColor(ThemePalette.TEXT_CHARCOAL);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(cx - 16, cy - 42, 32, 40, 0, 180);

                Path2D bag = new Path2D.Double();
                bag.moveTo(cx - 34, cy - 20);
                bag.lineTo(cx + 34, cy - 20);
                bag.lineTo(cx + 40, cy + 38);
                bag.lineTo(cx - 40, cy + 38);
                bag.closePath();
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.fill(bag);

                g2.setColor(ThemePalette.ACCENT_ROSE);
                g2.fill(new RoundRectangle2D.Float(cx - 14, cy + 2, 28, 16, 4, 4));
                g2.setColor(ThemePalette.TEXT_CHARCOAL);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(bag);
                g2.dispose();
            }
        };
        emblemStage.setOpaque(false);
        emblemStage.setPreferredSize(new Dimension(280, 125));
        emblemStage.setMaximumSize(new Dimension(300, 125));
        emblemStage.setAlignmentX(LEFT_ALIGNMENT);
        add(emblemStage);

        add(Box.createVerticalGlue());

        String[] perks = {
            "•  Women's & Men's Couture Collections",
            "•  Curated Footwear & Signature Accessories",
            "•  Complimentary Insured Atelier Delivery"
        };
        for (String perk : perks) {
            JLabel p = new JLabel(perk);
            p.setFont(ThemePalette.FONT_SMALL);
            p.setForeground(ThemePalette.TEXT_CHARCOAL);
            p.setMaximumSize(new Dimension(310, 20));
            p.setAlignmentX(LEFT_ALIGNMENT);
            add(p);
            add(Box.createVerticalStrut(4));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ThemePalette.BG_CREAM);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 24, 24));
        g2.setColor(ThemePalette.BORDER_BEIGE);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(w - 1, 20, w - 1, h - 20);
        g2.dispose();
        super.paintComponent(g);
    }
}
