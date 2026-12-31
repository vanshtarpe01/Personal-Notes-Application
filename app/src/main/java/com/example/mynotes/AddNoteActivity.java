package com.example.mynotes;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * AddNoteActivity is the second screen of the app.
 * The same Activity handles BOTH:
 * 1. Adding a brand-new note (CREATE)
 * 2. Editing an existing note (UPDATE)
 */
public class AddNoteActivity extends AppCompatActivity {

    // Must match the exact SharedPreferences file name and key used in MainActivity
    private static final String PREFS_NAME = "NotesPrefs";
    private static final String NOTES_KEY = "notes_json";

    // UI components from activity_add_note.xml
    private TextView tvScreenTitle;
    private EditText etNoteTitle;
    private EditText etNoteDescription;
    private Button btnSaveNote;

    // Stores the position of the note being edited.
    // -1 means we are ADDING a new note; 0 or greater means we are EDITING an existing note.
    private int notePosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect this Java file with its XML layout file (activity_add_note.xml)
        setContentView(R.layout.activity_add_note);

        // Find views by their IDs from activity_add_note.xml
        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteDescription = findViewById(R.id.etNoteDescription);
        btnSaveNote = findViewById(R.id.btnSaveNote);

        // getIntExtra(key, defaultValue) reads the integer position sent from MainActivity.
        // If MainActivity opened this screen via the "Add Note" button, no position was sent,
        // so getIntExtra() returns the default value -1.
        // If MainActivity opened this screen via a note's "Edit" button, it returns 0, 1, 2, etc.
        notePosition = getIntent().getIntExtra("note_position", -1);

        // If notePosition is NOT -1, we are editing an existing note
        if (notePosition != -1) {
            tvScreenTitle.setText("Edit Note");

            // Retrieve the existing title and description sent via Intent extras
            String existingTitle = getIntent().getStringExtra("note_title");
            String existingDescription = getIntent().getStringExtra("note_description");

            // Pre-fill the EditText boxes so the user can see and modify the existing note
            if (existingTitle != null) {
                etNoteTitle.setText(existingTitle);
            }
            if (existingDescription != null) {
                etNoteDescription.setText(existingDescription);
            }
        } else {
            // We are adding a new note
            tvScreenTitle.setText("Add Note");
        }

        // Button click listener: runs saveNote() when the user taps "Save Note"
        btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });
    }

    /**
     * CREATE / UPDATE operation:
     * Reads text from EditText fields, creates a JSONObject for the note,
     * either adds it to the JSONArray (Create) or updates the item at notePosition (Update),
     * saves the JSONArray as a String in SharedPreferences, and returns to MainActivity.
     */
    private void saveNote() {
        // EditText.getText().toString() retrieves the text typed by the user.
        // .trim() removes extra spaces from the start and end.
        String title = etNoteTitle.getText().toString().trim();
        String description = etNoteDescription.getText().toString().trim();

        // Make sure the user entered both a title and a description
        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please enter both title and description", Toast.LENGTH_SHORT).show();
            return;
        }

        // Open SharedPreferences in private mode (only this app can access it)
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Read the existing saved notes JSON string (defaults to "[]" if none saved yet)
        String notesJsonString = sharedPreferences.getString(NOTES_KEY, "[]");

        try {
            // Convert the JSON string into a JSONArray so we can add or update items
            JSONArray notesArray = new JSONArray(notesJsonString);

            // Create a JSONObject for this note and store its title and description.
            // Resulting JSON object looks like: {"title": "...", "description": "..."}
            JSONObject noteObject = new JSONObject();
            noteObject.put("title", title);
            noteObject.put("description", description);

            if (notePosition == -1) {
                // CREATE: Add the new note JSONObject to the end of the JSONArray
                notesArray.put(noteObject);
                Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show();
            } else if (notePosition >= 0 && notePosition < notesArray.length()) {
                // UPDATE: Replace the existing JSONObject at notePosition with the updated one
                notesArray.put(notePosition, noteObject);
                Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show();
            }

            // edit() returns an Editor object so we can write changes to SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Convert the entire JSONArray into a String (notesArray.toString())
            // and store it using putString()
            editor.putString(NOTES_KEY, notesArray.toString());

            // apply() saves the data asynchronously to device storage
            editor.apply();

            // finish() closes AddNoteActivity and takes the user back to MainActivity
            finish();

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
        }
    }
}
