package com.mycompany.meditrack.ui;

import com.mycompany.meditrack.logic.MedicineManager;
import com.mycompany.meditrack.logic.ReminderManager;
import com.mycompany.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// EXTRA: LocalDate from java.time is used to parse the typed expiry date and check if it is in the past.
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
// EXTRA: JTable shows medicine records in rows and columns, and DefaultTableModel stores the table data.
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Manage Medicines screen for adding, editing, searching, and deleting medicines.
 */
public class MedicinePanel extends JPanel {

    private MedicineManager medicineManager;
    private ReminderManager reminderManager;
    private MainFrame mainFrame;

    private JTextField nameField;
    private JTextField expiryDateField;
    private JTextField thresholdField;
    private JTextField noteField;
    private JTextField searchField;

    private JLabel selectedIdLabel;
    private String selectedMedicineId;

    // EXTRA: DefaultTableModel holds the rows and column titles for the medicines JTable.
    private DefaultTableModel tableModel;
    // EXTRA: JTable displays all medicines in a scrollable grid so the user can click a row to edit or delete.
    private JTable medicineTable;

    /**
     * Creates the Manage Medicines panel with form inputs, buttons, search bar, and table.
     */
    public MedicinePanel(MedicineManager medicineManager, ReminderManager reminderManager, MainFrame mainFrame) {
        this.medicineManager = medicineManager;
        this.reminderManager = reminderManager;
        this.mainFrame = mainFrame;
        this.selectedMedicineId = null;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createFormSection(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);

        refreshData();
    }

