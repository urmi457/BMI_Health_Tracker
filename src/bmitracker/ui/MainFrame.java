package bmitracker.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import bmitracker.logic.DataStore;

/**
 * Main window. Holds four tabs: Calculate, Profiles, History, Progress.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final Color PRIMARY = new Color(33, 102, 172);

    private final CalculatorPanel calculatorPanel;
    private final ProfilePanel profilePanel;
    private final HistoryPanel historyPanel;
    private final ProgressPanel progressPanel;

    public MainFrame(DataStore store) {
        super("BMI Health Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setLayout(new BorderLayout());

        JLabel title = new JLabel("BMI Health Tracker", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setOpaque(true);
        title.setBackground(PRIMARY);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        add(title, BorderLayout.NORTH);

        calculatorPanel = new CalculatorPanel(store, this);
        profilePanel = new ProfilePanel(store, this);
        historyPanel = new HistoryPanel(store, this);
        progressPanel = new ProgressPanel(store);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.addTab("Calculate BMI", calculatorPanel);
        tabs.addTab("Profiles", profilePanel);
        tabs.addTab("History", historyPanel);
        tabs.addTab("Progress", progressPanel);
        // refresh the tab when the user opens it
        tabs.addChangeListener(e -> refreshAll());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
        pack();
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    /** Reloads data in every tab after something changes. */
    public void refreshAll() {
        calculatorPanel.refresh();
        profilePanel.refresh();
        historyPanel.refresh();
        progressPanel.refresh();
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Colour used to display each category. */
    public static Color colorFor(String category) {
        if (category == null) {
            return Color.DARK_GRAY;
        }
        switch (category) {
            case "Underweight": return new Color(41, 128, 185);
            case "Normal":      return new Color(39, 174, 96);
            case "Overweight":  return new Color(230, 126, 34);
            case "Obese":       return new Color(192, 57, 43);
            default:            return Color.DARK_GRAY;
        }
    }
}
