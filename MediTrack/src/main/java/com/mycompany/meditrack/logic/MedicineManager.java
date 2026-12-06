package com.mycompany.meditrack.logic;

import com.mycompany.meditrack.model.Medicine;
// EXTRA: LocalDate from java.time is used to get today's date, parse input dates, and compare expiry dates.
import java.time.LocalDate;

/**
 * Manages the array of medicines, input validation, expiry status, and ID generation.
 */
public class MedicineManager {

    private Medicine[] medicines;
    private int count;
    // Tracks the highest number used in medicine IDs so deleted IDs are never reused.
    private int highestIdNumber;

    /**
     * Creates an empty MedicineManager with an initial array size of 20.
     */
    public MedicineManager() {
        this.medicines = new Medicine[20];
        this.count = 0;
        this.highestIdNumber = 0;
    }

    /**
     * Adds a medicine loaded from file and updates the highest ID number.
     */
    public void addLoadedMedicine(Medicine medicine) {
        if (count == medicines.length) {
            growArray();
        }
        medicines[count] = medicine;
        count++;
        updateHighestIdNumber(medicine.getId());
    }

    /**
     * Creates a new bigger array (double size) and copies elements using a for loop.
     */
    private void growArray() {
        Medicine[] bigger = new Medicine[medicines.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = medicines[i];
        }
        medicines = bigger;
    }

