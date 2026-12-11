package com.library.gui;

import com.library.dao.AuthDAO;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField username = Theme.field(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginFrame() {
        setTitle("Library Management System | Admin Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        JPanel left = new JPanel();
        left.setBackground(Theme.NAVY);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(70, 48, 50, 48));
        JLabel logo = new JLabel("▣  LIBRARY");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel welcome = new JLabel("<html>Knowledge is<br>within your reach.</html>");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 31));
        JLabel desc = new JLabel("<html><div style='width:270px'>Manage books, students and borrowing records from one simple desktop application.</div></html>");
        desc.setForeground(new Color(205, 216, 232));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        left.add(logo);
        left.add(Box.createVerticalStrut(95));
        left.add(welcome);
        left.add(Box.createVerticalStrut(18));
        left.add(desc);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.WHITE);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Admin Login");
        JLabel subtitle = new JLabel("Sign in to continue to your dashboard");
        subtitle.setForeground(Theme.MUTED);
        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(34));
        form.add(Theme.label("Username"));
        form.add(Box.createVerticalStrut(7));
        form.add(username);
        form.add(Box.createVerticalStrut(18));
        form.add(Theme.label("Password"));
        form.add(Box.createVerticalStrut(7));
        form.add(password);
        form.add(Box.createVerticalStrut(25));
        JButton login = Theme.button("Sign In", Theme.BLUE);
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        login.addActionListener(e -> authenticate());
        form.add(login);

        right.add(form);
        root.add(left);
        root.add(right);
        setContentPane(root);
        getRootPane().setDefaultButton(login);
    }

    private void authenticate() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both username and password.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (new AuthDAO().login(user, pass)) {
                dispose();
                new DashboardFrame(user).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not connect to the database.\n" + ex.getMessage(),
                "Database connection error", JOptionPane.ERROR_MESSAGE);
        }
    }
}