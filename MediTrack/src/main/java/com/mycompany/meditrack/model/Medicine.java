package com.mycompany.meditrack.model;

// EXTRA: LocalDate from java.time is used to store calendar dates (YYYY-MM-DD) safely without manual date math.
import java.time.LocalDate;

/**
 * Represents one medicine record stored by the user.
 */
public class Medicine {

    private String id;
    private String name;
    // EXTRA: LocalDate stores the expiry date cleanly so we can compare dates and count remaining days.
    private LocalDate expiryDate;
    private int alertThresholdDays;
    private String note;

    /**
     * Creates a new Medicine object with all required fields.
     */
    public Medicine(String id, String name, LocalDate expiryDate, int alertThresholdDays, String note) {
        this.id = id;
        this.name = name;
        this.expiryDate = expiryDate;
        this.alertThresholdDays = alertThresholdDays;
        // Keep note as an empty string instead of null so file saving is safe
        this.note = (note == null) ? "" : note;
    }

    /**
     * Returns the unique medicine ID (for example, M1).
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique medicine ID.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the medicine name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the medicine name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the expiry date of the medicine.
     */
    // EXTRA: Returns a LocalDate object representing the expiry date.
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the expiry date of the medicine.
     */
    // EXTRA: Accepts a LocalDate object for the expiry date.
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Returns how many days before expiry the user wants an alert.
     */
    public int getAlertThresholdDays() {
        return alertThresholdDays;
    }

    /**
     * Sets the expiry alert threshold in days.
     */
    public void setAlertThresholdDays(int alertThresholdDays) {
        this.alertThresholdDays = alertThresholdDays;
    }

    /**
     * Returns the optional medicine note.
     */
    public String getNote() {
        return note;
    }

    /**
     * Sets the optional medicine note.
     */
    public void setNote(String note) {
        this.note = (note == null) ? "" : note;
    }

    /**
     * Converts this medicine into one pipe-separated line for medicines.txt.
     * Format: id|name|expiryDate|alertThresholdDays|note
     */
    public String toFileLine() {
        return id + "|" + name + "|" + expiryDate.toString() + "|" + alertThresholdDays + "|" + note;
    }
}
