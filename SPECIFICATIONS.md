# MediTrack – Software Specifications

## 1. Project Overview

MediTrack is a beginner-friendly Java Swing desktop application built for personal home medication management. It helps users track medicine expiry dates with customizable warning alerts and schedule daily or weekly dose reminders with pop-up and sound notifications. All data is stored locally in simple text files (`medicines.txt` and `reminders.txt`) so records stay saved when the app is closed.

---

## 2. What WILL Be Included

### 2.1 Feature 1: Medication Expiry Management

#### Medicine Fields and Validations
| Field | Description | Validation Rules |
| :--- | :--- | :--- |
| **Medicine ID** | Auto-generated unique ID (e.g., `M1`, `M2`) | Generated automatically by the system; never edited by the user. |
| **Medicine Name** | Name of the medicine | Required; minimum 2 characters; cannot be blank/spaces only; must contain at least one letter (no special-character-only or number-only names); cannot contain `\|` (file separator). |
| **Expiry Date** | Date printed on the medicine | Required; must match `YYYY-MM-DD` format and be a real calendar date. If the date is already in the past, show a confirmation warning before saving. |
| **Alert Threshold (Days)** | Days before expiry to warn the user | Required; must be a positive whole number (`1` to `3650`). |
| **Note** | Optional info (dosage, storage, purpose) | Optional; maximum 100 characters; cannot contain `\|` (file separator). |

#### Medicine Rules
1. **Duplicate Check:** Do not allow adding two medicines with the exact same **Name** (case-insensitive) and **Expiry Date**.
2. **Expiry Status Calculation:** Compared against today's date (`LocalDate.now()`):
   - **Expired:** `expiryDate` is before today (`daysLeft < 0`).
   - **Near Expiry:** `expiryDate` is today or in the future, and `daysLeft <= alertThreshold` (`0 <= daysLeft <= alertThreshold`).
   - **Safe:** `daysLeft > alertThreshold`.
3. **Edit & Delete:** Users can update any medicine's details or delete a medicine. If a deleted medicine is linked to a reminder, remove its ID from that reminder (and delete the reminder if no medicines remain in it).
4. **Startup Expiry Alert:** Every time the application opens, check all medicines and show a pop-up dialog (with a beep sound) if any medicines are **Near Expiry** or **Expired**.

---

### 2.2 Feature 2: Medication Dose Reminders

#### Reminder Fields and Validations
| Field | Description | Validation Rules |
| :--- | :--- | :--- |
| **Reminder ID** | Auto-generated unique ID (e.g., `R1`, `R2`) | Generated automatically by the system. |
| **Medicines** | One or more medicines for this dose | Required; at least one medicine must be selected from existing medicines or added via "Quick Add Medicine". |
| **Repeat Type** | How often the reminder repeats | Required; must be one of `DAILY`, `PRESETS`, or `SPECIFIC_DAYS`. |
| **Time / Preset Slots** | When the reminder fires | For `DAILY` and `SPECIFIC_DAYS`: valid `HH:mm` 24-hour time (e.g., `08:00`, `21:30`).<br>For `PRESETS`: at least one slot chosen from Morning (`08:00`), Afternoon (`14:00`), or Evening (`20:00`). |
| **Days of Week** | Which days the reminder runs | Used only for `SPECIFIC_DAYS`; at least one day (`MON`–`SUN`) must be selected. For `DAILY` and `PRESETS`, set automatically to `ALL`. |
| **Enabled** | Whether the reminder is active | `true` (Enabled) or `false` (Disabled); defaults to `true`. |

#### Reminder Rules
1. **Quick Add Medicine:** While creating a reminder, the user can click a "Quick Add Medicine" button to add a new medicine (with full medicine validation) and automatically include it in the reminder.
2. **Manage Reminders:** Users can view, edit, enable/disable, or delete any reminder.
3. **Triggering Dose Alerts (While App Is Running):**
   - A background Swing timer checks every 15 seconds.
   - If an **Enabled** reminder matches the current day and current `HH:mm`, and has not already fired during this same minute (`YYYY-MM-DD HH:mm`), the app plays a beep sound (`Toolkit.getDefaultToolkit().beep()`) and shows a pop-up alert displaying the medicine name(s) and their notes.
4. **Multiple Medicines:** A single reminder can list multiple medicines (e.g., `M1,M3`), and all their names and notes appear together in the pop-up alert.

---

## 3. What Will NOT Be Included

