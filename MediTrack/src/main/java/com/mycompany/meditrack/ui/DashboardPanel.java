package com.mycompany.meditrack.ui;

import com.mycompany.meditrack.logic.MedicineManager;
import com.mycompany.meditrack.logic.ReminderManager;
import com.mycompany.meditrack.model.Medicine;
import com.mycompany.meditrack.model.Reminder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
// EXTRA: JTable displays data in rows and columns like a table, and DefaultTableModel stores those rows.
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard screen showing summary counts, medicine expiry status, and active reminders.
 */
public class DashboardPanel extends JPanel {

    private MedicineManager medicineManager;
    private ReminderManager reminderManager;
    private MainFrame mainFrame;

    private JLabel totalMedicinesLabel;
    private JLabel safeCountLabel;
    private JLabel nearExpiryCountLabel;
    private JLabel expiredCountLabel;
    private JLabel activeRemindersLabel;

    private String currentFilter;
    // EXTRA: DefaultTableModel holds the column headers and rows shown inside a JTable.
    private DefaultTableModel medicineTableModel;
    private DefaultTableModel reminderTableModel;

    /**
     * Creates the Dashboard panel with summary cards, filters, and overview tables.
     */
    public DashboardPanel(MedicineManager medicineManager, ReminderManager reminderManager, MainFrame mainFrame) {
        this.medicineManager = medicineManager;
        this.reminderManager = reminderManager;
        this.mainFrame = mainFrame;
        this.currentFilter = "ALL";

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createTopSection(), BorderLayout.NORTH);
        add(createTablesSection(), BorderLayout.CENTER);

        refreshData();
    }

    /**
     * Builds the top notice banner, 5 summary cards, and filter button row.
     */
    private JPanel createTopSection() {
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));

        // Notice bar reminding the user that reminders work only while the app is open
        JPanel noticeBar = new JPanel(new BorderLayout(8, 8));
        noticeBar.setBackground(new Color(235, 243, 252));
        noticeBar.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel noticeLabel = new JLabel("Note: Keep MediTrack open to receive dose reminders.");
        noticeLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        noticeBar.add(noticeLabel, BorderLayout.WEST);

        JButton checkAlertsButton = new JButton("Check Expiry Alerts Now");
        checkAlertsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mainFrame.showExpiryAlerts(true);
            }
        });
        noticeBar.add(checkAlertsButton, BorderLayout.EAST);

        // Summary cards row
        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        totalMedicinesLabel = createSummaryCard(cardsPanel, "Total Medicines", new Color(52, 73, 94));
        safeCountLabel = createSummaryCard(cardsPanel, "Safe", new Color(39, 174, 96));
        nearExpiryCountLabel = createSummaryCard(cardsPanel, "Near Expiry", new Color(211, 84, 0));
        expiredCountLabel = createSummaryCard(cardsPanel, "Expired", new Color(192, 57, 43));
        activeRemindersLabel = createSummaryCard(cardsPanel, "Active Reminders", new Color(41, 128, 185));

        // Filter buttons row
        JPanel filterPanel = new JPanel();
        filterPanel.add(new JLabel("Show Medicines: "));

        JButton allButton = new JButton("All Medicines");
        JButton nearButton = new JButton("Near Expiry");
        JButton expiredButton = new JButton("Expired");

        allButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentFilter = "ALL";
                refreshData();
            }
        });
        nearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentFilter = "NEAR_EXPIRY";
                refreshData();
            }
        });
        expiredButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentFilter = "EXPIRED";
                refreshData();
            }
        });

        filterPanel.add(allButton);
        filterPanel.add(nearButton);
        filterPanel.add(expiredButton);

        topPanel.add(noticeBar, BorderLayout.NORTH);
        topPanel.add(cardsPanel, BorderLayout.CENTER);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        return topPanel;
    }

    /**
     * Helper method to create one colored summary box and return its value label.
     */
    private JLabel createSummaryCard(JPanel parent, String title, Color titleColor) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(titleColor);

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        card.add(titleLabel);
        card.add(valueLabel);
        parent.add(card);
        return valueLabel;
    }

    /**
     * Builds the center area with the Medicines Overview table and Active Reminders table.
     */
    private JPanel createTablesSection() {
        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Medicines Overview table
        String[] medColumns = {"ID", "Name", "Expiry Date", "Threshold (Days)", "Days Left", "Status", "Note"};
        // EXTRA: DefaultTableModel manages rows for the medicines JTable; editing cells directly is disabled.
        medicineTableModel = new DefaultTableModel(medColumns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // EXTRA: JTable shows the list of medicines and their expiry status in columns.
        JTable medicineTable = new JTable(medicineTableModel);
        medicineTable.setRowHeight(24);
        JScrollPane medScroll = new JScrollPane(medicineTable);
        medScroll.setBorder(BorderFactory.createTitledBorder("Medicines Overview"));

        // Active Reminders table
        String[] remColumns = {"ID", "Medicine(s)", "Repeat Type", "Time / Slots", "Days"};
        // EXTRA: DefaultTableModel manages rows for the active reminders JTable.
        reminderTableModel = new DefaultTableModel(remColumns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // EXTRA: JTable shows all currently enabled reminders.
        JTable reminderTable = new JTable(reminderTableModel);
        reminderTable.setRowHeight(24);
        JScrollPane remScroll = new JScrollPane(reminderTable);
        remScroll.setBorder(BorderFactory.createTitledBorder("Active Reminders"));

        tablesPanel.add(medScroll);
        tablesPanel.add(remScroll);
        return tablesPanel;
    }

    /**
     * Reloads summary numbers and both tables from the current data in the managers.
     */
    public void refreshData() {
        totalMedicinesLabel.setText(String.valueOf(medicineManager.getCount()));
        safeCountLabel.setText(String.valueOf(medicineManager.countByStatus("Safe")));
        nearExpiryCountLabel.setText(String.valueOf(medicineManager.countByStatus("Near Expiry")));
        expiredCountLabel.setText(String.valueOf(medicineManager.countByStatus("Expired")));
        activeRemindersLabel.setText(String.valueOf(reminderManager.countActiveReminders()));

        // Reload medicine table
        medicineTableModel.setRowCount(0);
        Medicine[] filtered = medicineManager.getFilteredMedicines(currentFilter, "");
        for (int i = 0; i < filtered.length; i++) {
            Medicine med = filtered[i];
            long daysLeft = medicineManager.getDaysLeft(med);
            String status = medicineManager.getStatus(med);
            Object[] row = {
                med.getId(),
                med.getName(),
                med.getExpiryDate().toString(),
                med.getAlertThresholdDays(),
                daysLeft,
                status,
                med.getNote()
            };
            medicineTableModel.addRow(row);
        }

        // Reload active reminders table
        reminderTableModel.setRowCount(0);
        Reminder[] reminders = reminderManager.getAllReminders();
        for (int i = 0; i < reminders.length; i++) {
            Reminder rem = reminders[i];
            if (rem.isEnabled()) {
                Object[] row = {
                    rem.getId(),
                    reminderManager.getMedicineNamesText(rem, medicineManager),
                    rem.getRepeatType(),
                    rem.getTimeOrSlots(),
                    rem.getDaysOfWeek()
                };
                reminderTableModel.addRow(row);
            }
        }
    }
}
