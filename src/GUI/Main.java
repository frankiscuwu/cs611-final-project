package GUI;
import BookingSystem.BookingSystem;

import javax.swing.*;

/** Launches the app; pass a number to open that many windows. */
public class Main {
    /**
     * Pass a number to open that many windows, e.g. "2" to simulate two
     * people booking at once. They share one BookingSystem, so a seat booked
     * in one window is taken in the other too.
     */
    public static void main(String[] args) {
        int windows = args.length > 0 ? Math.max(1, Integer.parseInt(args[0])) : 1;
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                BookingSystem system = new BookingSystem();
                for (int i = 0; i < windows; i++) {
                    MainFrame mainFrame = new MainFrame(system);
                    if (windows > 1) {
                        mainFrame.setTitle(mainFrame.getTitle() + " - User " + (i + 1));
                        mainFrame.setLocation(mainFrame.getX() + i * 40, mainFrame.getY() + i * 40);
                    }
                    mainFrame.showAndSignIn(); // sign-in popup in front of each window
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to load data: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}