The following features are strictly out of scope for this Semester 1 project:
- **Mobile app** (no Android/iOS version; Windows/desktop Java Swing only).
- **Database** (no MySQL, SQLite, PostgreSQL, or JDBC; text files only).
- **Scanner / OCR** (no camera barcode scanning or reading expiry dates from images).
- **Online features** (no internet access, cloud backup, web APIs, or online pharmacy links).
- **Multi-user support** (no login/accounts, user roles, or doctor/family sharing).
- **Reminders when the app is closed** (the desktop application must stay open for dose reminders to ring; due expiry alerts are shown as soon as the app starts).
- **Medical advice** (no diagnosis, dosage recommendations, or drug interaction warnings).

---

## 4. Technical Rules

- **Language & GUI:** Standard Java + Java Swing (`javax.swing.*`, `java.awt.*`) only.
- **File Handling:** Plain text files `medicines.txt` and `reminders.txt` in the application working directory using `File`, `FileReader`, `BufferedReader`, `FileWriter`, and `BufferedWriter`.
- **Exception Handling:** All file reading/writing, date/time parsing, and number conversions must be wrapped in `try-catch` blocks so the program never crashes on bad input or missing/corrupted files.
- **Forbidden Features (Beginner Level Only):**
  - **NO** `ArrayList`, `LinkedList`, `HashMap`, or any Java Collections classes.
  - **NO** lambda expressions (`->`).
  - **NO** Java Streams (`.stream()`).
  - **NO** external third-party libraries or frameworks.
- **Allowed Core Structures:** Only standard classes, fixed-size arrays (e.g., `Medicine[]`, `Reminder[]`) with counter variables (`medicineCount`, `reminderCount`) and simple array-copy helper methods if capacity grows, plus basic loops (`for`, `while`) and `if-else` statements.
- **Allowed Extras (Marked with `EXTRA:` comments in code):**
  - `EXTRA: java.time.LocalDate` and `EXTRA: java.time.LocalTime` — Used instead of manual calendar math to safely validate `YYYY-MM-DD` dates and `HH:mm` times, check which day of the week today is, and calculate days remaining until expiry.
  - `EXTRA: javax.swing.Timer` — Used on the Swing UI thread to check every 15 seconds if any enabled reminder matches the current time, without freezing the user interface or writing complex multi-threading code.

---

## 5. Package Structure and Class Jobs

Base package: `com.mycompany.meditrack`

| Package | Class | Job / Responsibility |
| :--- | :--- | :--- |
| `com.mycompany.meditrack` | `Main` | Entry point (`main` method). Loads data from files, opens `MainFrame` on the Swing UI thread (`SwingUtilities.invokeLater`), and triggers the startup expiry check. |
| `com.mycompany.meditrack.model` | `Medicine` | Plain data class holding `id`, `name`, `expiryDate`, `alertThresholdDays`, and `note`, with constructors, getters, setters, and `toFileLine()`. |
| `com.mycompany.meditrack.model` | `Reminder` | Plain data class holding `id`, `medicineIds` (array or comma-separated IDs), `repeatType`, `timeOrSlots`, `daysOfWeek`, `enabled`, and `lastTriggeredMinute` (in-memory only, to prevent duplicate pop-ups in the same minute). |
| `com.mycompany.meditrack.logic` | `FileManager` | Reads and writes `medicines.txt` and `reminders.txt` using `BufferedReader` / `BufferedWriter` inside `try-catch`. Creates empty files if missing and skips corrupted lines safely. |
| `com.mycompany.meditrack.logic` | `MedicineManager` | Manages the `Medicine[]` array and `medicineCount`. Handles input validation, duplicate checks, add/edit/delete, ID generation, expiry status calculation (`Safe`, `Near Expiry`, `Expired`), and filtering. |
| `com.mycompany.meditrack.logic` | `ReminderManager` | Manages the `Reminder[]` array and `reminderCount`. Handles validation, add/edit/toggle/delete, ID generation, cleanup when a medicine is deleted, and checking which reminders are due right now. |
| `com.mycompany.meditrack.ui` | `MainFrame` | Main `JFrame` window containing top navigation tabs (`Dashboard`, `Manage Medicines`, `Dose Reminders`), holds the managers, and runs the `javax.swing.Timer` for dose notifications. |
| `com.mycompany.meditrack.ui` | `DashboardPanel` | Displays summary counts (`Total`, `Safe`, `Near Expiry`, `Expired`, `Active Reminders`), filter buttons (`All`, `Near Expiry`, `Expired`), medicine status table, and active reminders list. |
| `com.mycompany.meditrack.ui` | `MedicinePanel` | Provides the form (Name, Expiry Date, Threshold, Note), Add/Update/Delete/Clear buttons, search box, and table of all medicines. |
| `com.mycompany.meditrack.ui` | `ReminderPanel` | Provides the reminder form (medicine selection checkboxes, Quick Add Medicine button, repeat type radio buttons, time/preset/day inputs, enabled checkbox), Add/Update/Toggle/Delete buttons, and reminders table. |

