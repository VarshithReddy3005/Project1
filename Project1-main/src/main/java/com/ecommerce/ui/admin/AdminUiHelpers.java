package com.ecommerce.ui.admin;

import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Shared table, badge, and card styling helpers across the NEXUS LUXE Admin Console.
 */
public final class AdminUiHelpers {

    private AdminUiHelpers() {}

    public static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(ThemePalette.FONT_SMALL);
        table.setRowHeight(38);
        table.setForeground(ThemePalette.TEXT_CHARCOAL);
        table.setBackground(ThemePalette.CARD_WHITE);
        table.setGridColor(ThemePalette.BORDER_BEIGE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(ThemePalette.BG_CREAM);
        table.setSelectionForeground(ThemePalette.ACCENT_BURGUNDY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(ThemePalette.FONT_LABEL);
        table.getTableHeader().setBackground(ThemePalette.BG_CREAM);
        table.getTableHeader().setForeground(ThemePalette.ACCENT_BURGUNDY);
        table.getTableHeader().setPreferredSize(new Dimension(100, 38));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer pad = new DefaultTableCellRenderer();
        pad.setBorder(new EmptyBorder(0, 12, 0, 12));
        table.setDefaultRenderer(Object.class, pad);
        return table;
    }

    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String text = value == null ? "" : value.toString().trim().toUpperCase();
                if (text.contains("OUT") || text.contains("CANCEL") || text.contains("SUSPEND") || text.contains("EXPIRED") || text.equals("INACTIVE") || text.contains("REFUND")) {
                    lbl.setForeground(ThemePalette.SEMANTIC_CRIMSON);
                } else if (text.contains("LOW") || text.contains("PENDING") || text.contains("PROCESS")) {
                    lbl.setForeground(ThemePalette.SEMANTIC_AMBER);
                } else if (text.contains("DELIVER") || text.contains("PAID") || text.contains("IN STOCK") || text.equals("ACTIVE") || text.equals("VIP") || text.contains("CONFIRM")) {
                    lbl.setForeground(ThemePalette.SEMANTIC_SAGE);
                } else if (text.contains("SHIP")) {
                    lbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
                } else {
                    lbl.setForeground(ThemePalette.TEXT_CHARCOAL);
                }
                return lbl;
            }
        };
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(ThemePalette.CARD_WHITE);
        sp.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_BEIGE, 1));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static JScrollPane wrapScrollablePage(JPanel page) {
        JScrollPane sp = new JScrollPane(page);
        sp.setBorder(null);
        sp.getViewport().setBackground(ThemePalette.BG_IVORY);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(ThemePalette.FONT_LABEL);
        l.setForeground(ThemePalette.TEXT_CHARCOAL);
        l.setAlignmentX(0f);
        return l;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(ThemePalette.FONT_SMALL);
        cb.setBackground(ThemePalette.CARD_WHITE);
        cb.setForeground(ThemePalette.TEXT_CHARCOAL);
        cb.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_BEIGE, 1));
        cb.setPreferredSize(new Dimension(150, 36));
        return cb;
    }

    public static RoundedPanel createMetricCard(String eyebrow, JLabel valueLabel, JLabel subLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLeftAccent(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 18, 14, 14));

        JLabel title = new JLabel(eyebrow);
        title.setFont(ThemePalette.FONT_BADGE);
        title.setForeground(ThemePalette.TEXT_MUTED);
        title.setAlignmentX(0f);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        valueLabel.setFont(ThemePalette.safeRupeeFont(Font.BOLD, 21));
        valueLabel.setForeground(ThemePalette.TEXT_CHARCOAL);
        valueLabel.setAlignmentX(0f);
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));

        subLabel.setFont(ThemePalette.FONT_SMALL);
        subLabel.setForeground(accent);
        subLabel.setAlignmentX(0f);
        card.add(subLabel);

        return card;
    }

    public static RoundedPanel wrapChartCard(String title, String subtitle, Component chart) {
        RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLayout(new java.awt.BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel hdr = new JPanel();
        hdr.setOpaque(false);
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(ThemePalette.FONT_CARD_TITLE);
        t.setForeground(ThemePalette.TEXT_CHARCOAL);
        hdr.add(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel s = new JLabel(subtitle);
            s.setFont(ThemePalette.FONT_SMALL);
            s.setForeground(ThemePalette.TEXT_MUTED);
            hdr.add(s);
        }
        card.add(hdr, java.awt.BorderLayout.NORTH);
        card.add(chart, java.awt.BorderLayout.CENTER);
        return card;
    }
}
