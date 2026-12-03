package com.crowdfund;

import com.crowdfund.db.DatabaseInitializer;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.ui.LoginFrame;
import com.crowdfund.web.WebApp;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Program entry point for the hybrid application.
 *
 * <p>It starts two front ends that share the same database:</p>
 * <ol>
 *   <li>the <b>Swing desktop GUI</b> (the main window), and</li>
 *   <li>an <b>embedded web server</b> running the servlets, at
 *       http://localhost:8080/</li>
 * </ol>
 */
public class Main {

    public static void main(String[] args) {
        // 1. Prepare the database (creates tables and the default admin if missing).
        try {
            DatabaseInitializer.ensureSchema();
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage() + "\n\nThe window will still open, but database actions may fail.",
                    "Database warning", JOptionPane.WARNING_MESSAGE);
        }

        // 2. Start the background activity logger.
        ActivityLogger.getInstance().start();

        // 3. Start the embedded web server (servlets) on a background thread.
        startWebServer();

        // 4. Show the Swing desktop GUI.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // fall back to the default look and feel
                }
                applyGlobalFont();
                new LoginFrame().setVisible(true);
            }
        });
    }

    /** A consistent, readable font across the Swing screens. */
    private static void applyGlobalFont() {
        java.awt.Font base = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 13);
        String[] keys = {"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "Table.font", "TableHeader.font", "TabbedPane.font", "ComboBox.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "TextArea.font"};
        for (String key : keys) {
            UIManager.put(key, base);
        }
    }

    private static void startWebServer() {
        final int port = Integer.parseInt(System.getProperty("web.port", "8080"));
        Thread web = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    WebApp.start(port);
                    System.out.println("CrowdFund web portal running at http://localhost:" + port + "/");
                } catch (Exception e) {
                    System.err.println("Web server could not start: " + e.getMessage());
                }
            }
        });
        web.setDaemon(true);
        web.setName("web-server");
        web.start();
    }
}
