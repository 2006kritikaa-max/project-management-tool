package com.pmt;

import com.pmt.ui.LoginFrame;

import javax.swing.*;

/**
 * Application entry point.
 * Launches the Project Management Tool GUI.
 */
public class Main {

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            System.out.println("Starting Project Management Tool...");
            new LoginFrame();
        });
    }
}
