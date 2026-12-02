package ui;

import exceptions.InvalidLoginException;
import models.Admin;
import models.Member;
import models.Trainer;
import models.User;
import services.GymSystemManager;

import javax.swing.*;

public class LoginForm extends JFrame {
    private JTextField userIdField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JPanel LoginMenu;
    private JPanel cardPanel;
    private JLabel userIDLabel;
    private JLabel passwordLabel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel logoLabel;
    private JLabel brandLabel;
    private JPanel dividerPanel;
    private JLabel footerLabel;
    private JLabel passwordErrorLabel;

    private final GymSystemManager manager =
            GymSystemManager.getInstance();

    public LoginForm() {
        setContentPane(LoginMenu);
        UITheme.configureWindow(this, "Hussle Fitness - Gym Membership System (Sign In)");
        getRootPane().setDefaultButton(loginButton);

        if (passwordErrorLabel != null) {
            passwordErrorLabel.setFont(UITheme.FONT_HELPER);
            passwordErrorLabel.setForeground(UITheme.STATUS_RED_TEXT);
            passwordErrorLabel.setText(" ");
        }

        loginButton.addActionListener(e -> handleLogin());
        userIdField.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> UITheme.switchFrame(this, new RegisterForm()));

        // Auto-insert dashes into XX-XXXX-XXX as digits are typed; skip on Backspace so '-' can be deleted
        userIdField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_BACK_SPACE) return;
                String d = userIdField.getText().replaceAll("[^0-9]", "");
                if (d.length() > 9) d = d.substring(0, 9);
                if (d.length() >= 6) {
                    d = d.substring(0, 2) + "-" + d.substring(2, 6) + "-" + d.substring(6);
                } else if (d.length() >= 2) {
                    d = d.substring(0, 2) + "-" + d.substring(2);
                }
                if (!userIdField.getText().equals(d)) userIdField.setText(d);
            }
        });


    }

    private void createUIComponents() {
        LoginMenu = new UITheme.BackgroundPanel(UITheme.loadImage(getClass(), UITheme.LOGIN_BG_ASSET));
        logoLabel = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, 34);
        cardPanel = new UITheme.GlassCardPanel();
        userIdField = new UITheme.DarkTextField("xx-xxxx-xxx");
        passwordField = new UITheme.DarkPasswordField("Enter password");
        loginButton = new UITheme.GradientButton("Log In", UITheme.PRIMARY_BLUE, UITheme.PRIMARY_BLUE);
        dividerPanel = new UITheme.DividerWithLabel("or");
        registerButton = new UITheme.OutlineAccentButton("Create New Account");
    }

    private void handleLogin() {
        if (passwordErrorLabel != null) {
            passwordErrorLabel.setText(" ");
        }

        String userID = userIdField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (userID.isEmpty() || password.isEmpty()) {
            passwordErrorLabel.setText("Please enter both User ID and password");
            return;
        }

        if (!userID.matches("\\d{2}-\\d{4}-\\d{3}")) {
            userIdField.setText("");
            passwordErrorLabel.setText("Invalid User ID format (XX-XXXX-XXX).");
            return;
        }

        try {
            User matchedUser = manager.authenticate(userID, password);

            if (matchedUser instanceof Member member) {
                UITheme.switchFrame(this, new MemberDashboard(member));
            } else if (matchedUser instanceof Trainer trainer) {
                UITheme.switchFrame(this, new TrainerDashboard(trainer));
            } else if (matchedUser instanceof Admin admin) {
                UITheme.switchFrame(this, new AdminDashboard(admin));
            }

        } catch (InvalidLoginException ex) {
            if (passwordErrorLabel != null) {
                passwordErrorLabel.setText(ex.getMessage());
            }
            passwordField.setText("");
        }

    }
}