---

## 6. Exact Line Format of Both Data Files

Both files use the pipe character `|` as the column separator, and commas `,` inside a column when multiple values are stored. When reading lines, `line.split("\\|", -1)` is used so empty trailing fields (like an empty note) are kept properly.

### 6.1 `medicines.txt`
**Format:**
```text
id|name|expiryDate|alertThresholdDays|note
```

**Field Details:**
1. `id`: Text ID (e.g., `M1`)
2. `name`: Medicine name (no `|`)
3. `expiryDate`: Date in `YYYY-MM-DD` format
4. `alertThresholdDays`: Positive integer
5. `note`: Optional text (can be empty after the last `|`)

**Example Lines:**
```text
M1|Paracetamol 500mg|2026-12-20|10|Take 1 tablet after meals
M2|Amoxicillin|2026-12-01|7|Keep in a cool dry place
M3|Vitamin D3|2027-06-15|14|
```

### 6.2 `reminders.txt`
**Format:**
```text
id|medicineIds|repeatType|timeOrSlots|daysOfWeek|enabled
```

**Field Details:**
1. `id`: Text ID (e.g., `R1`)
2. `medicineIds`: Comma-separated medicine IDs (e.g., `M1` or `M1,M3`)
3. `repeatType`: Exactly one of `DAILY`, `PRESETS`, or `SPECIFIC_DAYS`
4. `timeOrSlots`:
   - If `DAILY` or `SPECIFIC_DAYS`: 24-hour time `HH:mm` (e.g., `08:00`)
   - If `PRESETS`: Comma-separated preset names from `MORNING`, `AFTERNOON`, `EVENING` (e.g., `MORNING,EVENING`)
5. `daysOfWeek`:
   - If `DAILY` or `PRESETS`: `ALL`
   - If `SPECIFIC_DAYS`: Comma-separated 3-letter day codes from `MON,TUE,WED,THU,FRI,SAT,SUN` (e.g., `MON,WED,FRI`)
6. `enabled`: `true` or `false`

**Example Lines:**
```text
R1|M1|DAILY|08:00|ALL|true
R2|M1,M3|PRESETS|MORNING,EVENING|ALL|true
R3|M2|SPECIFIC_DAYS|14:30|MON,WED,FRI|false
```

---

## 7. Screens and Their Contents

### 7.1 Screen 1: Dashboard (`DashboardPanel`)
- **Header & Notice:** App title (`MediTrack`) and a clear note reminding the user: *"Keep MediTrack open to receive dose reminders."*
- **Summary Cards (5 boxes):**
  - Total Medicines
  - Safe
  - Near Expiry
  - Expired
  - Active Reminders
- **Filter Controls:** Buttons or combo box to show `All Medicines`, `Near Expiry`, or `Expired`.
- **Medicines Overview Table:** Columns: `ID`, `Name`, `Expiry Date`, `Threshold (Days)`, `Days Left`, `Status`, `Note`.
- **Active Reminders Preview Table:** Columns: `ID`, `Medicine(s)`, `Schedule`, `Next / Time(s)` showing enabled reminders at a glance.
- **Check Alerts Button:** Button to manually re-run the expiry alert pop-up check.

### 7.2 Screen 2: Manage Medicines (`MedicinePanel`)
- **Input Form:**
  - `Medicine Name` (text field)
  - `Expiry Date (YYYY-MM-DD)` (text field)
  - `Alert Threshold (Days)` (text field)
  - `Note (Optional)` (text field)
- **Buttons:** `Add Medicine`, `Update Selected`, `Delete Selected`, `Clear Form`.
- **Search Bar:** Text field + `Search` / `Show All` buttons to find medicines by name.
- **Medicines Table:** Columns: `ID`, `Name`, `Expiry Date`, `Threshold`, `Status`, `Note`. Clicking a row loads its values into the form for editing or deletion.

### 7.3 Screen 3: Dose Reminders (`ReminderPanel`)
- **Reminder Form:**
  - **Select Medicine(s):** Scrollable checkbox list of saved medicines + `Quick Add Medicine` button (opens a pop-up form to add a new medicine right away).
  - **Repeat Pattern (Radio Buttons):**
    - `Every Day` + `Time (HH:mm)` text field
    - `Preset Time Slots` + checkboxes for `Morning (08:00)`, `Afternoon (14:00)`, `Evening (20:00)`
    - `Specific Days` + checkboxes (`Mon`, `Tue`, `Wed`, `Thu`, `Fri`, `Sat`, `Sun`) + `Time (HH:mm)` text field
  - **Enabled Checkbox:** `Reminder Enabled` (checked by default).
