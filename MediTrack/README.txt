MediTrack - Medication Expiry and Dose Reminder System
======================================================

Requirements
------------
- Apache NetBeans (with Maven support)
- JDK 8 or newer

How to Open and Run in NetBeans
-------------------------------
1. Open Apache NetBeans.
2. Click File -> Open Project...
3. Browse to and select the "MediTrack" folder (the folder containing pom.xml).
4. Click "Open Project". NetBeans will load the Maven project automatically.
5. In the Projects panel on the left, right-click "MediTrack" and click "Clean and Build" (or press Shift+F11).
6. Click the green Run Project button (or press F6).
   If NetBeans asks for the main class, select:
   com.mycompany.meditrack.Main

Where Data Is Saved
-------------------
When you run the application, MediTrack automatically creates and updates two text files in the project working folder:
- medicines.txt
- reminders.txt

Important Note
--------------
Dose reminders show a pop-up message with a beep sound and work only while the MediTrack application window is open. Expiry alerts are checked automatically when the application starts.
