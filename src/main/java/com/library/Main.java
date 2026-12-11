package com.library;

import com.library.gui.LoginFrame;
import com.library.gui.Theme;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.apply();
            new LoginFrame().setVisible(true);
        });
    }
}