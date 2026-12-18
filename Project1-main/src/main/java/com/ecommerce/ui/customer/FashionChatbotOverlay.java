package com.ecommerce.ui.customer;

import com.ecommerce.service.FashionChatbotService;
import com.ecommerce.service.FashionChatbotService.ChatResponse;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ProductArtworkPanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.WrapLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;

/**
 * Floating AI Fashion Shopping Assistant overlay anchored at the bottom-right corner
 * of CustomerDashboard. Styled in NEXUS LUXE Deep Burgundy & Warm Ivory.
 */
public class FashionChatbotOverlay {

    public interface ChatbotHostActions {
        void onViewProduct(ProductItem product);
        void onAddToCart(ProductItem product);
        void onNavigate(String route);
    }

    private static final String[] QUICK_SUGGESTIONS = {
        "Show Men's Collection",
        "Show Women's Collection",
        "Show New Arrivals",
        "Show Best Offers",
        "Track My Order",
        "Contact Support"
    };

    private final String username;
    private final ChatbotHostActions hostActions;
    private final FashionChatbotService chatbotService = new FashionChatbotService();

    private final FloatingChatTrigger triggerButton = new FloatingChatTrigger();
    private final RoundedPanel chatWindow = new RoundedPanel(18, ThemePalette.BG_IVORY, ThemePalette.BORDER_BEIGE);
    private final JPanel messagesColumn = new JPanel();
    private final JScrollPane messagesScroll;
    private final ModernField inputField = new ModernField("Ask about styles under ₹5,000, sizes, coupons, orders...", ModernField.IconType.NONE);
    private final PrimaryButton sendButton = new PrimaryButton("Send");

    private JPanel typingBubble;
    private boolean open = false;
    private boolean welcomeShown = false;

    public FashionChatbotOverlay(String username, ChatbotHostActions hostActions) {
        this.username = username == null ? "guest" : username;
        this.hostActions = hostActions;

        // Build Chat Window
        chatWindow.setLayout(new BorderLayout(0, 0));
        chatWindow.setVisible(false);
        chatWindow.add(buildHeader(), BorderLayout.NORTH);

        messagesColumn.setOpaque(true);
        messagesColumn.setBackground(ThemePalette.BG_IVORY);
        messagesColumn.setLayout(new BoxLayout(messagesColumn, BoxLayout.Y_AXIS));
        messagesColumn.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel alignTop = new JPanel(new BorderLayout());
        alignTop.setBackground(ThemePalette.BG_IVORY);
        alignTop.add(messagesColumn, BorderLayout.NORTH);

        messagesScroll = new JScrollPane(alignTop);
        messagesScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        UiComponents.styleScrollPane(messagesScroll);
        chatWindow.add(messagesScroll, BorderLayout.CENTER);

        chatWindow.add(buildFooter(), BorderLayout.SOUTH);

        triggerButton.addActionListener(e -> toggleOpen());
    }

    public JButton getTriggerButton() {
        return triggerButton;
    }

    public JPanel getChatWindow() {
        return chatWindow;
    }

    public boolean isOpen() {
        return open;
    }

    public void openChat() {
        if (!open) {
            toggleOpen();
        }
    }

    public void toggleOpen() {
        open = !open;
        chatWindow.setVisible(open);
        triggerButton.setActiveOpen(open);
        if (open && !welcomeShown) {
            welcomeShown = true;
            addBotMessage(
                "Welcome to NEXUS LUXE, " + username + "! I'm your Atelier AI Stylist.\n"
                    + "I can help you discover outfits below ₹5,000, check live sizes & stock, apply active coupons, assist with your shopping bag, or track your orders.",
                List.of(), null, null
            );
        }
        if (open) {
            SwingUtilities.invokeLater(() -> inputField.requestFocusInWindow());
        }
    }

