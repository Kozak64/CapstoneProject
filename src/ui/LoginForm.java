package ui;

import exceptions.InvalidLoginException;
import models.Admin;
import models.Member;
import models.Trainer;
import models.User;
import services.GymSystemManager;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginForm extends JFrame {
    private JPanel LoginMenu;
    private JPanel headerBar;
    private JLabel logoLabel;
    private JScrollPane contentScrollPane;
    private JPanel scrollContentPanel;
    private JPanel cardPanel;
    private JLabel brandLabel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel userIDLabel;
    private JTextField userIdField;
    private JLabel passwordLabel;
    private JPasswordField passwordField;
    private JLabel passwordErrorLabel;
    private JButton loginButton;
    private JPanel dividerPanel;
    private JButton registerButton;

    private final GymSystemManager manager = GymSystemManager.getInstance();

    public LoginForm() {
        setContentPane(LoginMenu);
        UITheme.configureWindow(this, "Hussle Fitness - Gym Membership System (Sign In)");
        UITheme.styleTransparentScrollPane(contentScrollPane);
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

        userIdField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    return;
                }
                String digits = userIdField.getText().replaceAll("[^0-9]", "");
                if (digits.length() > 9) {
                    digits = digits.substring(0, 9);
                }
                if (digits.length() >= 6) {
                    digits = digits.substring(0, 2) + "-" + digits.substring(2, 6) + "-" + digits.substring(6);
                } else if (digits.length() >= 2) {
                    digits = digits.substring(0, 2) + "-" + digits.substring(2);
                }
                if (!userIdField.getText().equals(digits)) {
                    userIdField.setText(digits);
                }
            }
        });
    }

    private void createUIComponents() {
        LoginMenu = new UITheme.BackgroundPanel(UITheme.loadImage(getClass(), UITheme.LOGIN_BG_ASSET));
        headerBar = new UITheme.HeaderBarPanel();
        logoLabel = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, UITheme.HEADER_LOGO_HEIGHT);
        scrollContentPanel = new UITheme.ScrollableDarkPanel(440, 0, true, false);
        cardPanel = new UITheme.SolidCard();
        userIdField = new UITheme.DarkTextField("xx-xxxx-xxx", 40);
        passwordField = new UITheme.DarkPasswordField("Enter password", 40);
        loginButton = UITheme.createPrimaryButton("Log In", 340, 42);
        dividerPanel = new UITheme.DividerWithLabel("or");
        registerButton = UITheme.createSecondaryButton("Create New Account", 340, 42);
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
