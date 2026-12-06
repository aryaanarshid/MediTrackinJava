package com.mycompany.meditrack;

import com.mycompany.meditrack.logic.FileManager;
import com.mycompany.meditrack.logic.MedicineManager;
import com.mycompany.meditrack.logic.ReminderManager;
import com.mycompany.meditrack.ui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point of the MediTrack application.
 */
public class Main {

    /**
     * Loads saved data from files and starts the Swing desktop window.
     */
    public static void main(String[] args) {
        final FileManager fileManager = new FileManager();
        final MedicineManager medicineManager = new MedicineManager();
        final ReminderManager reminderManager = new ReminderManager();

        // Load saved medicines and reminders when the application starts
        
        fileManager.loadMedicines(medicineManager);
        fileManager.loadReminders(reminderManager);

        // Start the Swing user interface safely on the Event Dispatch Thread
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                MainFrame frame = new MainFrame(fileManager, medicineManager, reminderManager);
                frame.setVisible(true);
                
                // Show due expiry alerts right after the window opens
                
                frame.showExpiryAlerts(false);
            }
        });
    }
}
