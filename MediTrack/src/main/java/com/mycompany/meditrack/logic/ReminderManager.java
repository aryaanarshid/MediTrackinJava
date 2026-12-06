package com.mycompany.meditrack.logic;

import com.mycompany.meditrack.model.Medicine;
import com.mycompany.meditrack.model.Reminder;
// EXTRA: LocalDate and LocalTime from java.time are used to validate reminder times and check today's day and time.
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Manages the array of dose reminders, validation, scheduling checks, and ID generation.
 */
public class ReminderManager {

    private Reminder[] reminders;
    private int count;
    // Tracks the highest number used in reminder IDs so deleted IDs are never reused.
    private int highestIdNumber;

    /**
     * Creates an empty ReminderManager with an initial array size of 20.
     */
    public ReminderManager() {
        this.reminders = new Reminder[20];
        this.count = 0;
        this.highestIdNumber = 0;
    }

    /**
     * Adds a reminder loaded from file and updates the highest ID number.
     */
    public void addLoadedReminder(Reminder reminder) {
        if (count == reminders.length) {
            growArray();
        }
        reminders[count] = reminder;
        count++;
        updateHighestIdNumber(reminder.getId());
    }

    /**
     * Creates a new bigger array (double size) and copies elements using a for loop.
     */
    private void growArray() {
        Reminder[] bigger = new Reminder[reminders.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = reminders[i];
        }
        reminders = bigger;
    }

