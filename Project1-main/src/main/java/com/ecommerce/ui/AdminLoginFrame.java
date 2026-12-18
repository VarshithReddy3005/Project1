package com.ecommerce.ui;

import com.ecommerce.model.User;
import com.ecommerce.service.AuthService;
import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.theme.AuthShowcasePanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.ModernPasswordField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * NEXUS LUXE • Dedicated Executive Admin Authentication Screen.
 * Kept strictly separated from customer shopping navigation and credential flows.
 */
public class AdminLoginFrame extends JFrame {

    private final AuthService authService;
    private ModernField adminIdentifierField;
    private ModernPasswordField passwordField;
    private PrimaryButton signInBtn;
    private StatusToastBanner statusBanner;
    private boolean windowReady = false;

    public AdminLoginFrame() {
        this.authService = new AuthService();

        setTitle("NEXUS LUXE • Executive Admin Portal Sign In");
        setSize(1020, 660);
        setMinimumSize(new Dimension(840, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ThemePalette.BG_IVORY);
        setContentPane(root);

        RoundedPanel card = new RoundedPanel(24, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(860, 540));

        AuthShowcasePanel leftShowcase = new AuthShowcasePanel(
            "EXECUTIVE ADMIN PORTAL",
            "Atelier Merchandising &amp; Store Operations.",
            "Manage fashion collections, size-wise inventory, fulfillment queues, client ledgers, and seasonal campaigns."
        );
        card.add(leftShowcase, BorderLayout.WEST);
        card.add(buildFormPanel(), BorderLayout.CENTER);

        root.add(card, new GridBagConstraints());

        Timer warmup = new Timer(220, e -> windowReady = true);
        warmup.setRepeats(false);
        warmup.start();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(34, 42, 28, 42));

        JLabel title = new JLabel("Admin Console Sign In");
        title.setFont(ThemePalette.FONT_H1);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        title.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Authorized NEXUS LUXE merchandising & operations staff only");
        subtitle.setFont(ThemePalette.FONT_SMALL);
        subtitle.setForeground(ThemePalette.TEXT_MUTED);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        form.add(subtitle);
        form.add(Box.createVerticalStrut(14));

        statusBanner = new StatusToastBanner();
        statusBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        statusBanner.setPreferredSize(new Dimension(380, 38));
        statusBanner.setAlignmentX(LEFT_ALIGNMENT);
        form.add(statusBanner);
        form.add(Box.createVerticalStrut(12));

        form.add(createLabel("ADMIN EMAIL OR USERNAME"));
        form.add(Box.createVerticalStrut(6));
        adminIdentifierField = new ModernField("Enter admin email or username", ModernField.IconType.USER);
        adminIdentifierField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        adminIdentifierField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(adminIdentifierField);
        form.add(Box.createVerticalStrut(14));

        form.add(createLabel("ADMIN PASSWORD"));
        form.add(Box.createVerticalStrut(6));
        passwordField = new ModernPasswordField("Enter admin password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(18));

        signInBtn = new PrimaryButton("Sign In to Admin Panel");
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        signInBtn.setAlignmentX(LEFT_ALIGNMENT);
        form.add(signInBtn);
        form.add(Box.createVerticalStrut(12));

        // Clearly identified frontend demo admin access without exposing real credentials
        RoundedPanel demoBox = new RoundedPanel(14, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        demoBox.setShadowEnabled(false);
        demoBox.setLayout(new BorderLayout(10, 4));
        demoBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        demoBox.setAlignmentX(LEFT_ALIGNMENT);

        JPanel demoText = new JPanel();
        demoText.setOpaque(false);
        demoText.setLayout(new BoxLayout(demoText, BoxLayout.Y_AXIS));
        JLabel dt1 = new JLabel("FRONTEND DEMO MODE");
        dt1.setFont(ThemePalette.FONT_BADGE);
        dt1.setForeground(ThemePalette.ACCENT_BURGUNDY);
        JLabel dt2 = new JLabel("Preview admin workspace safely (demo session only)");
        dt2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dt2.setForeground(ThemePalette.TEXT_MUTED);
        demoText.add(dt1);
        demoText.add(dt2);
        demoBox.add(demoText, BorderLayout.CENTER);

        SecondaryButton demoBtn = new SecondaryButton("Demo Admin Login", ThemePalette.ACCENT_BURGUNDY);
        demoBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
        demoBtn.addActionListener(e -> enterDemoAdminSession());
        demoBox.add(demoBtn, BorderLayout.EAST);
        form.add(demoBox);

        form.add(Box.createVerticalStrut(16));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        footer.setOpaque(false);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        footer.setAlignmentX(LEFT_ALIGNMENT);

        JLabel backLink = new JLabel("← Return to Customer Storefront Sign In");
        backLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backLink.setForeground(ThemePalette.ACCENT_BURGUNDY);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { backLink.setForeground(ThemePalette.ACCENT_ROSE); }
            @Override public void mouseExited(MouseEvent e) { backLink.setForeground(ThemePalette.ACCENT_BURGUNDY); }
            @Override public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        footer.add(backLink);
        form.add(footer);

        adminIdentifierField.addActionListener(e -> authenticateAdmin());
        passwordField.addActionListener(e -> authenticateAdmin());
        signInBtn.addActionListener(e -> authenticateAdmin());
        return form;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(ThemePalette.FONT_LABEL);
        l.setForeground(ThemePalette.TEXT_CHARCOAL);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private boolean isLiveDbAvailable() {
        if (AdminLoginFrame.class.getClassLoader().getResource("db.properties") == null) {
            return false;
        }
        try {
            return authService.isDatabaseConnected();
        } catch (Throwable ex) {
            return false;
        }
    }

    private void enterDemoAdminSession() {
        User demoAdmin = UiMockStore.getInstance().loginDemoAdmin();
        if (demoAdmin == null) {
            statusBanner.showMessage("Demo admin session unavailable.", StatusToastBanner.Type.ERROR);
            return;
        }
        statusBanner.showMessage("Demo Admin session authenticated cleanly.", StatusToastBanner.Type.SUCCESS);
        Timer open = new Timer(220, evt -> {
            new AdminDashboard(demoAdmin).setVisible(true);
            dispose();
        });
        open.setRepeats(false);
        open.start();
    }

    private void authenticateAdmin() {
        if (!windowReady) return;
        String identifier = adminIdentifierField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            adminIdentifierField.setErrorState(identifier.isEmpty());
            statusBanner.showMessage("Please enter your admin username/email and password.", StatusToastBanner.Type.ERROR);
            return;
        }

        // Normalize admin email alias if entered in frontend demo
        String normalizedUser = identifier.equalsIgnoreCase("admin@nexusluxe.com") ? "nexus_admin" : identifier;

        signInBtn.setLoading(true);
        Timer delay = new Timer(200, evt -> {
            User found = null;
            boolean usedDb = false;
            if (isLiveDbAvailable()) {
                try {
                    found = authService.login(normalizedUser, password);
                    usedDb = true;
                } catch (Throwable ignored) {
                    usedDb = false;
                }
            }
            if (!usedDb) {
                found = UiMockStore.getInstance().loginMockAccount(normalizedUser, password);
            }

            signInBtn.setLoading(false);
            if (found == null) {
                adminIdentifierField.setErrorState(true);
                statusBanner.showMessage("Invalid admin credentials. Please verify and try again.", StatusToastBanner.Type.ERROR);
                return;
            }
            String role = found.getRole() == null ? "" : found.getRole().trim().toUpperCase();
            if (!"ADMIN".equals(role)) {
                statusBanner.showMessage("Access denied: Customer accounts cannot access the Admin Portal.", StatusToastBanner.Type.ERROR);
                return;
            }

            final User authAdmin = found;
            statusBanner.showMessage("Authenticated: " + authAdmin.getUsername() + " [ADMIN]", StatusToastBanner.Type.SUCCESS);
            Timer open = new Timer(220, d -> {
                new AdminDashboard(authAdmin).setVisible(true);
                dispose();
            });
            open.setRepeats(false);
            open.start();
        });
        delay.setRepeats(false);
        delay.start();
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new AdminLoginFrame().setVisible(true));
    }
}
