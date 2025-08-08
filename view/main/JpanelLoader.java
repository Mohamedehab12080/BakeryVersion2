
package bakery.view.main;
import javax.swing.*;
import java.awt.*;

public class JpanelLoader {
    
    public void jPanelLoader(JPanel mainPanel, JPanel setPanel) {
        // Clear the main panel
        mainPanel.removeAll();
        
        // Apply DPI-aware sizing (optional)
        scalePanelForDPI(setPanel);
        
        // Use GroupLayout (or switch to BorderLayout for simplicity)
        GroupLayout layout = new GroupLayout(mainPanel);
        mainPanel.setLayout(layout);
        
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(setPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(setPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        
        // Critical: Refresh the UI
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    
    /**
     * Adjusts panel/font sizes based on system DPI.
     */
    private void scalePanelForDPI(JPanel panel) {
        float dpiScale = getDPIScalingFactor();
        
        // Scale fonts (example)
        Font originalFont = panel.getFont();
        panel.setFont(originalFont.deriveFont(originalFont.getSize2D() * dpiScale));
        
        // Scale fixed-size components (if any)
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                Dimension size = button.getPreferredSize();
                button.setPreferredSize(new Dimension(
                    (int)(size.width * dpiScale), 
                    (int)(size.height * dpiScale)
                ));
            }
        }
    }
    
    /**
     * Returns the system's DPI scaling factor (e.g., 1.25 for 125% scaling).
     */
    private float getDPIScalingFactor() {
        int screenResolution = Toolkit.getDefaultToolkit().getScreenResolution();
        return screenResolution / 96.0f; // 96 DPI is standard (100% scaling)
    }
}