    public void reposition(int hostWidth, int hostHeight) {
        if (hostWidth <= 0 || hostHeight <= 0) return;

        boolean mobile = hostWidth < 760;
        int btnW = mobile ? 54 : 154;
        int btnH = 48;
        int margin = mobile ? 14 : 22;

        int bx = Math.max(8, hostWidth - btnW - margin);
        int by = Math.max(8, hostHeight - btnH - margin);
        triggerButton.setCompactMode(mobile);
        triggerButton.setBounds(bx, by, btnW, btnH);

        int winW = mobile ? Math.max(280, hostWidth - 24) : Math.min(430, hostWidth - 44);
        int winH = mobile ? Math.max(360, hostHeight - 92) : Math.min(585, hostHeight - 98);
        int wx = Math.max(12, hostWidth - winW - margin);
        int wy = Math.max(12, by - winH - 12);
        chatWindow.setBounds(wx, wy, winW, winH);
        chatWindow.revalidate();
    }

    /**
     * Programmatic helper for submitting a message (used both by UI interactions and tests).
     */
    public void sendMessage(String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) return;
        if (!open) openChat();
        inputField.setText("");
        addUserMessage(clean);
        showTypingIndicator();

        sendButton.setEnabled(false);
        SwingWorker<ChatResponse, Void> worker = new SwingWorker<>() {
            @Override
            protected ChatResponse doInBackground() {
                return chatbotService.answer(username, clean);
            }

            @Override
            protected void done() {
                hideTypingIndicator();
                sendButton.setEnabled(true);
                try {
                    ChatResponse resp = get();
                    addBotMessage(resp.getReplyText(), resp.getProducts(), resp.getActionRoute(), resp.getActionLabel());
                } catch (Exception ex) {
                    addBotMessage(
                        "I had a brief hiccup checking the catalog. Please try asking again or open Shop Products.",
                        List.of(), "SHOP", "Open Shop Products →"
                    );
                }
            }
        };
        worker.execute();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() + 14, 18, 18));
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(12, 16, 12, 12));

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("NEXUS LUXE • Atelier AI");
        title.setFont(new Font("Georgia", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        titleCol.add(title);

        JLabel sub = new JLabel("AI Stylist • Catalog & Orders");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(new Color(245, 224, 224));
        titleCol.add(sub);
        header.add(titleCol, BorderLayout.CENTER);

        JButton closeBtn = new JButton("×");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setMargin(new java.awt.Insets(0, 0, 0, 0));
        closeBtn.setBorder(new EmptyBorder(0, 8, 2, 8));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(36, 30));
        closeBtn.addActionListener(e -> toggleOpen());
        header.add(closeBtn, BorderLayout.EAST);

        return header;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel();
        footer.setOpaque(true);
        footer.setBackground(ThemePalette.CARD_WHITE);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, ThemePalette.BORDER_BEIGE),
            new EmptyBorder(8, 10, 10, 10)
        ));

        // Quick Suggestion Chips
        JPanel chips = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 4));
        chips.setOpaque(false);
        chips.setAlignmentX(0f);
        for (String chipText : QUICK_SUGGESTIONS) {
            SecondaryButton chip = new SecondaryButton(chipText, ThemePalette.BORDER_BEIGE);
            chip.setFont(new Font("Segoe UI", Font.BOLD, 10));
            chip.setBorder(new EmptyBorder(4, 8, 4, 8));
            chip.addActionListener(e -> sendMessage(chipText));
            chips.add(chip);
        }
        footer.add(chips);
        footer.add(Box.createVerticalStrut(6));

        // Input Field + Send Button
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.setAlignmentX(0f);
        inputField.setPreferredSize(new Dimension(240, 38));
        inputField.addActionListener(e -> sendMessage(inputField.getText()));
        sendButton.setPreferredSize(new Dimension(76, 38));
        sendButton.addActionListener(e -> sendMessage(inputField.getText()));
        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(sendButton, BorderLayout.EAST);
        footer.add(inputRow);

        return footer;
    }

    private void addUserMessage(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(0f);

        RoundedPanel bubble = new RoundedPanel(14, ThemePalette.ACCENT_BURGUNDY, ThemePalette.ACCENT_BURGUNDY);
        bubble.setShadowEnabled(false);
        bubble.setLayout(new BorderLayout());
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel lbl = new JLabel(toWrappedHtml(text, 250));
        lbl.setFont(ThemePalette.FONT_SMALL);
        lbl.setForeground(Color.WHITE);
        bubble.add(lbl, BorderLayout.CENTER);

        row.add(bubble);
        messagesColumn.add(row);
        messagesColumn.add(Box.createVerticalStrut(8));
        refreshChatScroll();
    }

    private void addBotMessage(String text, List<ProductItem> products, String actionRoute, String actionLabel) {
        RoundedPanel bubble = new RoundedPanel(14, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        bubble.setShadowEnabled(false);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(10, 12, 10, 12));
        bubble.setAlignmentX(0f);

        JLabel roleTag = new JLabel("ATELIER AI STYLIST");
        roleTag.setFont(new Font("Segoe UI", Font.BOLD, 9));
        roleTag.setForeground(ThemePalette.ACCENT_BURGUNDY);
        roleTag.setAlignmentX(0f);
        bubble.add(roleTag);
        bubble.add(Box.createVerticalStrut(4));

        JLabel msgLbl = new JLabel(toWrappedHtml(text, 310));
        msgLbl.setFont(ThemePalette.FONT_SMALL);
        msgLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        msgLbl.setAlignmentX(0f);
        bubble.add(msgLbl);

        if (products != null && !products.isEmpty()) {
            bubble.add(Box.createVerticalStrut(8));
            for (ProductItem p : products) {
                bubble.add(createMiniProductCard(p));
                bubble.add(Box.createVerticalStrut(6));
            }
        }

        if (actionRoute != null && actionLabel != null && !actionLabel.isBlank()) {
            bubble.add(Box.createVerticalStrut(4));
            SecondaryButton navBtn = new SecondaryButton(actionLabel, ThemePalette.ACCENT_BURGUNDY);
            navBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
            navBtn.setFont(ThemePalette.FONT_BADGE);
            navBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
            navBtn.setAlignmentX(0f);
            navBtn.addActionListener(e -> hostActions.onNavigate(actionRoute));
            bubble.add(navBtn);
        }

        messagesColumn.add(bubble);
        messagesColumn.add(Box.createVerticalStrut(8));
        refreshChatScroll();
    }

    private JPanel createMiniProductCard(ProductItem p) {
        RoundedPanel card = new RoundedPanel(12, ThemePalette.BG_IVORY, ThemePalette.BORDER_BEIGE);
        card.setShadowEnabled(false);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(8, 8, 8, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        card.setAlignmentX(0f);

        ProductArtworkPanel thumb = new ProductArtworkPanel(p, 8);
        thumb.setPreferredSize(new Dimension(64, 74));
        card.add(thumb, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 11));
        name.setForeground(ThemePalette.TEXT_CHARCOAL);
        name.setAlignmentX(0f);
        info.add(name);

        JLabel meta = new JLabel(ThemePalette.formatInr(p.getPrice()) + "  •  " + p.getStockStatusLabel()
            + " (" + p.getStockQty() + ")");
        meta.setFont(new Font("Segoe UI", Font.BOLD, 11));
        meta.setForeground(ThemePalette.ACCENT_BURGUNDY);
        meta.setAlignmentX(0f);
        info.add(meta);

        JLabel sz = new JLabel("Sizes: " + String.join(", ", p.getSizes()));
        sz.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sz.setForeground(ThemePalette.TEXT_MUTED);
        sz.setAlignmentX(0f);
        info.add(sz);
        info.add(Box.createVerticalStrut(4));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(0f);

        SecondaryButton viewBtn = new SecondaryButton("View", ThemePalette.BORDER_BEIGE);
        viewBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        viewBtn.setBorder(new EmptyBorder(3, 8, 3, 8));
        viewBtn.addActionListener(e -> hostActions.onViewProduct(p));
        btns.add(viewBtn);

        boolean available = p.getStockQty() > 0;
        PrimaryButton addBtn = new PrimaryButton(available ? "+ Cart" : "Sold Out");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        addBtn.setBorder(new EmptyBorder(3, 9, 3, 9));
        addBtn.setEnabled(available);
        addBtn.addActionListener(e -> hostActions.onAddToCart(p));
        btns.add(addBtn);

        info.add(btns);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void showTypingIndicator() {
        hideTypingIndicator();
        RoundedPanel bubble = new RoundedPanel(12, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        bubble.setShadowEnabled(false);
        bubble.setLayout(new BorderLayout());
        bubble.setBorder(new EmptyBorder(7, 12, 7, 12));
        bubble.setAlignmentX(0f);

        JLabel lbl = new JLabel("Atelier AI is checking catalog & availability...");
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lbl.setForeground(ThemePalette.TEXT_MUTED);
        bubble.add(lbl, BorderLayout.CENTER);

        typingBubble = bubble;
        messagesColumn.add(typingBubble);
        refreshChatScroll();
    }

    private void hideTypingIndicator() {
        if (typingBubble != null) {
            messagesColumn.remove(typingBubble);
            typingBubble = null;
            refreshChatScroll();
        }
    }

    private void refreshChatScroll() {
        messagesColumn.revalidate();
        messagesColumn.repaint();
        SwingUtilities.invokeLater(() -> {
            if (messagesScroll.getVerticalScrollBar() != null) {
                messagesScroll.getVerticalScrollBar().setValue(messagesScroll.getVerticalScrollBar().getMaximum());
            }
        });
    }

    private static String toWrappedHtml(String raw, int widthPx) {
        String escaped = raw.replace("&", "&amp;")
                            .replace("<", "&lt;")
                            .replace(">", "&gt;")
                            .replace("\n", "<br/>");
        return "<html><body style='width:" + widthPx + "px;'>" + escaped + "</body></html>";
    }

    /**
     * Floating burgundy pill/circle button anchored at bottom-right with vector chat icon.
     */
    private static class FloatingChatTrigger extends JButton {
        private boolean hovered = false;
        private boolean activeOpen = false;
        private boolean compactMode = false;

        FloatingChatTrigger() {
            super("Atelier AI");
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(8, 42, 8, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Ask NEXUS LUXE AI Shopping Assistant");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActiveOpen(boolean activeOpen) {
            this.activeOpen = activeOpen;
            setText(compactMode ? "" : (activeOpen ? "Close AI" : "Atelier AI"));
            repaint();
        }

        void setCompactMode(boolean compact) {
            this.compactMode = compact;
            setText(compact ? "" : (activeOpen ? "Close AI" : "Atelier AI"));
            setBorder(compact ? new EmptyBorder(0, 0, 0, 0) : new EmptyBorder(8, 42, 8, 14));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = compactMode ? h : 24;

            // Soft drop shadow
            g2.setColor(new Color(41, 35, 33, 55));
            g2.fill(new RoundRectangle2D.Float(2, 3, w - 2, h - 2, arc, arc));

            g2.setColor(hovered || activeOpen ? ThemePalette.ACCENT_BURGUNDY_PRESSED : ThemePalette.ACCENT_BURGUNDY);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 2, h - 3, arc, arc));

            g2.setColor(ThemePalette.ACCENT_ROSE);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 3f, h - 4f, arc, arc));

            // Crisp vector chat bubble + sparkle icon
            int ix = compactMode ? (w - 20) / 2 : 14;
            int iy = (h - 20) / 2;
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(ix, iy + 1, 16, 12, 5, 5);
            g2.drawLine(ix + 4, iy + 13, ix + 3, iy + 17);
            g2.drawLine(ix + 3, iy + 17, ix + 8, iy + 13);
            g2.fillOval(ix + 4, iy + 6, 2, 2);
            g2.fillOval(ix + 7, iy + 6, 2, 2);
            g2.fillOval(ix + 10, iy + 6, 2, 2);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
