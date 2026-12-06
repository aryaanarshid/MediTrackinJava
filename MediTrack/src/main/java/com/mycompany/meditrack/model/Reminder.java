package com.mycompany.meditrack.model;

/**
 * Represents one dose reminder scheduled by the user.
 */
public class Reminder {

    private String id;
    private String[] medicineIds;
    private String repeatType;
    private String timeOrSlots;
    private String daysOfWeek;
    private boolean enabled;
    // Keeps track of the last minute ("YYYY-MM-DD HH:mm") when this reminder rang,
    // so it does not repeat multiple times during the same minute.
    private String lastTriggeredMinute;

    /**
     * Creates a new Reminder object with all fields.
     */
    public Reminder(String id, String[] medicineIds, String repeatType, String timeOrSlots, String daysOfWeek, boolean enabled) {
        this.id = id;
        this.medicineIds = (medicineIds == null) ? new String[0] : medicineIds;
        this.repeatType = repeatType;
        this.timeOrSlots = timeOrSlots;
        this.daysOfWeek = daysOfWeek;
        this.enabled = enabled;
        this.lastTriggeredMinute = "";
    }

    /**
     * Returns the unique reminder ID (for example, R1).
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique reminder ID.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the array of medicine IDs linked to this reminder.
     */
    public String[] getMedicineIds() {
        return medicineIds;
    }

    /**
     * Sets the array of medicine IDs linked to this reminder.
     */
    public void setMedicineIds(String[] medicineIds) {
        this.medicineIds = (medicineIds == null) ? new String[0] : medicineIds;
    }

    /**
     * Returns all linked medicine IDs joined by commas (for example, "M1,M3").
     */
    public String getMedicineIdsCsv() {
        String result = "";
        for (int i = 0; i < medicineIds.length; i++) {
            if (i > 0) {
                result = result + ",";
            }
            result = result + medicineIds[i];
        }
        return result;
    }

    /**
     * Removes a medicine ID from this reminder's array if it exists.
     * Returns true if the array changed.
     */
    public boolean removeMedicineId(String medId) {
        int count = 0;
        for (int i = 0; i < medicineIds.length; i++) {
            if (!medicineIds[i].equals(medId)) {
                count++;
            }
        }
        if (count == medicineIds.length) {
            return false;
        }
        String[] updated = new String[count];
        int index = 0;
        for (int i = 0; i < medicineIds.length; i++) {
            if (!medicineIds[i].equals(medId)) {
                updated[index] = medicineIds[i];
                index++;
            }
        }
        this.medicineIds = updated;
        return true;
    }

    /**
     * Returns the repeat pattern ("DAILY", "PRESETS", or "SPECIFIC_DAYS").
     */
    public String getRepeatType() {
        return repeatType;
    }

    /**
     * Sets the repeat pattern.
     */
    public void setRepeatType(String repeatType) {
        this.repeatType = repeatType;
    }

    /**
     * Returns the time ("HH:mm") or preset slot names (for example, "MORNING,EVENING").
     */
    public String getTimeOrSlots() {
        return timeOrSlots;
    }

    /**
     * Sets the time or preset slots.
     */
    public void setTimeOrSlots(String timeOrSlots) {
        this.timeOrSlots = timeOrSlots;
    }

    /**
     * Returns "ALL" or comma-separated day codes (for example, "MON,WED,FRI").
     */
    public String getDaysOfWeek() {
        return daysOfWeek;
    }

    /**
     * Sets the days of the week.
     */
    public void setDaysOfWeek(String daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }

    /**
     * Returns true if the reminder is enabled.
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables the reminder.
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Returns the last minute string when this reminder triggered.
     */
    public String getLastTriggeredMinute() {
        return lastTriggeredMinute;
    }

    /**
     * Saves the last minute string when this reminder triggered.
     */
    public void setLastTriggeredMinute(String lastTriggeredMinute) {
        this.lastTriggeredMinute = (lastTriggeredMinute == null) ? "" : lastTriggeredMinute;
    }

    /**
     * Converts this reminder into one pipe-separated line for reminders.txt.
     * Format: id|medicineIds|repeatType|timeOrSlots|daysOfWeek|enabled
     */
    public String toFileLine() {
        return id + "|" + getMedicineIdsCsv() + "|" + repeatType + "|" + timeOrSlots + "|" + daysOfWeek + "|" + enabled;
    }
}
