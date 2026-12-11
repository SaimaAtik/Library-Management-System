package com.library.gui;

import javax.swing.*;
import java.awt.*;

public class LogoutFrame extends JFrame {
    public LogoutFrame(String username) {
        setTitle("Library Management System | Logged Out");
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

        JLabel welcome = new JLabel("<html>See you<br>again soon.</html>");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 31));

        JLabel desc = new JLabel("<html><div style='width:270px'>Your session has ended safely. Sign back in anytime to manage books, students, and borrowing records.</div></html>");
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

        JLabel title = Theme.heading("Logged Out");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        String displayUser = (username == null || username.isBlank()) ? "Administrator" : username;
        JLabel subtitle = new JLabel("<html><div style='width:290px'>You have signed out of <b>" + escapeHtml(displayUser) + "</b>.</div></html>");
        subtitle.setForeground(Theme.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton signInAgain = Theme.button("Sign In Again", Theme.BLUE);
        signInAgain.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JButton exitApp = Theme.button("Exit", Theme.NAVY);
        exitApp.addActionListener(e -> System.exit(0));

        actions.add(signInAgain);
        actions.add(Box.createHorizontalStrut(12));
        actions.add(exitApp);

        form.add(title);
        form.add(Box.createVerticalStrut(10));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(28));
        form.add(actions);

        right.add(form);
        root.add(left);
        root.add(right);
        setContentPane(root);
        getRootPane().setDefaultButton(signInAgain);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}