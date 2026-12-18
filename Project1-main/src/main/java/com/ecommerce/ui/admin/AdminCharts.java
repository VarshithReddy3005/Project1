package com.ecommerce.ui.admin;

import com.ecommerce.ui.theme.ThemePalette;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Custom Java2D chart components styled for the NEXUS LUXE Fashion Admin Console.
 */
public final class AdminCharts {

    private AdminCharts() {}

    public static final Color[] FASHION_SERIES_COLORS = {
        ThemePalette.ACCENT_BURGUNDY,
        ThemePalette.ACCENT_ROSE,
        ThemePalette.SEMANTIC_SAGE,
        ThemePalette.SEMANTIC_AMBER,
        new Color(0x52, 0x62, 0x7A),
        ThemePalette.TEXT_CHARCOAL
    };

    /**
     * Vertical or Horizontal rounded Bar Chart with grid lines and hover tooltips.
     */
    public static class BarChartPanel extends JPanel {
        private final Map<String, Integer> data = new LinkedHashMap<>();
        private final boolean horizontal;
        private final boolean currencyValues;
        private int hoveredIdx = -1;

        public BarChartPanel(boolean horizontal, boolean currencyValues) {
            this.horizontal = horizontal;
            this.currencyValues = currencyValues;
            setOpaque(false);
            setPreferredSize(new Dimension(360, 215));
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int next = hitTest(e.getX(), e.getY());
                    if (next != hoveredIdx) {
                        hoveredIdx = next;
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredIdx = -1;
                    repaint();
                }
            });
        }

        public void setData(Map<String, Integer> series) {
            data.clear();
            if (series != null) {
                data.putAll(series);
            }
            repaint();
        }

        private int hitTest(int mx, int my) {
            int n = data.size();
            if (n == 0) return -1;
            int w = getWidth();
            int h = getHeight();
            if (horizontal) {
                int topPad = 8;
                int rowH = Math.max(18, (h - topPad * 2) / n);
                for (int i = 0; i < n; i++) {
                    int y = topPad + i * rowH;
                    if (my >= y && my <= y + rowH) return i;
                }
            } else {
                int padL = 46;
                int padR = 14;
                int colW = Math.max(10, (w - padL - padR) / n);
                for (int i = 0; i < n; i++) {
                    int x = padL + i * colW;
                    if (mx >= x && mx <= x + colW) return i;
                }
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (data.isEmpty()) {
                g2.setFont(ThemePalette.FONT_SMALL);
                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.drawString("No chart data available", 20, h / 2);
                g2.dispose();
                return;
            }

            int maxVal = 1;
            for (int v : data.values()) {
                if (v > maxVal) maxVal = v;
            }

            List<Map.Entry<String, Integer>> entries = new ArrayList<>(data.entrySet());
            Font smallFont = new Font("Segoe UI", Font.PLAIN, 11);
            Font boldFont = new Font("Segoe UI", Font.BOLD, 11);

            if (horizontal) {
                int labelW = 148;
                int rightPad = 56;
                int topPad = 6;
                int barAreaW = Math.max(40, w - labelW - rightPad);
                int rowH = Math.max(24, (h - topPad * 2) / entries.size());
                int barH = Math.min(18, Math.max(10, rowH - 10));

                for (int i = 0; i < entries.size(); i++) {
                    Map.Entry<String, Integer> entry = entries.get(i);
                    int cy = topPad + i * rowH + (rowH - barH) / 2;
                    String key = entry.getKey();
                    if (key.length() > 21) key = key.substring(0, 20) + "...";

                    g2.setFont(i == hoveredIdx ? boldFont : smallFont);
                    g2.setColor(ThemePalette.TEXT_CHARCOAL);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(key, 4, cy + barH / 2 + fm.getAscent() / 2 - 2);

                    g2.setColor(ThemePalette.BG_IVORY);
                    g2.fill(new RoundRectangle2D.Double(labelW, cy, barAreaW, barH, 8, 8));

                    double ratio = Math.max(0.05, (double) entry.getValue() / maxVal);
                    int bw = (int) Math.round(barAreaW * ratio);
                    Color baseCol = FASHION_SERIES_COLORS[i % FASHION_SERIES_COLORS.length];
                    g2.setColor(i == hoveredIdx ? ThemePalette.ACCENT_BURGUNDY_PRESSED : baseCol);
                    g2.fill(new RoundRectangle2D.Double(labelW, cy, bw, barH, 8, 8));

                    g2.setFont(boldFont);
                    g2.setColor(ThemePalette.TEXT_CHARCOAL);
                    g2.drawString(fmt(entry.getValue()), labelW + barAreaW + 8, cy + barH / 2 + fm.getAscent() / 2 - 2);
                }
            } else {
                int padL = 50;
                int padR = 14;
                int padT = 18;
                int padB = 28;
                int chartW = Math.max(40, w - padL - padR);
                int chartH = Math.max(40, h - padT - padB);

                // Horizontal gridlines
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                for (int step = 0; step <= 3; step++) {
                    int gy = padT + chartH - (int) ((chartH * step) / 3.0);
                    g2.setColor(new Color(0xE5, 0xD8, 0xCF, 180));
                    g2.drawLine(padL, gy, w - padR, gy);
                    int tickVal = (int) Math.round((maxVal * step) / 3.0);
                    g2.setColor(ThemePalette.TEXT_MUTED);
                    String lbl = fmtCompact(tickVal);
                    g2.drawString(lbl, 4, gy + 4);
                }

                int n = entries.size();
                int slotW = chartW / n;
                int barW = Math.min(38, Math.max(14, slotW - 16));

                for (int i = 0; i < n; i++) {
                    Map.Entry<String, Integer> entry = entries.get(i);
                    int bx = padL + i * slotW + (slotW - barW) / 2;
                    int bh = (int) Math.round(((double) entry.getValue() / maxVal) * chartH);
                    bh = Math.max(4, bh);
                    int by = padT + chartH - bh;

                    Color fill = (i == n - 1 || i == hoveredIdx)
                        ? ThemePalette.ACCENT_BURGUNDY
                        : ThemePalette.ACCENT_ROSE;
                    g2.setColor(fill);
                    g2.fill(new RoundRectangle2D.Double(bx, by, barW, bh, 8, 8));

                    g2.setFont(i == hoveredIdx ? boldFont : smallFont);
                    g2.setColor(ThemePalette.TEXT_CHARCOAL);
                    FontMetrics fm = g2.getFontMetrics();
                    String k = entry.getKey();
                    g2.drawString(k, bx + (barW - fm.stringWidth(k)) / 2, padT + chartH + 16);

                    if (i == hoveredIdx || n <= 7) {
                        String valTxt = fmtCompact(entry.getValue());
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                        FontMetrics fm2 = g2.getFontMetrics();
                        g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                        g2.drawString(valTxt, bx + (barW - fm2.stringWidth(valTxt)) / 2, Math.max(11, by - 4));
                    }
                }
            }
            g2.dispose();
        }

        private String fmt(int v) {
            if (!currencyValues) return String.valueOf(v);
            return ThemePalette.formatInr(v);
        }

        private String fmtCompact(int v) {
            if (!currencyValues) return String.valueOf(v);
            return ThemePalette.formatInrCompact(v);
        }
    }

    /**
     * Smooth Sales Overview Line + Gradient Area Chart.
     */
    public static class AreaLineChartPanel extends JPanel {
        private final Map<String, Integer> data = new LinkedHashMap<>();

        public AreaLineChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 215));
        }

        public void setData(Map<String, Integer> series) {
            data.clear();
            if (series != null) data.putAll(series);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (data.size() < 2) {
                g2.dispose();
                return;
            }

            int padL = 52;
            int padR = 18;
            int padT = 18;
            int padB = 28;
            int cw = Math.max(40, w - padL - padR);
            int ch = Math.max(40, h - padT - padB);

            int maxVal = 1;
            for (int v : data.values()) {
                if (v > maxVal) maxVal = v;
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            for (int step = 0; step <= 3; step++) {
                int gy = padT + ch - (int) ((ch * step) / 3.0);
                g2.setColor(new Color(0xE5, 0xD8, 0xCF, 180));
                g2.drawLine(padL, gy, w - padR, gy);
                int tv = (int) Math.round((maxVal * step) / 3.0);
                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.drawString(ThemePalette.formatInrCompact(tv), 4, gy + 4);
            }

            List<Map.Entry<String, Integer>> entries = new ArrayList<>(data.entrySet());
            int n = entries.size();
            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = padL + (int) Math.round(((double) i / (n - 1)) * cw);
                ys[i] = padT + ch - (int) Math.round(((double) entries.get(i).getValue() / maxVal) * ch);
            }

            Path2D.Double area = new Path2D.Double();
            area.moveTo(xs[0], padT + ch);
            for (int i = 0; i < n; i++) area.lineTo(xs[i], ys[i]);
            area.lineTo(xs[n - 1], padT + ch);
            area.closePath();

            g2.setPaint(new GradientPaint(0, padT, new Color(0xD9, 0xA5, 0xA5, 130), 0, padT + ch, new Color(0xF8, 0xF3, 0xED, 20)));
            g2.fill(area);

            Path2D.Double line = new Path2D.Double();
            line.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) line.lineTo(xs[i], ys[i]);
            g2.setColor(ThemePalette.ACCENT_BURGUNDY);
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);

            Font lblFont = new Font("Segoe UI", Font.PLAIN, 11);
            for (int i = 0; i < n; i++) {
                g2.setColor(ThemePalette.CARD_WHITE);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.drawOval(xs[i] - 5, ys[i] - 5, 10, 10);

                g2.setFont(lblFont);
                g2.setColor(ThemePalette.TEXT_CHARCOAL);
                FontMetrics fm = g2.getFontMetrics();
                String lbl = entries.get(i).getKey();
                g2.drawString(lbl, xs[i] - fm.stringWidth(lbl) / 2, padT + ch + 16);
            }
            g2.dispose();
        }
    }

    /**
     * Donut Ring Chart for Order Status distribution and Category breakdown.
     */
    public static class DonutChartPanel extends JPanel {
        private final Map<String, Integer> data = new LinkedHashMap<>();
        private String centerCaption = "TOTAL";

        public DonutChartPanel(String centerCaption) {
            this.centerCaption = centerCaption;
            setOpaque(false);
            setPreferredSize(new Dimension(360, 215));
        }

        public void setData(Map<String, Integer> series) {
            data.clear();
            if (series != null) data.putAll(series);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int h = getHeight();
            int size = Math.min(166, Math.max(96, h - 24));
            int dx = 16;
            int dy = (h - size) / 2;

            int total = 0;
            for (int v : data.values()) total += Math.max(0, v);

            if (total <= 0) {
                g2.setColor(ThemePalette.BG_CREAM);
                g2.fillOval(dx, dy, size, size);
                g2.dispose();
                return;
            }

            List<Map.Entry<String, Integer>> entries = new ArrayList<>(data.entrySet());
            double start = 90.0;
            for (int i = 0; i < entries.size(); i++) {
                int v = Math.max(0, entries.get(i).getValue());
                if (v == 0) continue;
                double extent = -(360.0 * v) / total;
                g2.setColor(FASHION_SERIES_COLORS[i % FASHION_SERIES_COLORS.length]);
                g2.fill(new Arc2D.Double(dx, dy, size, size, start, extent, Arc2D.PIE));
                start += extent;
            }

            int inner = (int) Math.round(size * 0.56);
            int ix = dx + (size - inner) / 2;
            int iy = dy + (size - inner) / 2;
            g2.setColor(ThemePalette.CARD_WHITE);
            g2.fillOval(ix, iy, inner, inner);

            g2.setFont(new Font("Georgia", Font.BOLD, 18));
            g2.setColor(ThemePalette.TEXT_CHARCOAL);
            String totStr = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(totStr, ix + (inner - fm.stringWidth(totStr)) / 2, iy + inner / 2 + 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2.setColor(ThemePalette.TEXT_MUTED);
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(centerCaption, ix + (inner - fm2.stringWidth(centerCaption)) / 2, iy + inner / 2 + 16);

            // Right Legend
            int lx = dx + size + 24;
            int ly = Math.max(18, (h - entries.size() * 24) / 2 + 12);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            for (int i = 0; i < entries.size(); i++) {
                Map.Entry<String, Integer> e = entries.get(i);
                Color c = FASHION_SERIES_COLORS[i % FASHION_SERIES_COLORS.length];
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Double(lx, ly - 10, 11, 11, 4, 4));
                g2.setColor(ThemePalette.TEXT_CHARCOAL);
                int pct = (int) Math.round((e.getValue() * 100.0) / total);
                g2.drawString(e.getKey() + " (" + e.getValue() + " • " + pct + "%)", lx + 18, ly);
                ly += 24;
            }
            g2.dispose();
        }
    }
}
