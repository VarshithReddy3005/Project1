package com.ecommerce.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Reusable Warm Ivory & Deep Burgundy Fashion UI Components for NEXUS LUXE.
 */
public final class UiComponents {

    private UiComponents() {}

    /**
     * Rounded card/surface with subtle shadow, warm beige border, and smooth hover state.
     */
    public static class RoundedPanel extends JPanel {
        private int radius = 16;
        private Color fillColor = ThemePalette.CARD_WHITE;
        private Color borderColor = ThemePalette.BORDER_BEIGE;
        private Color hoverBorderColor = null;
        private Color leftAccent = null;
        private boolean shadowEnabled = true;
        private boolean hovered = false;

        public RoundedPanel() {
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setRadius(int radius) { this.radius = radius; repaint(); }
        public void setFillColor(Color c) { this.fillColor = c; repaint(); }
        public void setBorderColor(Color c) { this.borderColor = c; repaint(); }
        public void setLeftAccent(Color c) { this.leftAccent = c; repaint(); }
        public void setShadowEnabled(boolean shadow) { this.shadowEnabled = shadow; repaint(); }

        public void enableHoverBorder(Color hoverColor) {
            this.hoverBorderColor = hoverColor;
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (shadowEnabled) {
                g2.setColor(ThemePalette.SHADOW_WARM);
                g2.fill(new RoundRectangle2D.Float(1.5f, 3f, w - 3f, h - 3f, radius, radius));
            }

            RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 2f, h - 3f, radius, radius);
            g2.setColor(fillColor);
            g2.fill(shape);

            if (leftAccent != null) {
                g2.setColor(leftAccent);
                g2.fill(new RoundRectangle2D.Float(2f, 12f, 4f, Math.max(8, h - 26), 4, 4));
            }

            Color activeBorder = (hovered && hoverBorderColor != null) ? hoverBorderColor : borderColor;
            if (activeBorder != null) {
                g2.setColor(activeBorder);
                g2.setStroke(new BasicStroke(hovered && hoverBorderColor != null ? 1.5f : 1.0f));
                g2.draw(shape);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Primary CTA button: Deep Burgundy (#702D42) fill with Dusty Rose (#D9A5A5) hover & accessible text contrast.
     */
    public static class PrimaryButton extends JButton {
        private Color baseColor = ThemePalette.ACCENT_BURGUNDY;
        private Color hoverColor = ThemePalette.ACCENT_ROSE;
        private boolean hovered = false;
        private boolean pressed = false;
        private boolean loading = false;
        private int radius = 10;
        private Timer spinnerTimer;

        public PrimaryButton(String text) {
            super(text);
            init();
        }

        public PrimaryButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            init();
        }

        private void init() {
            setFont(ThemePalette.FONT_BODY_BOLD);
            setForeground(Color.WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        public void setLoading(boolean loading) {
            this.loading = loading;
            setEnabled(!loading);
            if (loading) {
                if (spinnerTimer == null) {
                    spinnerTimer = new Timer(30, e -> repaint());
                }
                spinnerTimer.start();
            } else if (spinnerTimer != null) {
                spinnerTimer.stop();
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int yOff = pressed ? 1 : 0;
            Color bg;
            Color fg;
            if (!isEnabled() && !loading) {
                bg = ThemePalette.BORDER_BEIGE;
                fg = ThemePalette.TEXT_MUTED;
            } else if (pressed) {
                bg = ThemePalette.ACCENT_BURGUNDY_PRESSED;
                fg = Color.WHITE;
            } else if (hovered) {
                bg = hoverColor;
                fg = ThemePalette.TEXT_CHARCOAL; // High contrast on Dusty Rose
            } else {
                bg = baseColor;
                fg = Color.WHITE;
            }

            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(1, 1 + yOff, w - 2, h - 2, radius, radius));

            if (loading) {
                g2.setColor(fg);
                g2.setStroke(new BasicStroke(2.2f));
                int angle = (int) ((System.currentTimeMillis() / 3) % 360);
                g2.drawArc(w / 2 - 9, h / 2 - 9 + yOff, 18, 18, angle, 270);
            } else {
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                int tx = (w - fm.stringWidth(txt)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + yOff;
                g2.setColor(fg);
                g2.drawString(txt, tx, ty);
            }
            g2.dispose();
        }
    }

    /**
     * Secondary outlined/pill button in Pure White / Soft Cream with Dusty Rose active highlights.
     */
    public static class SecondaryButton extends JButton {
        private Color accentColor = ThemePalette.BORDER_BEIGE;
        private Color activeFill = ThemePalette.ACCENT_ROSE;
        private boolean active = false;
        private boolean hovered = false;
        private int radius = 10;

        public SecondaryButton(String text) {
            super(text);
            init();
        }

        public SecondaryButton(String text, Color accentColor) {
            super(text);
            this.accentColor = accentColor;
            init();
        }

        private void init() {
            setFont(ThemePalette.FONT_SMALL);
            setForeground(ThemePalette.TEXT_CHARCOAL);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active, Color activeFill) {
            this.active = active;
            this.activeFill = activeFill;
            repaint();
        }

        public void setAccentColor(Color accent) {
            this.accentColor = accent;
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);
            if (active) {
                g2.setColor(activeFill != null ? activeFill : ThemePalette.ACCENT_ROSE);
            } else if (hovered) {
                g2.setColor(ThemePalette.BG_CREAM);
            } else {
                g2.setColor(ThemePalette.CARD_WHITE);
            }
            g2.fill(shape);

            Color border = active ? ThemePalette.ACCENT_BURGUNDY : (hovered ? ThemePalette.ACCENT_ROSE : accentColor);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(active ? 1.4f : 1.0f));
            g2.draw(shape);

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String txt = getText();
            int tx = (w - fm.stringWidth(txt)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(active && ThemePalette.ACCENT_BURGUNDY.equals(activeFill) ? Color.WHITE : getForeground());
            g2.drawString(txt, tx, ty);
            g2.dispose();
        }
    }

    /**
     * Clean rounded input field on Pure White with Light Beige border and Deep Burgundy focus ring.
     */
    public static class ModernField extends JTextField {
        public enum IconType { NONE, USER, SEARCH, MAIL, PHONE, LOCATION }
        private final String placeholder;
        private final IconType iconType;
        private boolean focused = false;
        private boolean errorState = false;

        public ModernField(String placeholder, IconType iconType) {
            this.placeholder = placeholder;
            this.iconType = iconType;
            setFont(ThemePalette.FONT_BODY);
            setForeground(ThemePalette.TEXT_CHARCOAL);
            setCaretColor(ThemePalette.ACCENT_BURGUNDY);
            setOpaque(false);
            int leftPad = iconType == IconType.NONE ? 14 : 38;
            setBorder(new EmptyBorder(10, leftPad, 10, 14));

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; errorState = false; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        public void setErrorState(boolean err) {
            this.errorState = err;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ThemePalette.CARD_WHITE);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));

            Color border = errorState
                ? ThemePalette.SEMANTIC_CRIMSON
                : (focused ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.BORDER_BEIGE);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(focused || errorState ? 1.5f : 1.0f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));

            if (iconType != IconType.NONE) {
                drawFieldIcon(g2, 18, h / 2);
            }
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(getFont());
                gp.setColor(ThemePalette.TEXT_MUTED);
                Insets in = getInsets();
                FontMetrics fm = gp.getFontMetrics();
                gp.drawString(placeholder, in.left, (h - fm.getHeight()) / 2 + fm.getAscent());
                gp.dispose();
            }
        }

        private void drawFieldIcon(Graphics2D g2, int ix, int iy) {
            g2.setColor(focused ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (iconType) {
                case USER:
                    g2.drawOval(ix - 4, iy - 8, 8, 8);
                    g2.drawArc(ix - 7, iy + 1, 14, 10, 0, 180);
                    break;
                case SEARCH:
                    g2.drawOval(ix - 6, iy - 6, 10, 10);
                    g2.drawLine(ix + 2, iy + 2, ix + 6, iy + 6);
                    break;
                case MAIL:
                    g2.drawRoundRect(ix - 7, iy - 5, 14, 10, 2, 2);
                    g2.drawLine(ix - 7, iy - 4, ix, iy + 1);
                    g2.drawLine(ix + 7, iy - 4, ix, iy + 1);
                    break;
                case PHONE:
                    g2.drawRoundRect(ix - 4, iy - 7, 8, 14, 3, 3);
                    g2.drawLine(ix - 1, iy + 4, ix + 1, iy + 4);
                    break;
                case LOCATION:
                    g2.drawOval(ix - 4, iy - 6, 8, 8);
                    g2.drawLine(ix, iy + 2, ix, iy + 7);
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Password field with lock icon, Deep Burgundy focus highlight, and show/hide eye toggle.
     */
    public static class ModernPasswordField extends JPasswordField {
        private final String placeholder;
        private boolean focused = false;
        private boolean passwordVisible = false;
        private final int eyeZoneWidth = 36;

        public ModernPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setFont(ThemePalette.FONT_BODY);
            setForeground(ThemePalette.TEXT_CHARCOAL);
            setCaretColor(ThemePalette.ACCENT_BURGUNDY);
            setEchoChar('•');
            setOpaque(false);
            setBorder(new EmptyBorder(10, 38, 10, 42));

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getX() >= getWidth() - eyeZoneWidth - 6) {
                        passwordVisible = !passwordVisible;
                        setEchoChar(passwordVisible ? (char) 0 : '•');
                        repaint();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    setCursor(new Cursor(e.getX() >= getWidth() - eyeZoneWidth - 6
                        ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ThemePalette.CARD_WHITE);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));

            g2.setColor(focused ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.BORDER_BEIGE);
            g2.setStroke(new BasicStroke(focused ? 1.5f : 1.0f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));

            int ix = 18;
            int iy = h / 2;
            g2.setColor(focused ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(ix - 5, iy - 1, 10, 8, 2, 2);
            g2.drawArc(ix - 3, iy - 6, 6, 7, 0, 180);

            int ex = w - 22;
            g2.setColor(passwordVisible ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.TEXT_MUTED);
            Path2D eye = new Path2D.Double();
            eye.moveTo(ex - 7, iy);
            eye.quadTo(ex, iy - 5, ex + 7, iy);
            eye.quadTo(ex, iy + 5, ex - 7, iy);
            g2.draw(eye);
            g2.fillOval(ex - 2, iy - 2, 4, 4);
            if (!passwordVisible) {
                g2.drawLine(ex - 7, iy - 6, ex + 7, iy + 6);
            }

            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0 && !isFocusOwner() && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(getFont());
                gp.setColor(ThemePalette.TEXT_MUTED);
                Insets in = getInsets();
                FontMetrics fm = gp.getFontMetrics();
                gp.drawString(placeholder, in.left, (h - fm.getHeight()) / 2 + fm.getAscent());
                gp.dispose();
            }
        }
    }

    /**
     * Clean editorial checkbox in Deep Burgundy & Light Beige.
     */
    public static class ModernCheckBox extends JCheckBox {
        public ModernCheckBox(String text) {
            super(text);
            setFont(ThemePalette.FONT_SMALL);
            setForeground(ThemePalette.TEXT_CHARCOAL);
            setOpaque(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            int size = 16;
            int y = (h - size) / 2;

            if (isSelected()) {
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.fill(new RoundRectangle2D.Float(1, y, size, size, 4, 4));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(4, y + 8, 7, y + 11);
                g2.drawLine(7, y + 11, 13, y + 5);
            } else {
                g2.setColor(ThemePalette.CARD_WHITE);
                g2.fill(new RoundRectangle2D.Float(1, y, size, size, 4, 4));
                g2.setColor(ThemePalette.BORDER_BEIGE);
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(new RoundRectangle2D.Float(1, y, size, size, 4, 4));
            }

            g2.setFont(getFont());
            g2.setColor(ThemePalette.TEXT_CHARCOAL);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), size + 10, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /**
     * High-contrast inline notification banner on Warm Ivory / Soft Cream.
     */
    public static class StatusToastBanner extends JPanel {
        public enum Type { SUCCESS, ERROR, INFO }
        private String message = "";
        private Type type = Type.INFO;

        public StatusToastBanner() {
            setOpaque(false);
            setVisible(false);
        }

        public void clear() {
            message = "";
            setVisible(false);
            repaint();
        }

        public void showMessage(String msg, Type type) {
            this.message = msg == null ? "" : msg;
            this.type = type;
            setVisible(!this.message.isEmpty());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!isVisible() || message.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color accent = type == Type.SUCCESS ? ThemePalette.SEMANTIC_SAGE
                         : (type == Type.ERROR ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.ACCENT_BURGUNDY);

            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 24));
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10));

            g2.setFont(ThemePalette.FONT_SMALL);
            g2.setColor(ThemePalette.TEXT_CHARCOAL);
            FontMetrics fm = g2.getFontMetrics();
            String prefix = type == Type.SUCCESS ? "[OK]  " : (type == Type.ERROR ? "[!]  " : "[i]  ");
            g2.drawString(prefix + message, 14, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    public static class ViewportWidthPanel extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return Math.max(100, visibleRect.height - 40); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(null);
        sp.getViewport().setBackground(ThemePalette.BG_IVORY);
        JScrollBar vbar = sp.getVerticalScrollBar();
        vbar.setUnitIncrement(18);
        vbar.setPreferredSize(new Dimension(10, 0));
        vbar.setBackground(ThemePalette.BG_IVORY);
        vbar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = ThemePalette.ACCENT_ROSE;
                this.trackColor = ThemePalette.BG_IVORY;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return emptyBtn(); }
            @Override protected JButton createIncreaseButton(int orientation) { return emptyBtn(); }
            private JButton emptyBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.ACCENT_ROSE);
                g2.fill(new RoundRectangle2D.Float(thumbBounds.x + 2, thumbBounds.y + 2,
                    Math.max(4, thumbBounds.width - 4), Math.max(16, thumbBounds.height - 4), 6, 6));
                g2.dispose();
            }
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(ThemePalette.BG_IVORY);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }
        });
    }

    /**
     * Responsive FlowLayout that wraps items cleanly inside JScrollPane viewports.
     */
    public static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension min = layoutSize(target, false);
            min.width -= (getHgap() + 1);
            return min;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;
                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }
                if (targetWidth == 0) targetWidth = container.getSize().width;
                if (targetWidth <= 0) {
                    JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                    if (sp != null && sp.getViewport().getWidth() > 0) {
                        targetWidth = sp.getViewport().getWidth() - 48;
                    }
                }
                if (targetWidth <= 0) targetWidth = 1120;

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth != 0) rowWidth += hgap;
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);
                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    dim.width -= (hgap + 1);
                }
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) dim.height += getVgap();
            dim.height += rowHeight;
        }
    }
}
