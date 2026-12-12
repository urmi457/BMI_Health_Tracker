package bmitracker;

import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import bmitracker.logic.DataStore;
import bmitracker.logic.FileManager;
import bmitracker.ui.MainFrame;

/**
 * Starting point of the BMI Health Tracker application.
 * Run this class in Eclipse: Right-click Main.java -> Run As -> Java Application.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            try {
                DataStore store = new DataStore(new FileManager("data"));
                new MainFrame(store).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not open data files: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
