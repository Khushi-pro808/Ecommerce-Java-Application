package ecommerceapp.ui;

import ecommerceapp.data.UserStore;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("JavaShop - Login");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("JavaShop E-Commerce", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(31, 78, 121));

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        add(title, gc);

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1;
        add(new JLabel("Username:"), gc);

        gc.gridx = 1;
        add(usernameField, gc);

        gc.gridx = 0; gc.gridy = 2;
        add(new JLabel("Password:"), gc);

        gc.gridx = 1;
        add(passwordField, gc);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        gc.gridx = 0; gc.gridy = 3;
        add(loginButton, gc);

        gc.gridx = 1;
        add(registerButton, gc);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter both username and password.",
                    "Missing Details", JOptionPane.WARNING_MESSAGE);
            usernameField.requestFocusInWindow();
            return;
        }

        if (UserStore.isValidUser(username, password)) {
            String role = UserStore.getRole(username);
            new ProductFrame(username, role).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void register() {
        JTextField newUsername = new JTextField(15);
        JPasswordField newPassword = new JPasswordField(15);
        JPasswordField confirmPassword = new JPasswordField(15);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Username:"));
        panel.add(newUsername);
        panel.add(new JLabel("Password:"));
        panel.add(newPassword);
        panel.add(new JLabel("Confirm:"));
        panel.add(confirmPassword);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Create Account", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String username = newUsername.getText().trim();
        String password = new String(newPassword.getPassword());
        String confirmation = new String(confirmPassword.getPassword());

        if (!password.equals(confirmation)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String error = UserStore.register(username, password);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Registration Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        usernameField.setText(username);
        passwordField.setText("");
        JOptionPane.showMessageDialog(this,
                "Account created. You can now log in.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
        passwordField.requestFocusInWindow();
    }
}