    /**
     * Builds the top form panel with text fields and action buttons.
     */
    private JPanel createFormSection() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(BorderFactory.createTitledBorder("Medicine Details"));

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 2, 8, 6));

        selectedIdLabel = new JLabel("New Medicine (Not Saved Yet)");
        nameField = new JTextField();
        expiryDateField = new JTextField();
        thresholdField = new JTextField("7");
        noteField = new JTextField();

        fieldsPanel.add(new JLabel("Selected ID:"));
        fieldsPanel.add(selectedIdLabel);
        fieldsPanel.add(new JLabel("Medicine Name (required):"));
        fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        fieldsPanel.add(expiryDateField);
        fieldsPanel.add(new JLabel("Alert Threshold (Days):"));
        fieldsPanel.add(thresholdField);
        fieldsPanel.add(new JLabel("Note (Optional, max 100 chars):"));
        fieldsPanel.add(noteField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Add Medicine");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleAddMedicine();
            }
        });
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleUpdateMedicine();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleDeleteMedicine();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        wrapper.add(fieldsPanel, BorderLayout.CENTER);
        wrapper.add(buttonsPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    /**
     * Builds the search bar and medicines table.
     */
    private JPanel createTableSection() {
        JPanel section = new JPanel(new BorderLayout(6, 6));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("Search by Name:"));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshData();
            }
        });
        showAllButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                refreshData();
            }
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        String[] columns = {"ID", "Name", "Expiry Date", "Threshold (Days)", "Status", "Note"};
        // EXTRA: DefaultTableModel holds rows for the medicines JTable and stops users from editing cells directly.
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // EXTRA: JTable displays the list of medicines so clicking a row loads it into the form.
        medicineTable = new JTable(tableModel);
        medicineTable.setRowHeight(24);
        medicineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        medicineTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedRowIntoForm();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(medicineTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Saved Medicines (Click a row to edit or delete)"));

        section.add(searchPanel, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    /**
     * Validates inputs, checks for expired date warning, adds the medicine, and saves files.
     */
    private void handleAddMedicine() {
        String name = nameField.getText();
        String dateText = expiryDateField.getText();
        String thresholdText = thresholdField.getText();
        String note = noteField.getText();

        String error = medicineManager.validateInput(name, dateText, thresholdText, note, null);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // EXTRA: LocalDate.parse converts the valid YYYY-MM-DD text into a LocalDate object.
        LocalDate expiryDate = LocalDate.parse(dateText.trim());
        int threshold = Integer.parseInt(thresholdText.trim());

        if (!confirmIfAlreadyExpired(expiryDate)) {
            return;
        }

        Medicine added = medicineManager.addMedicine(name, expiryDate, threshold, note);
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Medicine added successfully (" + added.getId() + ").", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Validates inputs (ignoring the currently edited medicine during duplicate check) and updates it.
     */
    private void handleUpdateMedicine() {
        if (selectedMedicineId == null) {
            JOptionPane.showMessageDialog(this, "Please click a medicine row in the table first.", "No Medicine Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText();
        String dateText = expiryDateField.getText();
        String thresholdText = thresholdField.getText();
        String note = noteField.getText();

        // Pass selectedMedicineId so duplicate check ignores the medicine being updated
        String error = medicineManager.validateInput(name, dateText, thresholdText, note, selectedMedicineId);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // EXTRA: LocalDate.parse converts the updated YYYY-MM-DD text into a LocalDate object.
        LocalDate expiryDate = LocalDate.parse(dateText.trim());
        int threshold = Integer.parseInt(thresholdText.trim());

        if (!confirmIfAlreadyExpired(expiryDate)) {
            return;
        }

        medicineManager.updateMedicine(selectedMedicineId, name, expiryDate, threshold, note);
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Medicine updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Deletes the selected medicine and cleans up any reminders that reference it.
     */
    private void handleDeleteMedicine() {
        if (selectedMedicineId == null) {
            JOptionPane.showMessageDialog(this, "Please click a medicine row in the table first.", "No Medicine Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete medicine " + selectedMedicineId + "?\nIt will also be removed from any linked dose reminders.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        medicineManager.deleteMedicine(selectedMedicineId);
        reminderManager.removeMedicineFromAllReminders(selectedMedicineId);
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Medicine deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Warns the user if the entered expiry date is already before today.
     * Returns true if the user wants to continue saving.
     */
    private boolean confirmIfAlreadyExpired(LocalDate expiryDate) {
        // EXTRA: LocalDate.now() gets today's date to check if the medicine is already expired.
        if (expiryDate.isBefore(LocalDate.now())) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Warning: This expiry date (" + expiryDate + ") is already in the past.\nDo you still want to save this medicine?",
                    "Already Expired Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            return choice == JOptionPane.YES_OPTION;
        }
        return true;
    }

    /**
     * Loads the clicked table row's medicine values into the form fields.
     */
    private void loadSelectedRowIntoForm() {
        int row = medicineTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        Medicine med = medicineManager.findById(id);
        if (med != null) {
            selectedMedicineId = med.getId();
            selectedIdLabel.setText(med.getId());
            nameField.setText(med.getName());
            expiryDateField.setText(med.getExpiryDate().toString());
            thresholdField.setText(String.valueOf(med.getAlertThresholdDays()));
            noteField.setText(med.getNote());
        }
    }

    /**
     * Resets all form fields and clears the current table selection.
     */
    public void clearForm() {
        selectedMedicineId = null;
        selectedIdLabel.setText("New Medicine (Not Saved Yet)");
        nameField.setText("");
        expiryDateField.setText("");
        thresholdField.setText("7");
        noteField.setText("");
        medicineTable.clearSelection();
    }

    /**
     * Reloads the medicines table using the current search text.
     */
    public void refreshData() {
        tableModel.setRowCount(0);
        String query = (searchField == null) ? "" : searchField.getText();
        Medicine[] list = medicineManager.getFilteredMedicines("ALL", query);
        for (int i = 0; i < list.length; i++) {
            Medicine med = list[i];
            Object[] row = {
                med.getId(),
                med.getName(),
                med.getExpiryDate().toString(),
                med.getAlertThresholdDays(),
                medicineManager.getStatus(med),
                med.getNote()
            };
            tableModel.addRow(row);
        }
    }
}
