package com.rehabracer;

import javax.swing.SwingUtilities;

/**
 * Entry point for RehabRacer.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }
}