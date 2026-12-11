package com.library.gui;

import com.library.dao.DashboardDAO;
import com.library.dao.IssueDAO;
import java.awt.*;
import javax.swing.*;

public class DashboardFrame extends JFrame {
    private final String username;
    private final JPanel content = new JPanel(new BorderLayout());

    public DashboardFrame(String username) {
        this.username = username;
        setTitle("Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1250, 780);
        setLocationRelativeTo(null);
        buildLayout();
        showDashboard();
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JLabel brand = new JLabel("▣  LIBRARY");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 21));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(38));
        addNav(sidebar, "▦   Dashboard", this::showDashboard);
        addNav(sidebar, "▤   Manage Books", () -> content(new BookPanel()));
        addNav(sidebar, "♙   Manage Students", () -> content(new StudentPanel()));
        addNav(sidebar, "↗   Issue Books", () -> content(new IssuePanel()));
        addNav(sidebar, "↙   Return Books", () -> content(new ReturnPanel()));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(14, 25, 14, 25));

        JLabel page = new JLabel("Library Management System");
        page.setFont(new Font("Segoe UI", Font.BOLD, 17));
        page.setForeground(Theme.TEXT);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightTop.setOpaque(false);

        JLabel user = new JLabel("Administrator  •  " + username);
        user.setForeground(Theme.MUTED);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton logoutBtn = Theme.button("Logout", Theme.NAVY);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        logoutBtn.addActionListener(e -> logout());

        rightTop.add(user);
        rightTop.add(logoutBtn);

        top.add(page, BorderLayout.WEST);
        top.add(rightTop, BorderLayout.EAST);

        content.setBackground(Theme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        root.add(sidebar, BorderLayout.WEST);
        JPanel center = new JPanel(new BorderLayout());
        center.add(top, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addNav(JPanel side, String text, Runnable action) {
        JButton b = new JButton(text);

        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(195, 46));
        b.setPreferredSize(new Dimension(195, 46));

        b.setForeground(Color.WHITE);
        b.setBackground(Theme.NAVY);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));

        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);

        b.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(47, 111, 180));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(Theme.NAVY);
            }
        });

        b.addActionListener(e -> action.run());

        side.add(b);
        side.add(Box.createVerticalStrut(7));
    }

    private void content(JPanel panel) {
        content.removeAll();
        content.add(panel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void showDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setOpaque(false);

        JPanel intro = new JPanel(new BorderLayout());
        intro.setOpaque(false);
        intro.add(Theme.heading("Dashboard"), BorderLayout.NORTH);

        JLabel sub = new JLabel("Here's what's happening in your library today.");
        sub.setForeground(Theme.MUTED);
        intro.add(sub, BorderLayout.SOUTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);

        try {
            DashboardDAO dao = new DashboardDAO();
            cards.add(statCard("Total book titles", dao.count("books", null), "▤"));
            cards.add(statCard("Available copies", dao.totalAvailableCopies(), "✓"));
            cards.add(statCard("Registered students", dao.count("students", null), "♙"));
            cards.add(statCard("Currently issued", new IssueDAO().countActive(), "↗"));
        } catch (Exception ex) {
            cards.add(statCard("Database", "Offline", "!"));
        }

        JPanel lower = Theme.card();
        lower.setLayout(new BoxLayout(lower, BoxLayout.Y_AXIS));

        JLabel quick = Theme.heading("Quick actions");
        quick.setFont(new Font("Segoe UI", Font.BOLD, 18));

        lower.add(quick);
        lower.add(Box.createVerticalStrut(16));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);

        JButton books = Theme.button("+ Add / Manage Books", Theme.BLUE);
        JButton students = Theme.button("+ Register Student", new Color(28, 151, 116));
        JButton issue = Theme.button("Issue a Book", new Color(119, 91, 190));

        books.addActionListener(e -> content(new BookPanel()));
        students.addActionListener(e -> content(new StudentPanel()));
        issue.addActionListener(e -> content(new IssuePanel()));

        actions.add(books);
        actions.add(students);
        actions.add(issue);
        lower.add(actions);

        page.add(intro, BorderLayout.NORTH);
        page.add(cards, BorderLayout.CENTER);
        page.add(lower, BorderLayout.SOUTH);
        content(page);
    }

    private JPanel statCard(String label, Object value, String symbol) {
        JPanel p = Theme.card();

        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(220, 165));
        p.setMaximumSize(new Dimension(300, 180));

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 25));
        icon.setForeground(Theme.BLUE);

        JLabel number = new JLabel(String.valueOf(value));
        number.setFont(new Font("Segoe UI", Font.BOLD, 32));
        number.setForeground(Theme.NAVY);

        JLabel caption = new JLabel(label);
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        caption.setForeground(Theme.TEXT);

        p.add(icon);
        p.add(Box.createVerticalStrut(15));
        p.add(number);
        p.add(Box.createVerticalStrut(8));
        p.add(caption);

        return p;
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            new LogoutFrame(username).setVisible(true);
        }
    }
}