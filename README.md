# My Notes — Simple Android Notes CRUD Application

A beginner-friendly, completely offline Android Notes application built using **Java**, **XML**, and **SharedPreferences** (storing notes as a **JSON** string using `JSONArray` and `JSONObject`).

This app supports the 4 basic **CRUD** operations:
1. **Create** — Add a new note (Title + Description)
2. **Read** — Display all saved notes
3. **Update** — Edit an existing note
4. **Delete** — Delete a note

---

## 1. Technology Stack & Constraints

- **Language:** Java (Java 17)
- **UI:** XML (`LinearLayout`, `ScrollView`, `TextView`, `EditText`, `Button`)
- **IDE:** Android Studio
- **Local Storage:** `SharedPreferences` (`MODE_PRIVATE`)
- **Data Format:** `JSONArray` and `JSONObject` (`org.json`)
- **Minimum SDK:** API 24 (Android 7.0) | **Compile/Target SDK:** API 35
- **Offline:** 100% offline (no internet, no database, no backend, no Kotlin, no `RecyclerView`)

---

## 2. Project Structure

```text
Personal Notes Application/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── local.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/mynotes/
        │   ├── MainActivity.java
        │   └── AddNoteActivity.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   └── activity_add_note.xml
            └── values/
                └── strings.xml
```

---

## 3. Step-by-Step Guide to Recreate This Exact System

Follow these steps if you want to build the exact same app from scratch in Android Studio (or during a practical exam).

### Step 1: Create a New Project in Android Studio
1. Open **Android Studio** -> click **New Project**.
2. Choose **Empty Views Activity** (NOT Compose) -> click **Next**.
3. Fill in:
   - **Name:** `My Notes`
   - **Package name:** `com.example.mynotes`
   - **Language:** `Java`
   - **Minimum SDK:** `API 24 ("Nougat"; Android 7.0)`
   - **Build configuration language:** `Groovy DSL (build.gradle)`
4. Click **Finish** and wait for Gradle sync to complete.

---

### Step 2: Configure Gradle (`app/build.gradle`)
Keep dependencies minimal so the app stays simple. In `app/build.gradle`, ensure you have:
- `compileSdk 35`
- `minSdk 24`
- `targetSdk 35`
- `JavaVersion.VERSION_17`
- Only `implementation 'androidx.appcompat:appcompat:1.6.1'` inside `dependencies`.

---

