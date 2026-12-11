package com.library.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public final class Theme {
    public static final Color NAVY = new Color(25, 42, 67);
    public static final Color BLUE = new Color(47, 111, 237);
    public static final Color BG = new Color(245, 247, 251);
    public static final Color TEXT = new Color(25, 42, 67);
    public static final Color MUTED = new Color(115, 125, 140);
    public static final Color WHITE = Color.WHITE;

    private Theme() {}

    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextField.arc", 8);
        UIManager.put("Table.selectionBackground", new Color(220, 233, 255));
        UIManager.put("Table.selectionForeground", TEXT);
    }

    public static JButton button(String text, Color color) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = getBackground();
                if (!isEnabled()) {
                    bg = new Color(180, 186, 196);
                } else if (getModel().isPressed()) {
                    bg = bg.darker();
                } else if (getModel().isRollover()) {
                    bg = bg.brighter();
                }

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(readableTextColor(color));
        b.setBackground(color);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(new CompoundBorder(
            new LineBorder(new Color(218, 224, 233)),
            new EmptyBorder(9, 10, 9, 10)
        ));
        return f;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 23));
        l.setForeground(TEXT);
        return l;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 234, 241)),
            new EmptyBorder(18, 18, 18, 18)
        ));
        return p;
    }

    private static Color readableTextColor(Color bg) {
        double luminance = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255.0;
        return luminance > 0.55 ? TEXT : Color.WHITE;
    }
}
