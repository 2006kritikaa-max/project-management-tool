package com.pmt.ui;

import com.pmt.dao.UserDAO;
import com.pmt.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Login screen using Java Swing.
 * OOP Concepts: Inheritance (extends JFrame), Encapsulation
 */
public class LoginFrame extends JFrame {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;
    private JLabel         statusLabel;

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("Project Management Tool – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Main Panel ────────────────────────────────────────────────────────
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(30, 40, 60));
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);

        // ── Title ─────────────────────────────────────────────────────────────
        JLabel title = new JLabel("🗂 Project Management Tool", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(100, 200, 255));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 4, 20, 4);
        mainPanel.add(title, gbc);

        // ── Username ──────────────────────────────────────────────────────────
        gbc.gridwidth = 1; gbc.insets = new Insets(6, 4, 6, 4);
        JLabel userLabel = styledLabel("Username:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        mainPanel.add(userLabel, gbc);

        usernameField = styledTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        mainPanel.add(usernameField, gbc);

        // ── Password ──────────────────────────────────────────────────────────
        JLabel passLabel = styledLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        mainPanel.add(passLabel, gbc);

        passwordField = new JPasswordField();
        styleComponent(passwordField);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.7;
        mainPanel.add(passwordField, gbc);

        // ── Login Button ──────────────────────────────────────────────────────
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 122, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 6, 4);
        mainPanel.add(loginButton, gbc);

        // ── Status ────────────────────────────────────────────────────────────
        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(255, 100, 100));
        gbc.gridy = 4; gbc.insets = new Insets(0, 4, 0, 4);
        mainPanel.add(statusLabel, gbc);

        // ── Hint ──────────────────────────────────────────────────────────────
        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(140, 150, 170));
        gbc.gridy = 5;
        mainPanel.add(hint, gbc);

        // ── Actions ───────────────────────────────────────────────────────────
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());

        setVisible(true);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                statusLabel.setForeground(new Color(80, 220, 130));
                statusLabel.setText("Login successful! Welcome, " + user.getFullName());
                dispose();
                SwingUtilities.invokeLater(() -> new MainFrame(user));
            } else {
                statusLabel.setForeground(new Color(255, 100, 100));
                statusLabel.setText("Invalid username or password.");
                passwordField.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Database error: " + ex.getMessage() + "\n\nPlease check your MySQL connection.",
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Style helpers ──────────────────────────────────────────────────────────

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(200, 210, 230));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        styleComponent(f);
        return f;
    }

    private void styleComponent(JComponent c) {
        c.setBackground(new Color(50, 62, 88));
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 140), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        if (c instanceof JTextField) ((JTextField) c).setCaretColor(Color.WHITE);
    }
}
