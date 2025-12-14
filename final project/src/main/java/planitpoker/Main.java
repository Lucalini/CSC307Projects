package planitpoker;

import planitpoker.ui.MainFrame;

import javax.swing.*;

/**
 * Main entry point for the PlanIT Poker distributed application.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class Main {
    
    /**
     * Main method to start the PlanIT Poker application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Set system properties for better UI experience
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("com.apple.mrj.application.apple.menu.about.name", "PlanIT Poker");
        
        // Set system look and feel
        try {
            // Set to Metal Look and Feel (cross-platform default)
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
            // Continue with default look and feel
        }
        
        // Enable hardware acceleration if available
        System.setProperty("sun.java2d.opengl", "true");
        System.setProperty("sun.java2d.d3d", "true");
        
        // Start the application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Create and show the main application window
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                
                System.out.println("PlanIT Poker application started successfully!");
                
            } catch (Exception e) {
                System.err.println("Failed to start PlanIT Poker application: " + e.getMessage());
                e.printStackTrace();
                
                // Show error dialog and exit
                JOptionPane.showMessageDialog(null,
                    "Failed to start application:\n" + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE);
                
                System.exit(1);
            }
        });
    }
}
