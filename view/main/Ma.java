
package bakery.view.main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author BOBO
 */
public class Ma {

    public static void main(String[] args) {
    // Enable DPI scaling awareness (Windows)
    System.setProperty("sun.java2d.uiScale", "1.0"); // Disables automatic scaling
    System.setProperty("sun.java2d.dpiaware", "true"); // Makes Java aware of DPI scaling

    // Alternatively, enforce a specific scaling factor (e.g., 100%)
    // System.setProperty("sun.java2d.uiScale", "100%");

    // Set the look and feel to system default (optional)
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }

    // Start your Swing application
        SwingUtilities.invokeLater(() -> {
        Homes frame = new Homes();
        frame.setVisible(true);
    });
}
}
