package com.mycompany.meditrack.ui;

import com.mycompany.meditrack.logic.MedicineManager;
import com.mycompany.meditrack.logic.ReminderManager;
import com.mycompany.meditrack.model.Medicine;
import com.mycompany.meditrack.model.Reminder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// EXTRA: LocalDate from java.time is used when validating a quick-added medicine's expiry date.
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
// EXTRA: JTable shows scheduled reminders in rows and columns, and DefaultTableModel stores the table rows.
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Dose Reminders screen for creating, editing, enabling/disabling, and deleting reminders.
 */
public class ReminderPanel extends JPanel {

    private MedicineManager medicineManager;
    private ReminderManager reminderManager;
    private MainFrame mainFrame;

    private JLabel selectedIdLabel;
    private String selectedReminderId;

    // Medicine checkboxes built dynamically from saved medicines
    private JPanel medicineListPanel;
    private JCheckBox[] medicineCheckBoxes;
    private String[] medicineCheckBoxIds;

    private JRadioButton dailyRadio;
    private JRadioButton presetsRadio;
    private JRadioButton specificDaysRadio;

    private JTextField timeField;
    private JCheckBox morningCheck;
    private JCheckBox afternoonCheck;
    private JCheckBox eveningCheck;

    private JCheckBox[] dayCheckBoxes;
    private final String[] dayCodes = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
    private final String[] dayLabels = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private JCheckBox enabledCheck;

    // EXTRA: DefaultTableModel stores the rows and headers for the reminders JTable.
    private DefaultTableModel tableModel;
    // EXTRA: JTable displays all reminders so clicking a row loads it into the form.
    private JTable reminderTable;

    /**
     * Creates the Dose Reminders panel with form controls and the reminders table.
     */
    public ReminderPanel(MedicineManager medicineManager, ReminderManager reminderManager, MainFrame mainFrame) {
        this.medicineManager = medicineManager;
        this.reminderManager = reminderManager;
        this.mainFrame = mainFrame;
        this.selectedReminderId = null;
        this.medicineCheckBoxes = new JCheckBox[0];
        this.medicineCheckBoxIds = new String[0];

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createFormSection(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);

        updateRepeatControlsState();
        refreshData();
    }

    /**
     * Builds the top form containing medicine selection, repeat pattern, time/days, and action buttons.
     */
    private JPanel createFormSection() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(BorderFactory.createTitledBorder("Reminder Details"));

        JPanel mainForm = new JPanel(new GridLayout(1, 2, 12, 8));

        // Left side: Medicine checkboxes + Quick Add button
        JPanel leftPanel = new JPanel(new BorderLayout(6, 6));
        selectedIdLabel = new JLabel("Selected ID: New Reminder (Not Saved Yet)");
        leftPanel.add(selectedIdLabel, BorderLayout.NORTH);

        medicineListPanel = new JPanel();
        medicineListPanel.setLayout(new BoxLayout(medicineListPanel, BoxLayout.Y_AXIS));
        JScrollPane medScroll = new JScrollPane(medicineListPanel);
        medScroll.setPreferredSize(new Dimension(260, 150));
        medScroll.setBorder(BorderFactory.createTitledBorder("Select Medicine(s)"));
        leftPanel.add(medScroll, BorderLayout.CENTER);