    /**
     * Updates highestIdNumber if the given ID has a larger number (for example, R5 -> 5).
     */
    private void updateHighestIdNumber(String id) {
        if (id != null && id.length() > 1 && (id.charAt(0) == 'R' || id.charAt(0) == 'r')) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > highestIdNumber) {
                    highestIdNumber = num;
                }
            } catch (NumberFormatException e) {
                // Ignore non-numeric ID suffix safely
            }
        }
    }

    /**
     * Generates a new unique reminder ID as (highest existing number + 1).
     */
    public String generateNextId() {
        highestIdNumber++;
        return "R" + highestIdNumber;
    }

    /**
     * Validates all reminder form inputs.
     * Returns null if valid, or an error message if something is wrong.
     */
    public String validateInput(
            String[] medicineIds,
            String repeatType,
            String timeText,
            boolean morning,
            boolean afternoon,
            boolean evening,
            String daysOfWeek) {

        if (medicineIds == null || medicineIds.length == 0) {
            return "Please select at least one medicine for the reminder.";
        }

        if ("DAILY".equals(repeatType) || "SPECIFIC_DAYS".equals(repeatType)) {
            if (!isValidTime(timeText)) {
                return "Please enter a valid 24-hour time in HH:mm format (for example, 08:00 or 21:30).";
            }
        } else if ("PRESETS".equals(repeatType)) {
            if (!morning && !afternoon && !evening) {
                return "Please select at least one preset slot (Morning, Afternoon, or Evening).";
            }
        } else {
            return "Please choose a valid repeat option.";
        }

        if ("SPECIFIC_DAYS".equals(repeatType)) {
            if (daysOfWeek == null || daysOfWeek.trim().isEmpty()) {
                return "Please select at least one day of the week.";
            }
        }

        return null;
    }

    /**
     * Checks whether the given string is a valid HH:mm time.
     */
    public boolean isValidTime(String timeText) {
        String clean = (timeText == null) ? "" : timeText.trim();
        if (clean.length() != 5 || clean.charAt(2) != ':') {
            return false;
        }
        // EXTRA: LocalTime.parse checks that the hours (00-23) and minutes (00-59) are valid.
        try {
            LocalTime.parse(clean);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Adds a new reminder with a newly generated ID and returns it.
     */
    public Reminder addReminder(String[] medicineIds, String repeatType, String timeOrSlots, String daysOfWeek, boolean enabled) {
        if (count == reminders.length) {
            growArray();
        }
        String newId = generateNextId();
        Reminder reminder = new Reminder(newId, medicineIds, repeatType, timeOrSlots, daysOfWeek, enabled);
        reminders[count] = reminder;
        count++;
        return reminder;
    }

    /**
     * Updates an existing reminder by ID. Returns true if found and updated.
     */
    public boolean updateReminder(String id, String[] medicineIds, String repeatType, String timeOrSlots, String daysOfWeek, boolean enabled) {
        Reminder existing = findById(id);
        if (existing == null) {
            return false;
        }
        existing.setMedicineIds(medicineIds);
        existing.setRepeatType(repeatType);
        existing.setTimeOrSlots(timeOrSlots);
        existing.setDaysOfWeek(daysOfWeek);
        existing.setEnabled(enabled);
        // Reset lastTriggeredMinute in case the user edited the schedule time to ring soon
        existing.setLastTriggeredMinute("");
        return true;
    }

    /**
     * Toggles a reminder between enabled and disabled. Returns true if found.
     */
    public boolean toggleEnabled(String id) {
        Reminder existing = findById(id);
        if (existing == null) {
            return false;
        }
        existing.setEnabled(!existing.isEnabled());
        return true;
    }

    /**
     * Deletes a reminder by ID and shifts remaining items left using a for loop.
     */
    public boolean deleteReminder(String id) {
        int foundIndex = -1;
        for (int i = 0; i < count; i++) {
            if (reminders[i].getId().equals(id)) {
                foundIndex = i;
                break;
            }
        }
        if (foundIndex == -1) {
            return false;
        }
        for (int i = foundIndex; i < count - 1; i++) {
            reminders[i] = reminders[i + 1];
        }
        reminders[count - 1] = null;
        count--;
        return true;
    }

    /**
     * Removes a deleted medicine ID from all reminders.
     * If a reminder has no medicines left after removal, that reminder is also deleted.
     */
    public void removeMedicineFromAllReminders(String medId) {
        for (int i = count - 1; i >= 0; i--) {
            Reminder reminder = reminders[i];
            reminder.removeMedicineId(medId);
            if (reminder.getMedicineIds().length == 0) {
                deleteReminder(reminder.getId());
            }
        }
    }

    /**
     * Finds and returns a reminder by ID, or null if not found.
     */
    public Reminder findById(String id) {
        for (int i = 0; i < count; i++) {
            if (reminders[i].getId().equals(id)) {
                return reminders[i];
            }
        }
        return null;
    }

    /**
     * Returns the internal array of reminders (valid entries are 0 to getCount() - 1).
     */
    public Reminder[] getInternalArray() {
        return reminders;
    }

    /**
     * Returns the total number of saved reminders.
     */
    public int getCount() {
        return count;
    }

    /**
     * Returns a copy array sized exactly to the number of stored reminders.
     */
    public Reminder[] getAllReminders() {
        Reminder[] result = new Reminder[count];
        for (int i = 0; i < count; i++) {
            result[i] = reminders[i];
        }
        return result;
    }

    /**
     * Counts how many reminders are currently enabled.
     */
    public int countActiveReminders() {
        int active = 0;
        for (int i = 0; i < count; i++) {
            if (reminders[i].isEnabled()) {
                active++;
            }
        }
        return active;
    }

    /**
     * Returns a readable comma-separated list of medicine names for a reminder.
     */
    public String getMedicineNamesText(Reminder reminder, MedicineManager medicineManager) {
        String[] ids = reminder.getMedicineIds();
        String names = "";
        for (int i = 0; i < ids.length; i++) {
            Medicine med = medicineManager.findById(ids[i]);
            String medName = (med != null) ? med.getName() : ids[i];
            if (i > 0) {
                names = names + ", ";
            }
            names = names + medName;
        }
        return names;
    }

    /**
     * Returns an array of all enabled reminders that match today's day and current HH:mm time
     * and have not already triggered during this minute.
     * Note: Reminders only work while the application is open.
     */
    public Reminder[] getDueReminders(LocalDate today, LocalTime now) {
        String currentMinute = formatHourMinute(now);
        String currentDateMinute = today.toString() + " " + currentMinute;
        String todayCode = getDayCode(today);

        int dueCount = 0;
        for (int i = 0; i < count; i++) {
            if (isReminderDue(reminders[i], todayCode, currentMinute, currentDateMinute)) {
                dueCount++;
            }
        }

        Reminder[] dueList = new Reminder[dueCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (isReminderDue(reminders[i], todayCode, currentMinute, currentDateMinute)) {
                dueList[index] = reminders[i];
                index++;
            }
        }
        return dueList;
    }

    /**
     * Checks whether a single reminder should trigger right now.
     */
    private boolean isReminderDue(Reminder reminder, String todayCode, String currentMinute, String currentDateMinute) {
        if (!reminder.isEnabled()) {
            return false;
        }
        // Do not repeat the same reminder within the same minute
        if (currentDateMinute.equals(reminder.getLastTriggeredMinute())) {
            return false;
        }
        if (!matchesDay(reminder.getDaysOfWeek(), todayCode)) {
            return false;
        }
        return matchesTime(reminder, currentMinute);
    }

    /**
     * Checks if today's 3-letter day code is included in daysOfWeek ("ALL" matches every day).
     */
    private boolean matchesDay(String daysOfWeek, String todayCode) {
        if ("ALL".equals(daysOfWeek)) {
            return true;
        }
        String[] days = daysOfWeek.split(",");
        for (int i = 0; i < days.length; i++) {
            if (days[i].trim().equals(todayCode)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the current HH:mm matches the reminder's scheduled time or preset slots.
     */
    private boolean matchesTime(Reminder reminder, String currentMinute) {
        String repeatType = reminder.getRepeatType();
        String timeOrSlots = reminder.getTimeOrSlots();

        if ("DAILY".equals(repeatType) || "SPECIFIC_DAYS".equals(repeatType)) {
            return currentMinute.equals(timeOrSlots);
        }

        if ("PRESETS".equals(repeatType)) {
            String[] slots = timeOrSlots.split(",");
            for (int i = 0; i < slots.length; i++) {
                String slot = slots[i].trim();
                if ("MORNING".equals(slot) && "08:00".equals(currentMinute)) {
                    return true;
                }
                if ("AFTERNOON".equals(slot) && "14:00".equals(currentMinute)) {
                    return true;
                }
                if ("EVENING".equals(slot) && "20:00".equals(currentMinute)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Formats a LocalTime object as "HH:mm".
     */
    // EXTRA: Uses LocalTime getters to build a two-digit HH:mm time string.
    public String formatHourMinute(LocalTime time) {
        int hour = time.getHour();
        int minute = time.getMinute();
        String hourText = (hour < 10) ? ("0" + hour) : String.valueOf(hour);
        String minuteText = (minute < 10) ? ("0" + minute) : String.valueOf(minute);
        return hourText + ":" + minuteText;
    }

    /**
     * Converts today's day of week into a 3-letter code ("MON" through "SUN").
     */
    private String getDayCode(LocalDate date) {
        // EXTRA: LocalDate.getDayOfWeek() returns today's day of the week without manual calendar math.
        switch (date.getDayOfWeek()) {
            case MONDAY:
                return "MON";
            case TUESDAY:
                return "TUE";
            case WEDNESDAY:
                return "WED";
            case THURSDAY:
                return "THU";
            case FRIDAY:
                return "FRI";
            case SATURDAY:
                return "SAT";
            case SUNDAY:
                return "SUN";
            default:
                return "";
        }
    }

    /**
     * Builds the pop-up message text for a due dose reminder, showing medicine names and notes.
     */
    public String buildDueReminderMessage(Reminder reminder, MedicineManager medicineManager, String timeLabel) {
        String message = "Time to take your medicine!\n";
        message = message + "Scheduled Time: " + timeLabel + "\n\n";

        String[] ids = reminder.getMedicineIds();
        for (int i = 0; i < ids.length; i++) {
            Medicine med = medicineManager.findById(ids[i]);
            if (med != null) {
                message = message + "- " + med.getName();
                if (!med.getNote().isEmpty()) {
                    message = message + " (Note: " + med.getNote() + ")";
                }
                message = message + "\n";
            }
        }
        return message;
    }
}
