package com.mycompany.meditrack.ui;

import com.mycompany.meditrack.logic.FileManager;
import com.mycompany.meditrack.logic.MedicineManager;
import com.mycompany.meditrack.logic.ReminderManager;
import com.mycompany.meditrack.model.Reminder;
import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// EXTRA: LocalDate and LocalTime from java.time are used by the timer to check the current day and time.
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
// EXTRA: javax.swing.Timer checks every 15 seconds for due dose reminders without freezing the Swing UI.
import javax.swing.Timer;

/**
 * Main application window holding the three tabs and running the dose reminder timer.
 */
public class MainFrame extends JFrame {

    private FileManager fileManager;
    private MedicineManager medicineManager;
    private ReminderManager reminderManager;

    private DashboardPanel dashboardPanel;
    private MedicinePanel medicinePanel;
    private ReminderPanel reminderPanel;

    // EXTRA: javax.swing.Timer repeats an action on a fixed delay while the window is open.
    private Timer reminderTimer;

    /**
     * Builds the main window, creates the three screens, and starts the reminder timer.
     */
    public MainFrame(FileManager fileManager, MedicineManager medicineManager, ReminderManager reminderManager) {
        this.fileManager = fileManager;
        this.medicineManager = medicineManager;
        this.reminderManager = reminderManager;

        setTitle("MediTrack - Medication Expiry & Dose Reminder System");
        setSize(920, 640);
        setMinimumSize(new java.awt.Dimension(800, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        dashboardPanel = new DashboardPanel(medicineManager, reminderManager, this);
        medicinePanel = new MedicinePanel(medicineManager, reminderManager, this);
        reminderPanel = new ReminderPanel(medicineManager, reminderManager, this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Manage Medicines", medicinePanel);
        tabs.addTab("Dose Reminders", reminderPanel);

        add(tabs, BorderLayout.CENTER);

        startReminderTimer();
    }

    /**
     * Starts a Swing Timer that checks for due reminders every 15 seconds.
     * Note: Reminders show a pop-up with a beep sound and work only while the app is open.
     */
    private void startReminderTimer() {
        // EXTRA: javax.swing.Timer fires every 15,000 milliseconds (15 seconds) on the UI thread.
        reminderTimer = new Timer(15000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkDueReminders();
            }
        });
        reminderTimer.setInitialDelay(1000);
        reminderTimer.start();
    }

    /**
     * Checks whether any enabled reminders match the current day and minute.
     * Plays a beep sound and shows a pop-up alert once per minute for each due reminder.
     */
    private void checkDueReminders() {
        // EXTRA: LocalDate.now() and LocalTime.now() get the current system date and time.
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        String currentMinute = reminderManager.formatHourMinute(now);
        String currentDateMinute = today.toString() + " " + currentMinute;

        Reminder[] dueList = reminderManager.getDueReminders(today, now);
        for (int i = 0; i < dueList.length; i++) {
            Reminder rem = dueList[i];
            // Save the triggered minute before showing the dialog so it never repeats in the same minute
            rem.setLastTriggeredMinute(currentDateMinute);

            String message = reminderManager.buildDueReminderMessage(rem, medicineManager, currentMinute);
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, message, "Dose Reminder", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Checks all medicines and displays an expiry pop-up alert if any are expired or near expiry.
     */
    public void showExpiryAlerts(boolean showMessageWhenAllSafe) {
        String alertMessage = medicineManager.buildExpiryAlertMessage();
        if (alertMessage != null) {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, alertMessage, "Expiry Alert", JOptionPane.WARNING_MESSAGE);
        } else if (showMessageWhenAllSafe) {
            JOptionPane.showMessageDialog(this, "All saved medicines are currently Safe.", "Expiry Check", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Saves both medicines.txt and reminders.txt and warns the user if saving fails.
     */
    public void saveAllData() {
        boolean medSaved = fileManager.saveMedicines(medicineManager.getInternalArray(), medicineManager.getCount());
        boolean remSaved = fileManager.saveReminders(reminderManager.getInternalArray(), reminderManager.getCount());
        if (!medSaved || !remSaved) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save data to file. Please check folder permissions.",
                    "File Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Updates all three screens so every tab always displays the latest data.
     */
    public void refreshAllPanels() {
        dashboardPanel.refreshData();
        medicinePanel.refreshData();
        reminderPanel.refreshData();
    }
}
