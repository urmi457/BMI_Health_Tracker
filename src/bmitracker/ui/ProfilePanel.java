package bmitracker.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import bmitracker.exception.InvalidInputException;
import bmitracker.logic.DataStore;
import bmitracker.model.Person;

/**
 * Tab to add, edit and delete user profiles (name, age, gender).
 */
public class ProfilePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DataStore store;
    private final MainFrame frame;

    private final JTextField nameField = new JTextField(18);
    private final JTextField ageField = new JTextField(5);
    private final JComboBox<String> genderBox = new JComboBox<>(Person.GENDERS);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Age", "Gender", "Type"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public ProfilePanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        add(buildForm(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("All profiles (click a row to edit)"));
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Profile details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Name:"), c);
        c.gridx = 1; form.add(nameField, c);
        c.gridx = 2; form.add(new JLabel("Age:"), c);
        c.gridx = 3; form.add(ageField, c);
        c.gridx = 4; form.add(new JLabel("Gender:"), c);
        c.gridx = 5; form.add(genderBox, c);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        addBtn.addActionListener(e -> addProfile());
        updateBtn.addActionListener(e -> updateProfile());
        deleteBtn.addActionListener(e -> deleteProfile());
        clearBtn.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        buttons.add(new JLabel("   (Age under 18 = Child rules, 18+ = Adult rules)"));

        c.gridx = 0; c.gridy = 1; c.gridwidth = 6;
        form.add(buttons, c);
        return form;
    }

    private int readAge() throws InvalidInputException {
        try {
            return Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Age must be a whole number.");
        }
    }

    private void addProfile() {
        try {
            Person p = store.addPerson(nameField.getText(), readAge(), (String) genderBox.getSelectedItem());
            frame.refreshAll();
            clearForm();
            frame.showInfo("Profile added: " + p.getName() + " (" + p.getType() + ")");
        } catch (InvalidInputException e) {
            frame.showError(e.getMessage());
        } catch (IOException e) {
            frame.showError("Could not save profile: " + e.getMessage());
        }
    }

    private void updateProfile() {
        Integer id = selectedId();
        if (id == null) {
            frame.showError("Select a profile in the table first.");
            return;
        }
        try {
            store.updatePerson(id, nameField.getText(), readAge(), (String) genderBox.getSelectedItem());
            frame.refreshAll();
            frame.showInfo("Profile updated.");
        } catch (InvalidInputException e) {
            frame.showError(e.getMessage());
        } catch (IOException e) {
            frame.showError("Could not save profile: " + e.getMessage());
        }
    }

    private void deleteProfile() {
        Integer id = selectedId();
        if (id == null) {
            frame.showError("Select a profile in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete this profile and ALL of its BMI records?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            store.deletePerson(id);
            clearForm();
            frame.refreshAll();
        } catch (IOException e) {
            frame.showError("Could not delete profile: " + e.getMessage());
        }
    }

    private Integer selectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = table.convertRowIndexToModel(viewRow);
        return (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        Person p = store.findPerson(id);
        if (p != null) {
            nameField.setText(p.getName());
            ageField.setText(String.valueOf(p.getAge()));
            genderBox.setSelectedItem(p.getGender());
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        table.clearSelection();
    }

    public void refresh() {
        Integer keep = selectedId();
        model.setRowCount(0);
        for (Person p : store.getPeople()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getGender(), p.getType()});
        }
        if (keep != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (keep.equals(model.getValueAt(i, 0))) {
                    int view = table.convertRowIndexToView(i);
                    table.setRowSelectionInterval(view, view);
                }
            }
        }
    }
}
