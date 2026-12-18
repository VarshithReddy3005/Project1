package com.ecommerce.ui;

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

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.ecommerce.model.User;
import com.ecommerce.service.AuthService;
import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.theme.AuthShowcasePanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernCheckBox;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.ModernPasswordField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

/**
 * NEXUS LUXE Fashion Platform • Login Frame (Warm Ivory & Deep Burgundy Theme).
 * Preserves AuthService login with graceful UI preview fallback when db.properties is absent.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;

    private ModernField usernameField;
    private ModernPasswordField passwordField;
    private ModernCheckBox rememberMeCheckBox;
    private PrimaryButton loginButton;
    private StatusToastBanner statusBanner;
    private boolean windowReady = false;

    public LoginFrame() {
        this.authService = new AuthService();

        setTitle("NEXUS LUXE • Fashion House Sign In");
        setSize(1020, 660);
        setMinimumSize(new Dimension(820, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ThemePalette.BG_IVORY);
        setContentPane(root);

        RoundedPanel card = new RoundedPanel(24, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(860, 535));

        AuthShowcasePanel leftShowcase = new AuthShowcasePanel(
            "ATELIER MEMBER ACCESS",
            "Curated Fashion &amp; Timeless Silhouettes.",
            "Sign in to shop Women's, Men's, Footwear, and Accessories collections."
        );
        card.add(leftShowcase, BorderLayout.WEST);
        card.add(buildFormPanel(), BorderLayout.CENTER);

        root.add(card, new GridBagConstraints());
        setVisible(true);

        Timer warmup = new Timer(250, e -> windowReady = true);
        warmup.setRepeats(false);
        warmup.start();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(36, 42, 30, 42));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(ThemePalette.FONT_H1);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        title.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);

        form.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Sign in to continue your NEXUS LUXE shopping experience");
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

        form.add(createFieldLabel("USERNAME OR EMAIL"));
        form.add(Box.createVerticalStrut(6));

        usernameField = new ModernField("Enter your username or email", ModernField.IconType.USER);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        usernameField.setPreferredSize(new Dimension(380, 44));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(usernameField);

        form.add(Box.createVerticalStrut(14));

        form.add(createFieldLabel("PASSWORD"));
        form.add(Box.createVerticalStrut(6));

        passwordField = new ModernPasswordField("Enter your password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passwordField.setPreferredSize(new Dimension(380, 44));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passwordField);

        form.add(Box.createVerticalStrut(12));

        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        optionsRow.setAlignmentX(LEFT_ALIGNMENT);

        rememberMeCheckBox = new ModernCheckBox("Remember this device");
        optionsRow.add(rememberMeCheckBox, BorderLayout.WEST);

        JLabel forgotLink = createLinkLabel("Forgot password?", ThemePalette.ACCENT_BURGUNDY);
        forgotLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleForgotPassword(); }
        });
        optionsRow.add(forgotLink, BorderLayout.EAST);
        form.add(optionsRow);

        form.add(Box.createVerticalStrut(20));

        loginButton = new PrimaryButton("Sign In to Boutique");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setPreferredSize(new Dimension(380, 46));
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        form.add(loginButton);

        form.add(Box.createVerticalStrut(18));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        footer.setOpaque(false);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        footer.setAlignmentX(LEFT_ALIGNMENT);

        JLabel noAcc = new JLabel("New to NEXUS LUXE?");
        noAcc.setFont(ThemePalette.FONT_SMALL);
        noAcc.setForeground(ThemePalette.TEXT_MUTED);
        footer.add(noAcc);

        JLabel createLink = createLinkLabel("Create an Account", ThemePalette.ACCENT_BURGUNDY);
        createLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });
        footer.add(createLink);
        form.add(footer);

        form.add(Box.createVerticalStrut(6));

        JPanel demoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        demoRow.setOpaque(false);
        demoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        demoRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel demoLbl = new JLabel("Quick Preview:");
        demoLbl.setFont(ThemePalette.FONT_SMALL);
        demoLbl.setForeground(ThemePalette.TEXT_MUTED);
        demoRow.add(demoLbl);

        JLabel custPreview = createLinkLabel("Customer Storefront", ThemePalette.ACCENT_BURGUNDY);
        custPreview.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                User demoCustomer = new User("alex_customer", "", "CUSTOMER");
                demoCustomer.setUserId(101);
                new CustomerDashboard(demoCustomer).setVisible(true);
                dispose();
            }
        });
        demoRow.add(custPreview);

        JLabel sep = new JLabel("•");
        sep.setForeground(ThemePalette.TEXT_MUTED);
        demoRow.add(sep);

        JLabel admPortal = createLinkLabel("Staff Admin Portal →", ThemePalette.ACCENT_BURGUNDY);
        admPortal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new AdminLoginFrame().setVisible(true);
                dispose();
            }
        });
        demoRow.add(admPortal);
        form.add(demoRow);

        usernameField.addActionListener(e -> loginUser());
        passwordField.addActionListener(e -> loginUser());
        loginButton.addActionListener(e -> loginUser());

        return form;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemePalette.FONT_LABEL);
        lbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel createLinkLabel(String text, Color baseColor) {
        JLabel link = new JLabel(text);
        link.setFont(new Font("Segoe UI", Font.BOLD, 12));
        link.setForeground(baseColor);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { link.setForeground(ThemePalette.ACCENT_ROSE); }
            @Override public void mouseExited(MouseEvent e) { link.setForeground(baseColor); }
        });
        return link;
    }

    public void setUsername(String username) {
        if (usernameField != null && username != null) {
            usernameField.setText(username);
            if (passwordField != null) {
                passwordField.requestFocusInWindow();
            }
        }
    }

    public void showRegistrationSuccess(String message) {
        if (statusBanner != null) {
            statusBanner.showMessage(message, StatusToastBanner.Type.SUCCESS);
        }
    }

    private boolean isLiveDbAvailable() {
        if (LoginFrame.class.getClassLoader().getResource("db.properties") == null) {
            return false;
        }
        try {
            return authService.isDatabaseConnected();
        } catch (Throwable ex) {
            return false;
        }
    }

    private void handleForgotPassword() {
        String entered = usernameField.getText().trim();
        String user = entered.isEmpty()
            ? JOptionPane.showInputDialog(this, "Enter your registered username to verify account:", "Password Recovery", JOptionPane.QUESTION_MESSAGE)
            : entered;
        if (user == null || user.trim().isEmpty()) return;

        boolean exists = isLiveDbAvailable()
            ? authService.isUsernameTaken(user.trim())
            : UiMockStore.getInstance().isMockUsernameTaken(user.trim());
        if (exists) {
            statusBanner.showMessage("Account '" + user.trim() + "' verified. Contact concierge@nexusluxe.com for reset.", StatusToastBanner.Type.INFO);
        } else {
            statusBanner.showMessage("No account found with username '" + user.trim() + "'.", StatusToastBanner.Type.ERROR);
        }
    }

    private void loginUser() {
        if (!windowReady) return;

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            usernameField.setErrorState(username.isEmpty());
            statusBanner.showMessage("Please enter both username and password.", StatusToastBanner.Type.ERROR);
            return;
        }

        loginButton.setLoading(true);
        Timer delay = new Timer(220, evt -> {
            User loggedIn = null;
            boolean usedDb = false;
            if (isLiveDbAvailable()) {
                try {
                    loggedIn = authService.login(username, password);
                    usedDb = true;
                } catch (Throwable ignored) {
                    usedDb = false;
                }
            }
            if (!usedDb) {
                loggedIn = UiMockStore.getInstance().loginMockAccount(username, password);
            }

            loginButton.setLoading(false);
            if (loggedIn != null) {
                final User authenticatedUser = loggedIn;
                String rawRole = authenticatedUser.getRole();
                String role = rawRole != null ? rawRole.trim().toUpperCase() : "";

                if ("ADMIN".equals(role)) {
                    statusBanner.showMessage("Admin accounts must sign in through the dedicated Staff Admin Portal.", StatusToastBanner.Type.INFO);
                } else if ("CUSTOMER".equals(role)) {
                    statusBanner.showMessage("Welcome back, " + authenticatedUser.getUsername() + "!", StatusToastBanner.Type.SUCCESS);
                    Timer open = new Timer(260, d -> {
                        new CustomerDashboard(authenticatedUser).setVisible(true);
                        dispose();
                    });
                    open.setRepeats(false);
                    open.start();
                } else {
                    statusBanner.showMessage("Access denied: Role '" + rawRole + "' is not authorized.", StatusToastBanner.Type.ERROR);
                }
            } else {
                statusBanner.showMessage("Invalid username or password. Please try again.", StatusToastBanner.Type.ERROR);
            }
        });
        delay.setRepeats(false);
        delay.start();
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
