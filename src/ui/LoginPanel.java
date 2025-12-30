package ui;

import db.UserDAO;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginPanel extends JPanel {
    private MainApp mainApp;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO;

    public LoginPanel(MainApp mainApp) {
        this.mainApp = mainApp;
        this.userDAO = new UserDAO();
        setLayout(new GridBagLayout());

        // Create Glass Panel
        JPanel glassPanel = StyleHelper.createGlassPanel();
        glassPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(StyleHelper.HEADER_FONT);
        titleLabel.setForeground(StyleHelper.TEXT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        glassPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        JLabel userLabel = new JLabel("Username (Email)");
        userLabel.setFont(StyleHelper.NORMAL_FONT);
        userLabel.setForeground(StyleHelper.SECONDARY_TEXT);
        glassPanel.add(userLabel, gbc);

        usernameField = new JTextField(15);
        usernameField.setPreferredSize(new Dimension(280, 45));
        usernameField.setFont(StyleHelper.NORMAL_FONT);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleHelper.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        gbc.gridx = 1;
        glassPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(StyleHelper.NORMAL_FONT);
        passLabel.setForeground(StyleHelper.SECONDARY_TEXT);
        glassPanel.add(passLabel, gbc);

        passwordField = new JPasswordField(15);
        passwordField.setPreferredSize(new Dimension(280, 45));
        passwordField.setFont(StyleHelper.NORMAL_FONT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleHelper.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        gbc.gridx = 1;
        glassPanel.add(passwordField, gbc);

        JButton loginButton = new JButton("Sign In");
        StyleHelper.applymodernStyle(loginButton);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 15, 10);
        glassPanel.add(loginButton, gbc);

        loginButton.addActionListener(this::handleLogin);
        add(glassPanel);
        setBackground(StyleHelper.BG_COLOR);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Clean iOS background (sober)
        g.setColor(StyleHelper.BG_COLOR);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDAO.login(username, password);
        if (user != null) {
            usernameField.setText("");
            passwordField.setText("");
            mainApp.loginSuccess(user);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