- **Buttons:** `Add Reminder`, `Update Selected`, `Enable / Disable`, `Delete Selected`, `Clear Form`.
- **Reminders Table:** Columns: `ID`, `Medicine(s)`, `Repeat Type`, `Time / Slots`, `Days`, `Status` (`Enabled` / `Disabled`). Clicking a row loads it into the form.

### 7.4 Pop-up Notifications
- **Startup Expiry Pop-up:** Plays a beep and lists all `Expired` and `Near Expiry` medicines with their expiry dates and days left.
- **Dose Reminder Pop-up:** Plays a beep and displays `"Time to take your medicine!"`, the scheduled time, each medicine's name, and its note.

---

## 8. List of Test Cases

| Test ID | Feature | Input / Action | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-01** | Add Medicine (Valid) | Name: `Panadol`, Date: future date (`+30 days`), Threshold: `7`, Note: `For fever` | Medicine is added with status `Safe`, shown in table, and saved to `medicines.txt`. |
| **TC-02** | Add Medicine (Invalid Name) | Name: `   ` or `1234` or `@@!!` or `Med|1` | Error message shown; medicine is NOT saved. |
| **TC-03** | Add Medicine (Invalid Date) | Date: `2026-02-30` or `12/20/2026` or `abc` | Error message asking for valid `YYYY-MM-DD` date; NOT saved. |
| **TC-04** | Add Medicine (Already Expired Date) | Name: `Old Syrup`, Date: yesterday, Threshold: `5` | Warning confirmation pops up. If user confirms, saved with status `Expired`; if cancelled, not saved. |
| **TC-05** | Add Medicine (Invalid Threshold) | Threshold: `0`, `-5`, or `ten` | Error message requiring a positive whole number; NOT saved. |
| **TC-06** | Add Medicine (Duplicate) | Same name (ignoring case) and same expiry date as an existing medicine | Error message blocking duplicate entry; NOT saved. |
| **TC-07** | Expiry Status Boundary | Medicine expires in `5` days and threshold is `5` days | Status is shown as `Near Expiry` (and included in Near Expiry filter and startup alert). |
| **TC-08** | Edit & Delete Medicine | Select `M1`, update note, save; then delete a medicine linked to `R1` | Update reflects immediately in table and `medicines.txt`; deleting removes `M1` from `R1` (or deletes `R1` if empty). |
| **TC-09** | Create Daily Reminder | Select `M1`, choose `DAILY`, time `08:00`, Enabled checked | Reminder saved to table and `reminders.txt` as `DAILY\|08:00\|ALL\|true`. |
| **TC-10** | Create Preset Reminder | Select `M1` & `M2`, choose `PRESETS`, check Morning & Evening | Reminder saved with `M1,M2` and `MORNING,EVENING`. |
| **TC-11** | Create Specific Days Reminder | Select `M1`, choose `SPECIFIC_DAYS`, Mon/Wed/Fri, time `14:30` | Reminder saved with `MON,WED,FRI` and `14:30`. |
| **TC-12** | Quick Add Medicine in Reminder | Click `Quick Add Medicine` on Reminder screen and add `Aspirin` | `Aspirin` is saved to `medicines.txt` and appears checked in the reminder form. |
| **TC-13** | Reminder Validation | Click Add Reminder with no medicine selected, or invalid time `25:99`, or `SPECIFIC_DAYS` with no days checked | Clear validation error shown; reminder is NOT saved. |
| **TC-14** | Dose Alert Trigger & Sound | Create enabled reminder for 1 minute from now and wait with app open | System beeps and shows pop-up with medicine name(s) and note; triggers only once in that minute. |
| **TC-15** | Disable Reminder | Toggle an enabled reminder to `Disabled` and wait for its scheduled time | Status changes to `Disabled`; pop-up does NOT trigger at the scheduled time. |
| **TC-16** | Persistence Across Restart | Add medicines and reminders, close app, and reopen app | All medicines and reminders reload accurately from `medicines.txt` and `reminders.txt`; due expiry pop-up appears on launch. |
| **TC-17** | File Error / Corrupted Line Handling | Delete `medicines.txt` or add a broken line like `bad_line` inside it, then start app | App starts safely without crashing using `try-catch`, skips broken lines, and loads valid lines. |