### Step 3: Set App Name (`app/src/main/res/values/strings.xml`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">My Notes</string>
</resources>
```

---

### Step 4: Create Screen 1 Layout (`app/src/main/res/layout/activity_main.xml`)
Use a vertical `LinearLayout` containing:
- `TextView` (`@+id/tvAppTitle`) showing `"My Notes"`
- `Button` (`@+id/btnAddNote`) showing `"Add Note"`
- `TextView` (`@+id/tvEmptyMessage`) showing `"No notes available. Add your first note."` (`android:visibility="gone"` by default)
- `ScrollView` wrapping a vertical `LinearLayout` (`@+id/llNotesContainer`) where saved notes are added dynamically in Java.

---

### Step 5: Create Screen 2 Layout (`app/src/main/res/layout/activity_add_note.xml`)
Use a vertical `LinearLayout` containing:
- `TextView` (`@+id/tvScreenTitle`) showing `"Add Note"` (changed to `"Edit Note"` in Java when editing)
- `EditText` (`@+id/etNoteTitle`) with hint `"Note Title"`
- `EditText` (`@+id/etNoteDescription`) with hint `"Note Description"` (`minLines="5"`, `gravity="top|start"`)
- `Button` (`@+id/btnSaveNote`) showing `"Save Note"`

---

### Step 6: Configure `AndroidManifest.xml`
Register both Activities in `app/src/main/AndroidManifest.xml`:
- Set `android:theme="@style/Theme.AppCompat.Light.NoActionBar"` on `<application>` to keep a clean light UI without custom themes or dark mode.
- Register `.MainActivity` with `android:exported="true"` and the `MAIN` + `LAUNCHER` `<intent-filter>` so it opens first.
- Register `.AddNoteActivity` with `android:exported="false"`.
- Do **not** add `INTERNET` permission.

---

### Step 7: Write `MainActivity.java` (Display & Delete Notes)
In `app/src/main/java/com/example/mynotes/MainActivity.java`:
1. Define the same constants used in both Activities:
   - `PREFS_NAME = "NotesPrefs"`
   - `NOTES_KEY = "notes_json"`
2. In `onCreate()`:
   - Call `setContentView(R.layout.activity_main)`.
   - Connect `btnAddNote`, `tvEmptyMessage`, and `llNotesContainer` using `findViewById(...)`.
   - Set a click listener on `btnAddNote` to open `AddNoteActivity` via `Intent` (no extras = Add mode).
3. Override `onResume()` and call `loadAndDisplayNotes()`:
   - Why `onResume()`? Whenever the user saves or edits a note in `AddNoteActivity` and returns via `finish()`, `onResume()` runs automatically and refreshes the list.
4. Inside `loadAndDisplayNotes()` (**READ**):
   - Clear old views with `llNotesContainer.removeAllViews()`.
   - Read the JSON string: `getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(NOTES_KEY, "[]")`.
   - Parse it with `new JSONArray(notesJsonString)`.
   - If `notesArray.length() == 0`, set `tvEmptyMessage.setVisibility(View.VISIBLE)` and return.
   - Otherwise, hide `tvEmptyMessage` and loop `i = 0` to `notesArray.length() - 1`:
     - Read each `JSONObject` (`title` and `description`).
     - Create a `LinearLayout` card containing a bold `TextView` for the title, a `TextView` for the description, an `Edit` `Button`, and a `Delete` `Button`.
     - Clicking **Edit** starts `AddNoteActivity` with `intent.putExtra("note_position", position)`, `note_title`, and `note_description`.
     - Clicking **Delete** calls `deleteNote(position)`.
5. Inside `deleteNote(int position)` (**DELETE**):
   - Load the `JSONArray`, call `notesArray.remove(position)`, save `notesArray.toString()` back using `edit().putString(...).apply()`, and call `loadAndDisplayNotes()`.

---

### Step 8: Write `AddNoteActivity.java` (Add & Edit Note)
In `app/src/main/java/com/example/mynotes/AddNoteActivity.java`:
1. Use the exact same `PREFS_NAME` and `NOTES_KEY`.
2. In `onCreate()`:
   - Connect `tvScreenTitle`, `etNoteTitle`, `etNoteDescription`, and `btnSaveNote`.
   - Read `notePosition = getIntent().getIntExtra("note_position", -1)`.
   - If `notePosition != -1`, we are in **Edit mode**: update `tvScreenTitle` to `"Edit Note"`, and pre-fill `etNoteTitle` and `etNoteDescription` using `getStringExtra(...)`.
   - Set a click listener on `btnSaveNote` to call `saveNote()`.
3. Inside `saveNote()` (**CREATE / UPDATE**):
   - Read user input with `etNoteTitle.getText().toString().trim()` and `etNoteDescription.getText().toString().trim()`.
   - Validate that neither field is empty.
   - Load the existing `JSONArray` from `SharedPreferences`.
   - Build a `JSONObject` with `"title"` and `"description"`.
   - If `notePosition == -1`, append with `notesArray.put(noteObject)`.
   - Else (`notePosition >= 0`), replace the item at that index with `notesArray.put(notePosition, noteObject)`.
   - Save `notesArray.toString()` using `edit().putString(NOTES_KEY, ...).apply()`.
   - Call `finish()` to return to `MainActivity`.

---

## 4. Important Concepts & Things to Remember

### SharedPreferences Methods
| Method / Constant | What It Does |
| :--- | :--- |
| `SharedPreferences` | Lightweight Android key-value storage saved on the device; data stays saved even after closing the app. |
| `getSharedPreferences("NotesPrefs", MODE_PRIVATE)` | Opens or creates the preferences XML file named `NotesPrefs`. |
| `MODE_PRIVATE` | Ensures only **this** app can access the stored preferences file. |
| `edit()` | Returns a `SharedPreferences.Editor` object needed to modify saved data. |
| `putString(key, value)` | Stores a `String` value (here, our entire `JSONArray` converted to text) under a key. |
| `getString(key, "[]")` | Reads the stored `String`; returns `"[]"` (empty JSON array) if nothing is saved yet. |
| `apply()` | Saves the changes asynchronously in the background without blocking the UI thread. |

### JSON Structure Stored in SharedPreferences
All notes are stored as one JSON array string:
```json
[
  {
    "title": "Java",
    "description": "Learn Java programming"
  },
  {
    "title": "Android",
    "description": "Practise Android development"
  }
]
```
- **`JSONObject`**: Holds one single note (`{"title": "...", "description": "..."}`).
- **`JSONArray`**: Holds the list of all `JSONObject` notes (`[ ... ]`).
- **`notesArray.toString()`**: Converts the `JSONArray` into a `String` so `SharedPreferences` can save it.
- **`new JSONArray(str)`**: Converts the saved `String` back into a `JSONArray` when reading.

### Activity Navigation & Identifying Notes
- **`Intent`**: Moves from `MainActivity` to `AddNoteActivity`.
- **`putExtra("note_position", position)`**: Sends the array index (`0, 1, 2...`) of the selected note to `AddNoteActivity`.
- **`getIntExtra("note_position", -1)`**: Reads the index in `AddNoteActivity`. Default `-1` means **Add mode**; `0` or higher means **Edit mode**.

### Common Beginner Mistakes to Avoid
1. **Mismatched keys or file names:** `PREFS_NAME` (`"NotesPrefs"`) and `NOTES_KEY` (`"notes_json"`) must be identical in both `MainActivity.java` and `AddNoteActivity.java`.
2. **Forgetting `apply()`:** Calling `putString()` without `editor.apply()` will not save your changes.
3. **Forgetting to refresh on return:** Calling `loadAndDisplayNotes()` inside `onResume()` ensures `MainActivity` updates immediately after `AddNoteActivity` calls `finish()`.
4. **Wrong default value in `getString()`:** Always pass `"[]"` (not `""` or `null`) so `new JSONArray(...)` never crashes on the first launch.
5. **Forgetting `android:exported` in `AndroidManifest.xml`:** On Android 12+ (`targetSdk 31+`), every activity (especially the launcher `MainActivity`) must explicitly declare `android:exported`.

---

## 5. Complete Data Flow

1. **User enters note details** into `etNoteTitle` and `etNoteDescription` in `AddNoteActivity`.
2. **Java retrieves text** from `EditText` using `.getText().toString().trim()`.
3. **`JSONObject` stores the note** with keys `"title"` and `"description"`.
4. **`JSONArray` stores multiple notes** by appending (`put(noteObject)`) or updating at an index (`put(notePosition, noteObject)`).
5. **`SharedPreferences` saves the JSON string** using `edit().putString("notes_json", notesArray.toString()).apply()`.
6. **`MainActivity` retrieves the saved string** in `onResume()` using `getString("notes_json", "[]")` and parses it into a `JSONArray`.
7. **Notes are displayed using `TextView`** inside dynamically created `LinearLayout` cards alongside `Edit` and `Delete` buttons.

---

## 6. Commands for Creating, Building, and Running

### Option A: Run Using Android Studio (Recommended for Beginners)
1. Open **Android Studio** -> **File** -> **Open** -> select `d:\Personal Notes Application`.
2. Wait for Gradle Sync to finish.
3. Connect an Android phone (with **USB Debugging** enabled) or start an Android Emulator in **Device Manager**.
4. Click the green **Run** button (`Shift + F10`).

---

### Option B: Build & Run From Windows PowerShell (Command Line)

Make sure `JAVA_HOME` (Java 17) and Android SDK (`local.properties`) are configured.

#### 1. Navigate to the project folder
```powershell
cd "d:\Personal Notes Application"
```

#### 2. Build the Debug APK
If you have Gradle installed globally:
```powershell
gradle assembleDebug
```
Or using the Gradle distribution cached by Android Studio (offline build):
```powershell
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.3.1-bin\23ovyewtku6u96viwx3xl3oks\gradle-9.3.1\bin\gradle.bat" assembleDebug --offline --no-daemon
```
*(Optional: To generate `gradlew` / `gradlew.bat` wrapper scripts inside the project folder, run `gradle wrapper` once while online, then use `.\gradlew.bat assembleDebug`.)*

The compiled APK is created at:
```text
app\build\outputs\apk\debug\app-debug.apk
```

#### 3. Check Connected Device / Emulator
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```

#### 4. Install the APK onto the Device / Emulator
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
```

#### 5. Launch the App From Terminal
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -n "com.example.mynotes/.MainActivity"
```

#### 6. Clean Build (If Needed)
```powershell
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.3.1-bin\23ovyewtku6u96viwx3xl3oks\gradle-9.3.1\bin\gradle.bat" clean assembleDebug --offline --no-daemon
```
