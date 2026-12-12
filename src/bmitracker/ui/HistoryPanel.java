package bmitracker.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import bmitracker.logic.DataStore;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Shows every saved BMI calculation in a table.
 * - Search box filters by name, date or category.
 * - Click any column header to sort.
 */
public class HistoryPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DataStore store;
    private final MainFrame frame;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Record ID", "Name", "Date", "Weight (kg)", "Height (cm)", "BMI", "Category"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }

        // correct types so numbers and dates sort properly
        @Override
        public Class<?> getColumnClass(int col) {
            switch (col) {
                case 0: return Integer.class;
                case 2: return java.time.LocalDate.class;
                case 3: case 4: case 5: return Double.class;
                default: return String.class;
            }
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField searchField = new JTextField(20);
    private final JLabel countLabel = new JLabel();

    public HistoryPanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (name, date, category):"));
        top.add(searchField);
        JButton deleteBtn = new JButton("Delete selected record");
        deleteBtn.addActionListener(e -> deleteSelected());
        top.add(deleteBtn);
        top.add(countLabel);
        add(top, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setRowHeight(24);
        table.setDefaultRenderer(String.class, new CategoryRenderer());
        table.setDefaultRenderer(java.time.LocalDate.class, new DefaultTableCellRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(new JLabel("Tip: click a column header to sort (e.g. by Date or BMI)."), BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            // search in Name (1), Date (2) and Category (6), ignore upper/lower case
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            String regex = "(?i)" + Pattern.quote(text);
            filters.add(RowFilter.regexFilter(regex, 1));
            filters.add(RowFilter.regexFilter(regex, 2));
            filters.add(RowFilter.regexFilter(regex, 6));
            sorter.setRowFilter(RowFilter.orFilter(filters));
        }
        countLabel.setText("   Showing " + table.getRowCount() + " of " + model.getRowCount() + " records");
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            frame.showError("Select a record in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete record #" + id + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                store.deleteRecord(id);
                frame.refreshAll();
            } catch (IOException e) {
                frame.showError("Could not delete record: " + e.getMessage());
            }
        }
    }

    public void refresh() {
        model.setRowCount(0);
        for (BMIRecord r : store.getRecords()) {
            Person p = store.findPerson(r.getPersonId());
            String name = p == null ? "(deleted)" : p.getName();
            model.addRow(new Object[]{r.getRecordId(), name, r.getDate(),
                    r.getWeightKg(), r.getHeightCm(), r.getBmi(), r.getCategory()});
        }
        applyFilter();
    }

    /** Colours the Category column. */
    private static class CategoryRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            if (!selected) {
                c.setForeground(table.getColumnName(col).equals("Category")
                        ? MainFrame.colorFor(String.valueOf(value))
                        : table.getForeground());
            }
            return c;
        }
    }
}
