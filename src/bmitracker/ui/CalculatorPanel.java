package bmitracker.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import bmitracker.exception.InvalidInputException;
import bmitracker.logic.BMICalculator;
import bmitracker.logic.DataStore;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Tab where the user chooses a profile, enters weight and height
 * (metric or imperial) and gets the BMI with its category.
 * Every calculation is saved automatically to the history file.
 */
public class CalculatorPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DataStore store;
    private final MainFrame frame;

    private final JComboBox<Person> profileBox = new JComboBox<>();
    // weight unit and height unit are chosen separately (e.g. kg + feet/inches)
    private final JRadioButton kgBtn = new JRadioButton("kg", true);
    private final JRadioButton lbBtn = new JRadioButton("lb");
    private final JRadioButton ftInBtn = new JRadioButton("feet + inches", true);
    private final JRadioButton cmBtn = new JRadioButton("cm");

    private final JLabel weightUnitLabel = new JLabel("kg");
    private final CardLayout heightCards = new CardLayout();
    private final JPanel heightPanel = new JPanel(heightCards);

    private final JTextField weightField = new JTextField(8);
    private final JTextField cmField = new JTextField(8);
    private final JTextField ftField = new JTextField(4);
    private final JTextField inField = new JTextField(4);

    private final JLabel bmiLabel = new JLabel("--", JLabel.CENTER);
    private final JLabel categoryLabel = new JLabel("Enter your details and press Calculate", JLabel.CENTER);
    private final JTextArea tipsArea = new JTextArea(5, 40);

    public CalculatorPanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildResultPanel(), BorderLayout.CENTER);
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Your details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Profile:"), c);
        c.gridx = 1;
        panel.add(profileBox, c);

        // ---- weight row: value + unit (kg or lb) ----
        ButtonGroup weightGroup = new ButtonGroup();
        weightGroup.add(kgBtn);
        weightGroup.add(lbBtn);
        JPanel weightRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        weightRow.add(weightField);
        weightRow.add(weightUnitLabel);
        weightRow.add(new JLabel("     Unit:"));
        weightRow.add(kgBtn);
        weightRow.add(lbBtn);
        kgBtn.addActionListener(e -> weightUnitLabel.setText("kg"));
        lbBtn.addActionListener(e -> weightUnitLabel.setText("lb"));

        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Weight:"), c);
        c.gridx = 1;
        panel.add(weightRow, c);

        // ---- height row: feet + inches OR cm ----
        JPanel ftInPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        ftInPanel.add(ftField);
        ftInPanel.add(new JLabel("ft"));
        ftInPanel.add(inField);
        ftInPanel.add(new JLabel("in"));
        JPanel cmPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cmPanel.add(cmField);
        cmPanel.add(new JLabel("cm"));
        heightPanel.add(ftInPanel, "ftin");
        heightPanel.add(cmPanel, "cm");

        ButtonGroup heightGroup = new ButtonGroup();
        heightGroup.add(ftInBtn);
        heightGroup.add(cmBtn);
        ftInBtn.addActionListener(e -> heightCards.show(heightPanel, "ftin"));
        cmBtn.addActionListener(e -> heightCards.show(heightPanel, "cm"));

        JPanel heightRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        heightRow.add(heightPanel);
        heightRow.add(new JLabel("     Unit:"));
        heightRow.add(ftInBtn);
        heightRow.add(cmBtn);

        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("Height:"), c);
        c.gridx = 1;
        panel.add(heightRow, c);

        JButton calcBtn = new JButton("Calculate & Save");
        calcBtn.setBackground(MainFrame.PRIMARY);
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFocusPainted(false);
        calcBtn.addActionListener(e -> calculate());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> clearInputs());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(calcBtn);
        buttons.add(clearBtn);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        panel.add(buttons, c);

        // pressing Enter in any field calculates
        for (JTextField f : new JTextField[]{weightField, cmField, ftField, inField}) {
            f.addActionListener(e -> calculate());
        }
        return panel;
    }

    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Result"));

        bmiLabel.setFont(new Font("SansSerif", Font.BOLD, 42));
        categoryLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.add(bmiLabel, BorderLayout.CENTER);
        top.add(categoryLabel, BorderLayout.SOUTH);

        tipsArea.setEditable(false);
        tipsArea.setLineWrap(true);
        tipsArea.setWrapStyleWord(true);
        tipsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tipsArea.setBorder(BorderFactory.createTitledBorder("Health tips"));
        tipsArea.setBackground(panel.getBackground());

        panel.add(top, BorderLayout.NORTH);
        panel.add(tipsArea, BorderLayout.CENTER);
        return panel;
    }

    private void calculate() {
        try {
            Person person = (Person) profileBox.getSelectedItem();
            if (person == null) {
                throw new InvalidInputException("Please create a profile in the Profiles tab first.");
            }
            double weightKg;
            double heightCm;
            // weight: kg or lb
            double weight = readNumber(weightField, "Weight");
            weightKg = kgBtn.isSelected() ? weight : BMICalculator.poundsToKg(weight);

            // height: feet + inches or cm
            if (ftInBtn.isSelected()) {
                double inches = inField.getText().trim().isEmpty() ? 0 : readNumber(inField, "Inches");
                heightCm = BMICalculator.feetInchesToCm(readNumber(ftField, "Feet"), inches);
            } else {
                heightCm = readNumber(cmField, "Height");
            }

            BMIRecord record = store.addRecord(person, weightKg, heightCm);

            bmiLabel.setText(String.format("%.2f", record.getBmi()));
            categoryLabel.setText(person.getName() + " is " + record.getCategory()
                    + " (" + person.getType() + " rules)");
            Color color = MainFrame.colorFor(record.getCategory());
            bmiLabel.setForeground(color);
            categoryLabel.setForeground(color);
            tipsArea.setText(BMICalculator.getHealthTips(record.getCategory())
                    + "\n\nSaved to history on " + record.getDate() + ".");
            frame.refreshAll();

        } catch (InvalidInputException ex) {
            frame.showError(ex.getMessage());
        } catch (IOException ex) {
            frame.showError("Could not save the record: " + ex.getMessage());
        }
    }

    /** Reads a number from a text field, throwing our custom exception if invalid. */
    private double readNumber(JTextField field, String name) throws InvalidInputException {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new InvalidInputException(name + " cannot be empty.");
        }
        try {
            double value = Double.parseDouble(text);
            if (value < 0 || Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidInputException(name + " cannot be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(name + " must be a number (you typed \"" + text + "\").");
        }
    }

    private void clearInputs() {
        for (JTextField f : new JTextField[]{weightField, cmField, ftField, inField}) {
            f.setText("");
        }
        bmiLabel.setText("--");
        bmiLabel.setForeground(Color.DARK_GRAY);
        categoryLabel.setText("Enter your details and press Calculate");
        categoryLabel.setForeground(Color.DARK_GRAY);
        tipsArea.setText("");
    }

    /** Reloads the profile list while keeping the current selection. */
    public void refresh() {
        Person selected = (Person) profileBox.getSelectedItem();
        int selectedId = selected == null ? -1 : selected.getId();
        profileBox.removeAllItems();
        for (Person p : store.getPeople()) {
            profileBox.addItem(p);
            if (p.getId() == selectedId) {
                profileBox.setSelectedItem(p);
            }
        }
    }
}