        JButton quickAddButton = new JButton("Quick Add Medicine");
        quickAddButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleQuickAddMedicine();
            }
        });
        leftPanel.add(quickAddButton, BorderLayout.SOUTH);

        // Right side: Repeat options, time, presets, day checkboxes, enabled checkbox
        JPanel rightPanel = new JPanel(new GridLayout(5, 1, 4, 4));

        // Row 1: Repeat radio buttons
        JPanel repeatRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        repeatRow.add(new JLabel("Repeat:"));
        dailyRadio = new JRadioButton("Every Day", true);
        presetsRadio = new JRadioButton("Preset Slots");
        specificDaysRadio = new JRadioButton("Specific Days");
        ButtonGroup group = new ButtonGroup();
        group.add(dailyRadio);
        group.add(presetsRadio);
        group.add(specificDaysRadio);

        ActionListener radioListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateRepeatControlsState();
            }
        };
        dailyRadio.addActionListener(radioListener);
        presetsRadio.addActionListener(radioListener);
        specificDaysRadio.addActionListener(radioListener);

        repeatRow.add(dailyRadio);
        repeatRow.add(presetsRadio);
        repeatRow.add(specificDaysRadio);

        // Row 2: Custom time input
        JPanel timeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        timeRow.add(new JLabel("Time (24-hr HH:mm):"));
        timeField = new JTextField("08:00", 8);
        timeRow.add(timeField);

        // Row 3: Preset slots
        JPanel presetsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        presetsRow.add(new JLabel("Presets:"));
        morningCheck = new JCheckBox("Morning (08:00)");
        afternoonCheck = new JCheckBox("Afternoon (14:00)");
        eveningCheck = new JCheckBox("Evening (20:00)");
        presetsRow.add(morningCheck);
        presetsRow.add(afternoonCheck);
        presetsRow.add(eveningCheck);

        // Row 4: Days of week checkboxes
        JPanel daysRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        daysRow.add(new JLabel("Days:"));
        dayCheckBoxes = new JCheckBox[7];
        for (int i = 0; i < 7; i++) {
            dayCheckBoxes[i] = new JCheckBox(dayLabels[i]);
            daysRow.add(dayCheckBoxes[i]);
        }

        // Row 5: Enabled checkbox
        JPanel enabledRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        enabledCheck = new JCheckBox("Reminder Enabled", true);
        enabledRow.add(enabledCheck);

        rightPanel.add(repeatRow);
        rightPanel.add(timeRow);
        rightPanel.add(presetsRow);
        rightPanel.add(daysRow);
        rightPanel.add(enabledRow);

        mainForm.add(leftPanel);
        mainForm.add(rightPanel);

        // Bottom action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Add Reminder");
        JButton updateButton = new JButton("Update Selected");
        JButton toggleButton = new JButton("Enable / Disable");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleAddReminder();
            }
        });
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleUpdateReminder();
            }
        });
        toggleButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleToggleReminder();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleDeleteReminder();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(toggleButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        wrapper.add(mainForm, BorderLayout.CENTER);
        wrapper.add(buttonsPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    /**
     * Builds the reminders JTable inside a scroll pane.
     */
    private JPanel createTableSection() {
        JPanel section = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Medicine(s)", "Repeat Type", "Time / Slots", "Days", "Status"};

        // EXTRA: DefaultTableModel stores reminder rows and disables direct cell editing.
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // EXTRA: JTable displays saved dose reminders so clicking a row loads it for editing.
        reminderTable = new JTable(tableModel);
        reminderTable.setRowHeight(24);
        reminderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reminderTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedRowIntoForm();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(reminderTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Saved Dose Reminders (Click a row to edit)"));
        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    /**
     * Enables or disables time, preset, and day controls based on the chosen repeat radio button.
     */
    private void updateRepeatControlsState() {
        boolean isDaily = dailyRadio.isSelected();
        boolean isPresets = presetsRadio.isSelected();
        boolean isSpecific = specificDaysRadio.isSelected();

        timeField.setEnabled(isDaily || isSpecific);

        morningCheck.setEnabled(isPresets);
        afternoonCheck.setEnabled(isPresets);
        eveningCheck.setEnabled(isPresets);

        for (int i = 0; i < dayCheckBoxes.length; i++) {
            dayCheckBoxes[i].setEnabled(isSpecific);
        }
    }

    /**
     * Opens a dialog allowing the user to add a new medicine directly from the Reminders screen.
     */
    private void handleQuickAddMedicine() {
        JTextField nameField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField thresholdField = new JTextField("7");
        JTextField noteField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.add(new JLabel("Medicine Name:"));
        form.add(nameField);
        form.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Alert Threshold (Days):"));
        form.add(thresholdField);
        form.add(new JLabel("Note (Optional):"));
        form.add(noteField);

        int result = JOptionPane.showConfirmDialog(this, form, "Quick Add Medicine", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String error = medicineManager.validateInput(
                nameField.getText(),
                dateField.getText(),
                thresholdField.getText(),
                noteField.getText(),
                null);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid Medicine Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // EXTRA: LocalDate.parse converts the valid date string into a LocalDate object.
        LocalDate expiryDate = LocalDate.parse(dateField.getText().trim());
        int threshold = Integer.parseInt(thresholdField.getText().trim());

        // EXTRA: LocalDate.now() checks whether the quick-added medicine is already expired.
        if (expiryDate.isBefore(LocalDate.now())) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Warning: This expiry date (" + expiryDate + ") is already in the past.\nSave anyway?",
                    "Already Expired Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Medicine added = medicineManager.addMedicine(nameField.getText(), expiryDate, threshold, noteField.getText());
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();

        // Automatically check the newly created medicine in the reminder form
        checkMedicineIdsInList(new String[]{added.getId()}, true);
    }

    /**
     * Validates inputs, creates a new reminder, and saves files.
     */
    private void handleAddReminder() {
        String[] selectedMedIds = getSelectedMedicineIds();
        String repeatType = getSelectedRepeatType();
        String daysOfWeek = buildDaysOfWeekValue(repeatType);

        String error = reminderManager.validateInput(
                selectedMedIds,
                repeatType,
                timeField.getText(),
                morningCheck.isSelected(),
                afternoonCheck.isSelected(),
                eveningCheck.isSelected(),
                daysOfWeek);

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid Reminder Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String timeOrSlots = buildTimeOrSlotsValue(repeatType);
        Reminder added = reminderManager.addReminder(
                selectedMedIds,
                repeatType,
                timeOrSlots,
                daysOfWeek,
                enabledCheck.isSelected());

        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Reminder added successfully (" + added.getId() + ").", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Validates inputs and updates the currently selected reminder.
     */
    private void handleUpdateReminder() {
        if (selectedReminderId == null) {
            JOptionPane.showMessageDialog(this, "Please click a reminder row in the table first.", "No Reminder Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] selectedMedIds = getSelectedMedicineIds();
        String repeatType = getSelectedRepeatType();
        String daysOfWeek = buildDaysOfWeekValue(repeatType);

        String error = reminderManager.validateInput(
                selectedMedIds,
                repeatType,
                timeField.getText(),
                morningCheck.isSelected(),
                afternoonCheck.isSelected(),
                eveningCheck.isSelected(),
                daysOfWeek);

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid Reminder Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String timeOrSlots = buildTimeOrSlotsValue(repeatType);
        reminderManager.updateReminder(
                selectedReminderId,
                selectedMedIds,
                repeatType,
                timeOrSlots,
                daysOfWeek,
                enabledCheck.isSelected());

        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Reminder updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Toggles the selected reminder between Enabled and Disabled.
     */
    private void handleToggleReminder() {
        if (selectedReminderId == null) {
            JOptionPane.showMessageDialog(this, "Please click a reminder row in the table first.", "No Reminder Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        reminderManager.toggleEnabled(selectedReminderId);
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
    }

    /**
     * Deletes the selected reminder after asking for confirmation.
     */
    private void handleDeleteReminder() {
        if (selectedReminderId == null) {
            JOptionPane.showMessageDialog(this, "Please click a reminder row in the table first.", "No Reminder Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete reminder " + selectedReminderId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        reminderManager.deleteReminder(selectedReminderId);
        mainFrame.saveAllData();
        mainFrame.refreshAllPanels();
        clearForm();
        JOptionPane.showMessageDialog(this, "Reminder deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Returns the array of medicine IDs whose checkboxes are currently ticked.
     */
    private String[] getSelectedMedicineIds() {
        int count = 0;
        for (int i = 0; i < medicineCheckBoxes.length; i++) {
            if (medicineCheckBoxes[i].isSelected()) {
                count++;
            }
        }
        String[] result = new String[count];
        int index = 0;
        for (int i = 0; i < medicineCheckBoxes.length; i++) {
            if (medicineCheckBoxes[i].isSelected()) {
                result[index] = medicineCheckBoxIds[i];
                index++;
            }
        }
        return result;
    }

    /**
     * Returns "DAILY", "PRESETS", or "SPECIFIC_DAYS" based on the selected radio button.
     */
    private String getSelectedRepeatType() {
        if (presetsRadio.isSelected()) {
            return "PRESETS";
        }
        if (specificDaysRadio.isSelected()) {
            return "SPECIFIC_DAYS";
        }
        return "DAILY";
    }

    /**
     * Builds the timeOrSlots string ("HH:mm" or comma-separated preset names).
     */
    private String buildTimeOrSlotsValue(String repeatType) {
        if (!"PRESETS".equals(repeatType)) {
            return timeField.getText().trim();
        }
        String slots = "";
        if (morningCheck.isSelected()) {
            slots = appendCsv(slots, "MORNING");
        }
        if (afternoonCheck.isSelected()) {
            slots = appendCsv(slots, "AFTERNOON");
        }
        if (eveningCheck.isSelected()) {
            slots = appendCsv(slots, "EVENING");
        }
        return slots;
    }

    /**
     * Builds the daysOfWeek string ("ALL" or comma-separated day codes).
     */
    private String buildDaysOfWeekValue(String repeatType) {
        if (!"SPECIFIC_DAYS".equals(repeatType)) {
            return "ALL";
        }
        String days = "";
        for (int i = 0; i < dayCheckBoxes.length; i++) {
            if (dayCheckBoxes[i].isSelected()) {
                days = appendCsv(days, dayCodes[i]);
            }
        }
        return days;
    }

    /**
     * Helper method to join items with commas without leading/trailing commas.
     */
    private String appendCsv(String existing, String item) {
        if (existing.isEmpty()) {
            return item;
        }
        return existing + "," + item;
    }

    /**
     * Loads the clicked reminder row into the form controls.
     */
    private void loadSelectedRowIntoForm() {
        int row = reminderTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        Reminder rem = reminderManager.findById(id);
        if (rem == null) {
            return;
        }

        selectedReminderId = rem.getId();
        selectedIdLabel.setText("Selected ID: " + rem.getId());

        // Select linked medicine checkboxes
        checkMedicineIdsInList(rem.getMedicineIds(), false);

        // Set repeat radio and fields
        String repeatType = rem.getRepeatType();
        morningCheck.setSelected(false);
        afternoonCheck.setSelected(false);
        eveningCheck.setSelected(false);
        for (int i = 0; i < dayCheckBoxes.length; i++) {
            dayCheckBoxes[i].setSelected(false);
        }

        if ("PRESETS".equals(repeatType)) {
            presetsRadio.setSelected(true);
            String[] slots = rem.getTimeOrSlots().split(",");
            for (int i = 0; i < slots.length; i++) {
                String slot = slots[i].trim();
                if ("MORNING".equals(slot)) {
                    morningCheck.setSelected(true);
                } else if ("AFTERNOON".equals(slot)) {
                    afternoonCheck.setSelected(true);
                } else if ("EVENING".equals(slot)) {
                    eveningCheck.setSelected(true);
                }
            }
        } else if ("SPECIFIC_DAYS".equals(repeatType)) {
            specificDaysRadio.setSelected(true);
            timeField.setText(rem.getTimeOrSlots());
            String[] days = rem.getDaysOfWeek().split(",");
            for (int i = 0; i < days.length; i++) {
                String code = days[i].trim();
                for (int d = 0; d < dayCodes.length; d++) {
                    if (dayCodes[d].equals(code)) {
                        dayCheckBoxes[d].setSelected(true);
                    }
                }
            }
        } else {
            dailyRadio.setSelected(true);
            timeField.setText(rem.getTimeOrSlots());
        }

        enabledCheck.setSelected(rem.isEnabled());
        updateRepeatControlsState();
    }

    /**
     * Checks medicine checkboxes matching targetIds. If keepPrevious is true, keeps already checked boxes.
     */
    private void checkMedicineIdsInList(String[] targetIds, boolean keepPrevious) {
        for (int i = 0; i < medicineCheckBoxes.length; i++) {
            boolean shouldSelect = keepPrevious && medicineCheckBoxes[i].isSelected();
            for (int j = 0; j < targetIds.length; j++) {
                if (medicineCheckBoxIds[i].equals(targetIds[j])) {
                    shouldSelect = true;
                    break;
                }
            }
            medicineCheckBoxes[i].setSelected(shouldSelect);
        }
    }

    /**
     * Resets the reminder form to default values.
     */
    public void clearForm() {
        selectedReminderId = null;
        selectedIdLabel.setText("Selected ID: New Reminder (Not Saved Yet)");
        for (int i = 0; i < medicineCheckBoxes.length; i++) {
            medicineCheckBoxes[i].setSelected(false);
        }
        dailyRadio.setSelected(true);
        timeField.setText("08:00");
        morningCheck.setSelected(false);
        afternoonCheck.setSelected(false);
        eveningCheck.setSelected(false);
        for (int i = 0; i < dayCheckBoxes.length; i++) {
            dayCheckBoxes[i].setSelected(false);
        }
        enabledCheck.setSelected(true);
        reminderTable.clearSelection();
        updateRepeatControlsState();
    }

    /**
     * Rebuilds the medicine checkbox list and reloads the reminders table.
     */
    public void refreshData() {
        // Remember currently checked medicine IDs so refreshing does not wipe user's ticks
        String[] previouslyChecked = getSelectedMedicineIds();

        Medicine[] allMeds = medicineManager.getAllMedicines();
        medicineListPanel.removeAll();
        medicineCheckBoxes = new JCheckBox[allMeds.length];
        medicineCheckBoxIds = new String[allMeds.length];

        if (allMeds.length == 0) {
            medicineListPanel.add(new JLabel("No medicines saved yet. Use Quick Add."));
        } else {
            for (int i = 0; i < allMeds.length; i++) {
                Medicine med = allMeds[i];
                JCheckBox box = new JCheckBox(med.getName() + " (" + med.getId() + ")");
                medicineCheckBoxes[i] = box;
                medicineCheckBoxIds[i] = med.getId();
                medicineListPanel.add(box);
            }
            checkMedicineIdsInList(previouslyChecked, false);
        }

        medicineListPanel.revalidate();
        medicineListPanel.repaint();

        // Reload reminders table
        tableModel.setRowCount(0);
        Reminder[] reminders = reminderManager.getAllReminders();
        for (int i = 0; i < reminders.length; i++) {
            Reminder rem = reminders[i];
            Object[] row = {
                rem.getId(),
                reminderManager.getMedicineNamesText(rem, medicineManager),
                rem.getRepeatType(),
                rem.getTimeOrSlots(),
                rem.getDaysOfWeek(),
                rem.isEnabled() ? "Enabled" : "Disabled"
            };
            tableModel.addRow(row);
        }
    }
}
