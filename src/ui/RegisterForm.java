package ui;

import exceptions.DuplicateUserException;
import models.Member;
import services.GymSystemManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.Set;

public class RegisterForm extends JFrame {
    private JPanel RegisterPanel;
    private JPanel headerBar;
    private JLabel logoLabel;
    private JScrollPane contentScrollPane;
    private JPanel scrollContentPanel;
    private JPanel cardPanel;
    private JLabel brandLabel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel userIDLabel;
    private JTextField nameTextField;
    private JLabel emailLabel;
    private JTextField emailTextField;
    private JLabel passwordLabel;
    private JPasswordField passwordTextField;
    private JLabel passwordErrorLabel;
    private JLabel confirmLabel;
    private JPasswordField confirmTextField;
    private JButton registerButton;
    private JButton BackButton;

    private final GymSystemManager manager = GymSystemManager.getInstance();

    public RegisterForm() {
        setContentPane(RegisterPanel);
        UITheme.configureWindow(this, "Hussle Fitness - Gym Membership System (Register)");
        UITheme.styleTransparentScrollPane(contentScrollPane);
        getRootPane().setDefaultButton(registerButton);

        if (passwordErrorLabel != null) {
            passwordErrorLabel.setForeground(UITheme.STATUS_RED_TEXT);
            passwordErrorLabel.setText(" ");
        }

        passwordTextField.getDocument().addDocumentListener(new DocumentListener() {
            private void validatePasswordLive() {
                if (passwordErrorLabel == null) {
                    return;
                }
                int len = passwordTextField.getPassword().length;
                if (len > 0 && len < 8) {
                    passwordErrorLabel.setText("Password should be 8 characters long");
                } else {
                    passwordErrorLabel.setText(" ");
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                validatePasswordLive();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validatePasswordLive();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validatePasswordLive();
            }
        });

        registerButton.addActionListener(e -> handleRegistration());
        BackButton.addActionListener(e -> UITheme.switchFrame(this, new LoginForm()));
    }

    private void createUIComponents() {
        RegisterPanel = new UITheme.BackgroundPanel(UITheme.loadImage(getClass(), UITheme.LOGIN_BG_ASSET));
        headerBar = new UITheme.HeaderBarPanel();
        logoLabel = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, UITheme.HEADER_LOGO_HEIGHT);
        scrollContentPanel = new UITheme.ScrollableDarkPanel(440, 0, true, false);
        cardPanel = new UITheme.SolidCard();
        nameTextField = new UITheme.DarkTextField("Enter full name", 38);
        emailTextField = new UITheme.DarkTextField("you@example.com", 38);
        passwordTextField = new UITheme.DarkPasswordField("Enter password", 38);
        confirmTextField = new UITheme.DarkPasswordField("Confirm password", 38);
        registerButton = UITheme.createPrimaryButton("Create Account", 340, 42);
        BackButton = UITheme.createSecondaryButton("Back", 340, 42);
    }

    private void handleRegistration() {
        String name = nameTextField.getText().trim();
        String email = emailTextField.getText().trim();
        String password = new String(passwordTextField.getPassword());
        String confirmPassword = new String(confirmTextField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            DialogTheme.showMessage(this, "Please fill in all fields.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (name.length() < 2) {
            DialogTheme.showMessage(this, "Name must contain at least 2 characters.", "Invalid Name", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            DialogTheme.showMessage(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String domain = email.substring(email.indexOf('@') + 1).toLowerCase();
        Set<String> allowedDomains = Set.of("gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "icloud.com", "cit.edu");
        if (!allowedDomains.contains(domain)) {
            DialogTheme.showMessage(
                    this,
                    "Please use a supported email handle (e.g., @gmail.com, @yahoo.com, @outlook.com, @hotmail.com, @icloud.com, @cit.edu).",
                    "Invalid Email Domain",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (password.length() < 8) {
            if (passwordErrorLabel != null) {
                passwordErrorLabel.setText("Password should be 8 characters long");
            }
            DialogTheme.showMessage(this, "Password invalid. Password should be 8 characters long", "Invalid Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            DialogTheme.showMessage(this, "Passwords do not match.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            confirmTextField.setText("");
            return;
        }

        try {
            Member newMember = manager.registerMember(name, email, password);
            DialogTheme.showMessage(
                    this,
                    "Registration successful!\n\n"
                            + "Name: " + newMember.getName() + "\n"
                            + "Your Generated User ID: " + newMember.getUserID() + "\n\n"
                            + "Please save this User ID to log in.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
            UITheme.switchFrame(this, new LoginForm());
        } catch (DuplicateUserException | IllegalArgumentException ex) {
            DialogTheme.showMessage(this, ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