    /**
     * Updates highestIdNumber if the given ID has a larger number (for example, M12 -> 12).
     */
    private void updateHighestIdNumber(String id) {
        if (id != null && id.length() > 1 && (id.charAt(0) == 'M' || id.charAt(0) == 'm')) {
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
     * Generates a new unique medicine ID as (highest existing number + 1).
     */
    public String generateNextId() {
        highestIdNumber++;
        return "M" + highestIdNumber;
    }

    /**
     * Validates all medicine form inputs.
     * Pass ignoreId as null when adding, or the medicine ID being edited when updating.
     * Returns null if everything is valid, or an error message if something is wrong.
     */
    public String validateInput(String name, String dateText, String thresholdText, String note, String ignoreId) {
        String cleanName = (name == null) ? "" : name.trim();
        if (cleanName.length() < 2) {
            return "Medicine name must be at least 2 characters long.";
        }
        if (cleanName.indexOf('|') >= 0) {
            return "Medicine name cannot contain the '|' character.";
        }
        if (!containsLetter(cleanName)) {
            return "Medicine name must contain at least one letter.";
        }

        String cleanDate = (dateText == null) ? "" : dateText.trim();
        if (cleanDate.length() != 10) {
            return "Expiry date must be in YYYY-MM-DD format (for example, 2026-12-31).";
        }
        // EXTRA: LocalDate.parse checks that the date text is a real calendar date in YYYY-MM-DD format.
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(cleanDate);
        } catch (Exception e) {
            return "Invalid expiry date. Please enter a real date in YYYY-MM-DD format.";
        }

        String cleanThreshold = (thresholdText == null) ? "" : thresholdText.trim();
        int threshold;
        try {
            threshold = Integer.parseInt(cleanThreshold);
        } catch (NumberFormatException e) {
            return "Alert threshold must be a whole number (for example, 7 or 10).";
        }
        if (threshold < 1 || threshold > 3650) {
            return "Alert threshold must be between 1 and 3650 days.";
        }

        String cleanNote = (note == null) ? "" : note.trim();
        if (cleanNote.length() > 100) {
            return "Note cannot be longer than 100 characters.";
        }
        if (cleanNote.indexOf('|') >= 0) {
            return "Note cannot contain the '|' character.";
        }

        if (isDuplicate(cleanName, parsedDate, ignoreId)) {
            return "A medicine with the same name and expiry date already exists.";
        }

        return null;
    }

    /**
     * Returns true if the text contains at least one letter (A-Z or a-z).
     */
    private boolean containsLetter(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLetter(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if another medicine already has the same name (ignoring case) and expiry date.
     * Skips the record matching ignoreId when editing an existing medicine.
     */
    public boolean isDuplicate(String name, LocalDate expiryDate, String ignoreId) {
        for (int i = 0; i < count; i++) {
            Medicine existing = medicines[i];
            if (ignoreId != null && existing.getId().equals(ignoreId)) {
                continue;
            }
            if (existing.getName().equalsIgnoreCase(name) && existing.getExpiryDate().equals(expiryDate)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a validated medicine with a newly generated ID and returns it.
     */
    public Medicine addMedicine(String name, LocalDate expiryDate, int thresholdDays, String note) {
        if (count == medicines.length) {
            growArray();
        }
        String newId = generateNextId();
        Medicine medicine = new Medicine(newId, name.trim(), expiryDate, thresholdDays, note.trim());
        medicines[count] = medicine;
        count++;
        return medicine;
    }

    /**
     * Updates an existing medicine by ID. Returns true if the medicine was found and updated.
     */
    public boolean updateMedicine(String id, String name, LocalDate expiryDate, int thresholdDays, String note) {
        Medicine existing = findById(id);
        if (existing == null) {
            return false;
        }
        existing.setName(name.trim());
        existing.setExpiryDate(expiryDate);
        existing.setAlertThresholdDays(thresholdDays);
        existing.setNote(note.trim());
        return true;
    }

    /**
     * Deletes a medicine by ID and shifts remaining items left using a for loop.
     */
    public boolean deleteMedicine(String id) {
        int foundIndex = -1;
        for (int i = 0; i < count; i++) {
            if (medicines[i].getId().equals(id)) {
                foundIndex = i;
                break;
            }
        }
        if (foundIndex == -1) {
            return false;
        }
        for (int i = foundIndex; i < count - 1; i++) {
            medicines[i] = medicines[i + 1];
        }
        medicines[count - 1] = null;
        count--;
        return true;
    }

    /**
     * Finds and returns the medicine with the given ID, or null if not found.
     */
    public Medicine findById(String id) {
        for (int i = 0; i < count; i++) {
            if (medicines[i].getId().equals(id)) {
                return medicines[i];
            }
        }
        return null;
    }

    /**
     * Calculates how many days remain until the medicine expires (negative means already expired).
     */
    public long getDaysLeft(Medicine medicine) {
        // EXTRA: LocalDate.now() gets today's date and toEpochDay() converts dates to day counts for simple subtraction.
        LocalDate today = LocalDate.now();
        return medicine.getExpiryDate().toEpochDay() - today.toEpochDay();
    }

    /**
     * Returns "Expired", "Near Expiry", or "Safe" based on today's date and alert threshold.
     */
    public String getStatus(Medicine medicine) {
        long daysLeft = getDaysLeft(medicine);
        if (daysLeft < 0) {
            return "Expired";
        }
        if (daysLeft <= medicine.getAlertThresholdDays()) {
            return "Near Expiry";
        }
        return "Safe";
    }

    /**
     * Returns the internal array of medicines (valid entries are 0 to getCount() - 1).
     */
    public Medicine[] getInternalArray() {
        return medicines;
    }

    /**
     * Returns the total number of saved medicines.
     */
    public int getCount() {
        return count;
    }

    /**
     * Returns a copy array sized exactly to the number of stored medicines.
     */
    public Medicine[] getAllMedicines() {
        Medicine[] result = new Medicine[count];
        for (int i = 0; i < count; i++) {
            result[i] = medicines[i];
        }
        return result;
    }

    /**
     * Returns medicines matching a status filter ("ALL", "NEAR_EXPIRY", "EXPIRED")
     * and an optional name search text.
     */
    public Medicine[] getFilteredMedicines(String filter, String searchText) {
        String query = (searchText == null) ? "" : searchText.trim().toLowerCase();
        int matchCount = 0;

        for (int i = 0; i < count; i++) {
            if (matchesFilterAndSearch(medicines[i], filter, query)) {
                matchCount++;
            }
        }

        Medicine[] matches = new Medicine[matchCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (matchesFilterAndSearch(medicines[i], filter, query)) {
                matches[index] = medicines[i];
                index++;
            }
        }
        return matches;
    }

    /**
     * Helper method that checks whether one medicine matches the selected filter and search text.
     */
    private boolean matchesFilterAndSearch(Medicine medicine, String filter, String query) {
        if (!query.isEmpty() && !medicine.getName().toLowerCase().contains(query)) {
            return false;
        }
        String status = getStatus(medicine);
        if ("NEAR_EXPIRY".equals(filter)) {
            return "Near Expiry".equals(status);
        }
        if ("EXPIRED".equals(filter)) {
            return "Expired".equals(status);
        }
        return true;
    }

    /**
     * Counts how many medicines currently have the given status ("Safe", "Near Expiry", or "Expired").
     */
    public int countByStatus(String targetStatus) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (getStatus(medicines[i]).equals(targetStatus)) {
                total++;
            }
        }
        return total;
    }

    /**
     * Builds a summary alert message for all Expired and Near Expiry medicines.
     * Returns null if all medicines are Safe.
     */
    public String buildExpiryAlertMessage() {
        String expiredText = "";
        String nearExpiryText = "";

        for (int i = 0; i < count; i++) {
            Medicine med = medicines[i];
            String status = getStatus(med);
            long daysLeft = getDaysLeft(med);

            if ("Expired".equals(status)) {
                expiredText = expiredText + "- " + med.getName() + " (Expired on " + med.getExpiryDate() + ")\n";
            } else if ("Near Expiry".equals(status)) {
                String when = (daysLeft == 0) ? "Expires TODAY" : ("Expires in " + daysLeft + " day(s)");
                nearExpiryText = nearExpiryText + "- " + med.getName() + " (" + when + " - " + med.getExpiryDate() + ")\n";
            }
        }

        if (expiredText.isEmpty() && nearExpiryText.isEmpty()) {
            return null;
        }

        String message = "Medication Expiry Alert:\n\n";
        if (!expiredText.isEmpty()) {
            message = message + "EXPIRED MEDICINES:\n" + expiredText + "\n";
        }
        if (!nearExpiryText.isEmpty()) {
            message = message + "NEAR EXPIRY MEDICINES:\n" + nearExpiryText;
        }
        return message;
    }
}
