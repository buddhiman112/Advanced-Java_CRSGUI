package crs.gui;

import crs.util.UIHelper;

import javax.swing.SwingUtilities;

public class CRSGUI {

    /**
     * Application entry point.
     * Sets the Look and Feel, then opens the Login window on the Event Dispatch Thread.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Apply system Look and Feel for native OS appearance
        UIHelper.setLookAndFeel();

        // Launch on the Swing Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
