package com.ecommerce.ui;

import java.awt.BorderLayout;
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
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.ecommerce.service.AuthService;
import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.theme.AuthShowcasePanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.ModernPasswordField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;

/**
 * NEXUS LUXE Fashion Platform • Customer Registration Frame (Warm Ivory & Deep Burgundy Theme).
 */
public class RegisterFrame extends JFrame {

    private final AuthService authService;

    private ModernField usernameField;
    private ModernPasswordField passwordField;
    private ModernPasswordField confirmPasswordField;
    private PrimaryButton registerButton;
    private StatusToastBanner statusBanner;
    private boolean windowReady = false;

    public RegisterFrame() {
        this.authService = new AuthService();

        setTitle("NEXUS LUXE • Create Fashion Account");
        setSize(1020, 680);
        setMinimumSize(new Dimension(820, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ThemePalette.BG_IVORY);
        setContentPane(root);

        RoundedPanel card = new RoundedPanel(24, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(860, 550));

        AuthShowcasePanel leftShowcase = new AuthShowcasePanel(
            "MEMBER ENROLLMENT",
            "Begin Your<br/>Wardrobe Curation.",
            "Join NEXUS LUXE for seasonal collections, wishlist curation, and priority dispatch."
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
        form.setBorder(new EmptyBorder(32, 42, 28, 42));

        JLabel title = new JLabel("Create Account");
        title.setFont(ThemePalette.FONT_H1);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        title.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);

        form.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Join NEXUS LUXE — curated fashion & personalized styling");
        subtitle.setFont(ThemePalette.FONT_SMALL);
        subtitle.setForeground(ThemePalette.TEXT_MUTED);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        form.add(subtitle);

        form.add(Box.createVerticalStrut(12));

        statusBanner = new StatusToastBanner();
        statusBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        statusBanner.setPreferredSize(new Dimension(380, 36));
        statusBanner.setAlignmentX(LEFT_ALIGNMENT);
        form.add(statusBanner);

        form.add(Box.createVerticalStrut(10));

        form.add(createFieldLabel("USERNAME"));
        form.add(Box.createVerticalStrut(5));
        usernameField = new ModernField("Choose a username (min 3 characters)", ModernField.IconType.USER);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setPreferredSize(new Dimension(380, 42));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(usernameField);

        form.add(Box.createVerticalStrut(12));

        form.add(createFieldLabel("PASSWORD"));
        form.add(Box.createVerticalStrut(5));
        passwordField = new ModernPasswordField("Minimum 6 characters");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setPreferredSize(new Dimension(380, 42));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passwordField);

        form.add(Box.createVerticalStrut(12));

        form.add(createFieldLabel("CONFIRM PASSWORD"));
        form.add(Box.createVerticalStrut(5));
        confirmPasswordField = new ModernPasswordField("Re-enter password");
        confirmPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        confirmPasswordField.setPreferredSize(new Dimension(380, 42));
        confirmPasswordField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(confirmPasswordField);

        form.add(Box.createVerticalStrut(20));

        registerButton = new PrimaryButton("Create Customer Account");
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        registerButton.setPreferredSize(new Dimension(380, 46));
        registerButton.setAlignmentX(LEFT_ALIGNMENT);
        form.add(registerButton);

        form.add(Box.createVerticalStrut(16));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        footer.setOpaque(false);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        footer.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hasAcc = new JLabel("Already have an account?");
        hasAcc.setFont(ThemePalette.FONT_SMALL);
        hasAcc.setForeground(ThemePalette.TEXT_MUTED);
        footer.add(hasAcc);

        JLabel signInLink = new JLabel("Sign In");
        signInLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        signInLink.setForeground(ThemePalette.ACCENT_BURGUNDY);
        signInLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signInLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { signInLink.setForeground(ThemePalette.ACCENT_ROSE); }
            @Override public void mouseExited(MouseEvent e) { signInLink.setForeground(ThemePalette.ACCENT_BURGUNDY); }
            @Override public void mouseClicked(MouseEvent e) { returnToLogin(null); }
        });
        footer.add(signInLink);
        form.add(footer);

        usernameField.addActionListener(e -> registerCustomer());
        passwordField.addActionListener(e -> registerCustomer());
        confirmPasswordField.addActionListener(e -> registerCustomer());
        registerButton.addActionListener(e -> registerCustomer());

        return form;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemePalette.FONT_LABEL);
        lbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private void registerCustomer() {
        if (!windowReady) return;

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            usernameField.setErrorState(username.isEmpty());
            statusBanner.showMessage("Please fill in all registration fields.", StatusToastBanner.Type.ERROR);
            return;
        }
        if (username.length() < 3) {
            usernameField.setErrorState(true);
            statusBanner.showMessage("Username must be at least 3 characters.", StatusToastBanner.Type.ERROR);
            return;
        }
        if (username.contains("@") || username.contains(" ")) {
            usernameField.setErrorState(true);
            statusBanner.showMessage("Please choose a username without '@' or spaces.", StatusToastBanner.Type.ERROR);
            return;
        }
        if (password.length() < 6) {
            statusBanner.showMessage("Password must be at least 6 characters.", StatusToastBanner.Type.ERROR);
            return;
        }
        if (!password.equals(confirm)) {
            statusBanner.showMessage("Passwords do not match. Please verify.", StatusToastBanner.Type.ERROR);
            return;
        }

        registerButton.setLoading(true);
        Timer process = new Timer(240, evt -> {
            boolean taken;
            boolean registered;
            boolean useDb = RegisterFrame.class.getClassLoader().getResource("db.properties") != null;
            if (useDb) {
                try {
                    useDb = authService.isDatabaseConnected();
                } catch (Throwable ignored) {
                    useDb = false;
                }
            }

            if (useDb) {
                taken = authService.isUsernameTaken(username);
                if (taken) {
                    registerButton.setLoading(false);
                    statusBanner.showMessage("Username is already taken. Choose another.", StatusToastBanner.Type.ERROR);
                    return;
                }
                registered = authService.register(username, password, "CUSTOMER");
            } else {
                UiMockStore mock = UiMockStore.getInstance();
                if (mock.isMockUsernameTaken(username)) {
                    registerButton.setLoading(false);
                    statusBanner.showMessage("Username is already taken. Choose another.", StatusToastBanner.Type.ERROR);
                    return;
                }
                registered = mock.registerMockCustomer(username, password);
            }

            registerButton.setLoading(false);
            if (registered) {
                statusBanner.showMessage(
                    useDb ? "Account created for " + username + "! Redirecting to Sign In..." : "Account created for " + username + " (UI Preview Mode)! Redirecting...",
                    StatusToastBanner.Type.SUCCESS
                );
                Timer redirect = new Timer(700, r -> returnToLogin(username));
                redirect.setRepeats(false);
                redirect.start();
            } else {
                statusBanner.showMessage("Registration failed. Please verify your inputs.", StatusToastBanner.Type.ERROR);
            }
        });
        process.setRepeats(false);
        process.start();
    }

    private void returnToLogin(String prefilledUsername) {
        LoginFrame login = new LoginFrame();
        if (prefilledUsername != null && !prefilledUsername.isEmpty()) {
            login.setUsername(prefilledUsername);
            login.showRegistrationSuccess("Account created for " + prefilledUsername + "! Sign in with your new credentials.");
        }
        login.setVisible(true);
        dispose();
    }
}
