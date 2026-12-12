package bmitracker.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import bmitracker.logic.BMICalculator;
import bmitracker.logic.DataStore;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Compares a person's latest BMI with the previous one, shows whether
 * health is improving, gives tips, and draws a simple BMI line chart.
 */
public class ProgressPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DataStore store;

    private final JComboBox<Person> profileBox = new JComboBox<>();
    private final JLabel previousLabel = new JLabel("-");
    private final JLabel latestLabel = new JLabel("-");
    private final JTextArea summaryArea = new JTextArea(6, 30);
    private final ChartPanel chart = new ChartPanel();

    private boolean refreshing = false;

    public ProgressPanel(DataStore store) {
        this.store = store;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Profile:"));
        top.add(profileBox);
        profileBox.addActionListener(e -> {
            if (!refreshing) {
                showProgress();
            }
        });
        add(top, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(5, 5));
        JPanel compare = new JPanel(new GridLayout(2, 2, 5, 5));
        compare.setBorder(BorderFactory.createTitledBorder("Latest vs previous"));
        compare.add(new JLabel("Previous record:"));
        compare.add(previousLabel);
        compare.add(new JLabel("Latest record:"));
        compare.add(latestLabel);
        Font big = new Font("SansSerif", Font.BOLD, 14);
        previousLabel.setFont(big);
        latestLabel.setFont(big);

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summaryArea.setBorder(BorderFactory.createTitledBorder("Progress & health tips"));
        summaryArea.setBackground(getBackground());

        left.add(compare, BorderLayout.NORTH);
        left.add(summaryArea, BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(380, 300));

        chart.setBorder(BorderFactory.createTitledBorder("BMI over time"));

        add(left, BorderLayout.WEST);
        add(chart, BorderLayout.CENTER);
    }

    public void refresh() {
        refreshing = true;
        Person selected = (Person) profileBox.getSelectedItem();
        int selectedId = selected == null ? -1 : selected.getId();
        profileBox.removeAllItems();
        for (Person p : store.getPeople()) {
            profileBox.addItem(p);
            if (p.getId() == selectedId) {
                profileBox.setSelectedItem(p);
            }
        }
        refreshing = false;
        showProgress();
    }

    private void showProgress() {
        Person person = (Person) profileBox.getSelectedItem();
        if (person == null) {
            previousLabel.setText("-");
            latestLabel.setText("-");
            summaryArea.setText("Create a profile and calculate BMI to see progress.");
            chart.setRecords(new ArrayList<BMIRecord>());
            return;
        }
        List<BMIRecord> history = BMICalculator.historyOf(person.getId(), store.getRecords());
        BMIRecord latest = history.isEmpty() ? null : history.get(history.size() - 1);
        BMIRecord previous = history.size() < 2 ? null : history.get(history.size() - 2);

        setRecordLabel(previousLabel, previous);
        setRecordLabel(latestLabel, latest);

        StringBuilder sb = new StringBuilder();
        sb.append(BMICalculator.compareProgress(previous, latest, person));
        if (latest != null) {
            sb.append("\n\nTips for \"").append(latest.getCategory()).append("\":\n");
            sb.append(BMICalculator.getHealthTips(latest.getCategory()));
        }
        summaryArea.setText(sb.toString());
        chart.setRecords(history);
    }

    private void setRecordLabel(JLabel label, BMIRecord r) {
        if (r == null) {
            label.setText("-");
            label.setForeground(Color.DARK_GRAY);
        } else {
            label.setText("<html>" + r.getBmi() + " " + r.getCategory() + "<br><small>" + r.getDate() + "</small></html>");
            label.setForeground(MainFrame.colorFor(r.getCategory()));
        }
    }

    /** Very small line chart drawn with Java 2D (no external library needed). */
    private static class ChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private List<BMIRecord> records = new ArrayList<>();

        void setRecords(List<BMIRecord> records) {
            this.records = records;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 50, right = 20, top = 30, bottom = 40;
            top += 10;
            int w = getWidth() - left - right;
            int h = getHeight() - top - bottom;
            if (w <= 0 || h <= 0) {
                return;
            }
            if (records.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("No data yet", left + w / 2 - 30, top + h / 2);
                return;
            }

            double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            for (BMIRecord r : records) {
                min = Math.min(min, r.getBmi());
                max = Math.max(max, r.getBmi());
            }
            min = Math.floor(Math.min(min, 18.5) - 1);
            max = Math.ceil(Math.max(max, 25) + 1);

            // healthy band (adult 18.5 - 25) as a light green background
            g2.setColor(new Color(39, 174, 96, 40));
            int yHigh = yFor(25, min, max, top, h);
            int yLow = yFor(18.5, min, max, top, h);
            g2.fillRect(left, yHigh, w, yLow - yHigh);

            // axes
            g2.setColor(Color.GRAY);
            g2.drawLine(left, top, left, top + h);
            g2.drawLine(left, top + h, left + w, top + h);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                double v = min + (max - min) * i / 4.0;
                int y = yFor(v, min, max, top, h);
                g2.drawString(String.format("%.1f", v), 8, y + 4);
            }

            int n = records.size();
            int prevX = -1, prevY = -1;
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < n; i++) {
                BMIRecord r = records.get(i);
                int x = n == 1 ? left + w / 2 : left + 10 + (w - 20) * i / (n - 1);
                int y = yFor(r.getBmi(), min, max, top, h);
                if (prevX >= 0) {
                    g2.setColor(MainFrame.PRIMARY);
                    g2.drawLine(prevX, prevY, x, y);
                }
                g2.setColor(MainFrame.colorFor(r.getCategory()));
                g2.fillOval(x - 5, y - 5, 10, 10);
                prevX = x;
                prevY = y;
            }
            // first and last date labels
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(records.get(0).getDate().toString(), left, top + h + 18);
            if (n > 1) {
                String last = records.get(n - 1).getDate().toString();
                g2.drawString(last, left + w - g2.getFontMetrics().stringWidth(last), top + h + 18);
            }
            g2.drawString("Green band = adult healthy range (18.5 - 25)", left + 8, top + 14);
        }

        private int yFor(double v, double min, double max, int top, int h) {
            return top + (int) ((max - v) / (max - min) * h);
        }
    }
}
