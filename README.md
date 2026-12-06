# MediTrack – Medication Expiry and Dose Reminder System

MediTrack is a beginner-friendly Java Swing desktop application built for a Semester 1 Programming Fundamentals project. It helps users track household medicine expiry dates with custom warning thresholds and schedule daily, preset-slot, or specific-day dose reminders with pop-up and sound alerts. All data is saved locally in plain text files (`medicines.txt` and `reminders.txt`) without using any database or external libraries.

> **Note:** Dose reminders work only while the MediTrack application window is open. Due expiry alerts are checked automatically when the application starts.

---

## How to Run in NetBeans

1. Open **Apache NetBeans** (with JDK 8 or newer).
2. Click **File → Open Project...**
3. Select the **`MediTrack`** folder (inside this repository, containing `pom.xml`) and click **Open Project**.
4. Right-click **MediTrack** in the **Projects** panel and select **Clean and Build** (or press `Shift + F11`).
5. Click the green **Run Project** button (or press `F6`).
6. If NetBeans asks for the main class, select `com.mycompany.meditrack.Main`.

---

## Project Structure

```text
MediTrackinJava/
├── .gitignore
├── README.md
├── SPECIFICATIONS.md
└── MediTrack/
    ├── pom.xml
    ├── README.txt
    ├── medicines.txt
    ├── reminders.txt
    └── src/main/java/com/mycompany/meditrack/
        ├── Main.java                  # Starts the app, loads files, checks expiry alerts
        ├── model/
        │   ├── Medicine.java          # Medicine data model (ID, name, expiry date, threshold, note)
        │   └── Reminder.java          # Reminder data model (ID, medicine IDs, repeat, time/days, enabled)
        ├── logic/
        │   ├── FileManager.java       # File handling & try-catch loading/saving for .txt files
        │   ├── MedicineManager.java   # Medicine array, validation, duplicate check & expiry status
        │   └── ReminderManager.java   # Reminder array, validation & due-reminder checking
        └── ui/
            ├── MainFrame.java         # Main window, tabs, 15-second Swing Timer & pop-up/beep alerts
            ├── DashboardPanel.java    # Summary cards, expiry filters & active reminders overview
            ├── MedicinePanel.java     # Add, search, edit & delete medicines screen
            └── ReminderPanel.java     # Create, quick-add, edit, toggle & delete reminders screen
```

---

## Git Branches Summary

| Branch | What It Contains | What Was Done In It |
| :--- | :--- | :--- |
| **`main`** | Complete integrated project (`.gitignore`, `pom.xml`, `DashboardPanel`, `Main`, merged features & docs) | Initialized the repository, added NetBeans `.gitignore` and Maven setup, merged all feature and documentation branches, and connected all screens with `DashboardPanel` and `Main`. |
| **`feature/medicine-management`** | `Medicine.java`, `MedicineManager.java`, `MedicinePanel.java` | Built the `Medicine` model, fixed-size array management with ID non-reuse, input validation, duplicate checking, expiry status calculation (`Safe`, `Near Expiry`, `Expired`), and the Manage Medicines Swing screen. |
| **`feature/dose-reminders`** | `Reminder.java`, `ReminderManager.java`, `ReminderPanel.java`, `MainFrame.java` | Built the `Reminder` model, scheduling rules (`DAILY`, `PRESETS`, `SPECIFIC_DAYS`), Quick Add Medicine dialog, 15-second `javax.swing.Timer` checking, same-minute deduplication, and beep + pop-up alerts. |
| **`feature/file-handling`** | `FileManager.java`, `medicines.txt`, `reminders.txt` | Implemented `FileReader`/`BufferedReader` and `FileWriter`/`BufferedWriter` with `try-catch` error handling, safe skipping of malformed lines, and starter data files. |
| **`docs`** | `README.md`, `SPECIFICATIONS.md`, `MediTrack/README.txt` | Added full software specifications, NetBeans setup instructions, project structure, and branch documentation. |
