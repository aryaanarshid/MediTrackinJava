package com.mycompany.meditrack.logic;

import com.mycompany.meditrack.model.Medicine;
import com.mycompany.meditrack.model.Reminder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
// EXTRA: LocalDate from java.time is used to parse saved date strings (YYYY-MM-DD) back into date objects.
import java.time.LocalDate;

/**
 * Handles reading and writing medicine and reminder data in text files.
 */
public class FileManager {

    private static final String MEDICINES_FILE = "medicines.txt";
    private static final String REMINDERS_FILE = "reminders.txt";

    /**
     * Loads all valid medicines from medicines.txt into the MedicineManager.
     * Creates an empty file if medicines.txt does not exist yet.
     */
    public void loadMedicines(MedicineManager manager) {
        File file = new File(MEDICINES_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Could not create medicines.txt: " + e.getMessage());
            }
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                // Wrap each line in try-catch so one bad line does not break loading
                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 5) {
                        continue;
                    }
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    // EXTRA: LocalDate.parse turns a "YYYY-MM-DD" string into a LocalDate object.
                    LocalDate expiryDate = LocalDate.parse(parts[2].trim());
                    int threshold = Integer.parseInt(parts[3].trim());
                    String note = parts[4];

                    if (id.isEmpty() || name.isEmpty() || threshold <= 0) {
                        continue;
                    }

                    Medicine medicine = new Medicine(id, name, expiryDate, threshold, note);
                    manager.addLoadedMedicine(medicine);
                } catch (Exception lineError) {
                    System.out.println("Skipped invalid medicine line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading medicines.txt: " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.out.println("Error closing medicines reader: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Saves all medicines from the array into medicines.txt.
     * Returns true if saving succeeded.
     */
    public boolean saveMedicines(Medicine[] medicines, int count) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(MEDICINES_FILE));
            for (int i = 0; i < count; i++) {
                writer.write(medicines[i].toFileLine());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing medicines.txt: " + e.getMessage());
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("Error closing medicines writer: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Loads all valid reminders from reminders.txt into the ReminderManager.
     * Creates an empty file if reminders.txt does not exist yet.
     */
    public void loadReminders(ReminderManager manager) {
        File file = new File(REMINDERS_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Could not create reminders.txt: " + e.getMessage());
            }
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                // Wrap each line in try-catch so one bad line does not break loading
                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 6) {
                        continue;
                    }
                    String id = parts[0].trim();
                    String medIdsText = parts[1].trim();
                    String repeatType = parts[2].trim();
                    String timeOrSlots = parts[3].trim();
                    String daysOfWeek = parts[4].trim();
                    String enabledText = parts[5].trim();

                    if (id.isEmpty() || medIdsText.isEmpty() || timeOrSlots.isEmpty() || daysOfWeek.isEmpty()) {
                        continue;
                    }
                    if (!repeatType.equals("DAILY") && !repeatType.equals("PRESETS") && !repeatType.equals("SPECIFIC_DAYS")) {
                        continue;
                    }
                    if (!enabledText.equals("true") && !enabledText.equals("false")) {
                        continue;
                    }

                    String[] rawIds = medIdsText.split(",");
                    String[] cleanIds = cleanStringArray(rawIds);
                    if (cleanIds.length == 0) {
                        continue;
                    }

                    boolean enabled = enabledText.equals("true");
                    Reminder reminder = new Reminder(id, cleanIds, repeatType, timeOrSlots, daysOfWeek, enabled);
                    manager.addLoadedReminder(reminder);
                } catch (Exception lineError) {
                    System.out.println("Skipped invalid reminder line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading reminders.txt: " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.out.println("Error closing reminders reader: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Saves all reminders from the array into reminders.txt.
     * Returns true if saving succeeded.
     */
    public boolean saveReminders(Reminder[] reminders, int count) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(REMINDERS_FILE));
            for (int i = 0; i < count; i++) {
                writer.write(reminders[i].toFileLine());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing reminders.txt: " + e.getMessage());
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("Error closing reminders writer: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Trims strings and removes empty entries from an array using a simple loop.
     */
    private String[] cleanStringArray(String[] raw) {
        int validCount = 0;
        for (int i = 0; i < raw.length; i++) {
            if (!raw[i].trim().isEmpty()) {
                validCount++;
            }
        }
        String[] result = new String[validCount];
        int index = 0;
        for (int i = 0; i < raw.length; i++) {
            String item = raw[i].trim();
            if (!item.isEmpty()) {
                result[index] = item;
                index++;
            }
        }
        return result;
    }
}
