package com.example.mynotes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * MainActivity is the first screen (Launcher Activity) of the app.
 * It reads all saved notes from SharedPreferences (stored as a JSON string),
 * converts them into Java views, and lets the user Add, Edit, or Delete notes.
 */
public class MainActivity extends AppCompatActivity {

    // Name of the SharedPreferences file where our notes will be stored locally on the device
    private static final String PREFS_NAME = "NotesPrefs";

    // Key name used to store and retrieve the JSON string inside SharedPreferences
    private static final String NOTES_KEY = "notes_json";

    // UI components from activity_main.xml
    private Button btnAddNote;
    private TextView tvEmptyMessage;
    private LinearLayout llNotesContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect this Java file with its XML layout file (activity_main.xml)
        setContentView(R.layout.activity_main);

        // Find each view by its ID defined in activity_main.xml
        btnAddNote = findViewById(R.id.btnAddNote);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        llNotesContainer = findViewById(R.id.llNotesContainer);

        // Button click listener: runs the code inside onClick() whenever the user taps "Add Note".
        btnAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // An Intent is a messaging object used to move from one Activity (screen) to another.
                // Here we move from MainActivity to AddNoteActivity without passing a position,
                // which tells AddNoteActivity that we are creating a brand-new note.
                Intent intent = new Intent(MainActivity.this, AddNoteActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * onResume() runs when MainActivity first opens AND every time we return to MainActivity
     * from AddNoteActivity (for example, right after saving or editing a note).
     * Reloading notes here ensures the list on screen is always up to date.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadAndDisplayNotes();
    }

    /**
     * READ operation:
     * Reads the JSON string from SharedPreferences, converts it into a JSONArray,
     * loops through every JSONObject, and displays each note using TextViews and Buttons.
     */
    private void loadAndDisplayNotes() {
        // Clear any old note views from the container before drawing the updated list
        llNotesContainer.removeAllViews();

        // SharedPreferences is a simple Android storage system that saves key-value pairs
        // permanently on the phone's storage (even after closing the app).
        // getSharedPreferences(name, mode) opens (or creates) the preferences file named "NotesPrefs".
        // MODE_PRIVATE means only THIS application can read or modify this file.
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // getString(key, defaultValue) reads the saved String for NOTES_KEY.
        // If no notes have been saved yet, it returns the default value "[]" (an empty JSON array).
        String notesJsonString = sharedPreferences.getString(NOTES_KEY, "[]");

        try {
            // JSONArray represents a list of items in JSON format, like [ {...}, {...} ].
            // Here we convert the saved JSON String back into a JSONArray object so we can loop over it.
            JSONArray notesArray = new JSONArray(notesJsonString);

            // If the array has 0 notes, display the empty-state message and stop here
            if (notesArray.length() == 0) {
                tvEmptyMessage.setVisibility(View.VISIBLE);
                return;
            }

            // Otherwise, hide the empty-state message because we have notes to show
            tvEmptyMessage.setVisibility(View.GONE);

            // Loop through every note stored inside the JSONArray
            for (int i = 0; i < notesArray.length(); i++) {
                // JSONObject represents a single note with key-value pairs:
                // { "title": "...", "description": "..." }
                JSONObject noteObject = notesArray.getJSONObject(i);

                // Extract the title and description strings from the JSONObject
                final String title = noteObject.optString("title", "");
                final String description = noteObject.optString("description", "");

                // Store the current index (position) in a final variable.
                // This position uniquely identifies which note in the JSONArray the user clicked
                // for Editing or Deleting.
                final int position = i;

                // Create a vertical LinearLayout box to visually group this single note
                LinearLayout noteBox = new LinearLayout(this);
                noteBox.setOrientation(LinearLayout.VERTICAL);
                noteBox.setBackgroundColor(Color.parseColor("#F5F5F5"));
                int paddingPx = dpToPx(12);
                noteBox.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

                LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                boxParams.setMargins(0, 0, 0, dpToPx(12));
                noteBox.setLayoutParams(boxParams);

                // TextView displays read-only text on screen.
                // Create a TextView to display the note's title.
                TextView tvTitle = new TextView(this);
                tvTitle.setText(title);
                tvTitle.setTextSize(18);
                tvTitle.setTypeface(null, Typeface.BOLD);
                tvTitle.setTextColor(Color.BLACK);

                // Create a TextView to display the note's description.
                TextView tvDescription = new TextView(this);
                tvDescription.setText(description);
                tvDescription.setTextSize(15);
                tvDescription.setTextColor(Color.DKGRAY);
                LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                descParams.setMargins(0, dpToPx(4), 0, dpToPx(10));
                tvDescription.setLayoutParams(descParams);

                // Create a horizontal LinearLayout row to place Edit and Delete buttons side by side
                LinearLayout buttonRow = new LinearLayout(this);
                buttonRow.setOrientation(LinearLayout.HORIZONTAL);

                // Create the "Edit" button for this note
                Button btnEdit = new Button(this);
                btnEdit.setText("Edit");
                LinearLayout.LayoutParams editBtnParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                editBtnParams.setMargins(0, 0, dpToPx(8), 0);
                btnEdit.setLayoutParams(editBtnParams);

                // Set click listener on the Edit button
                btnEdit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Create an Intent to open AddNoteActivity in Edit mode
                        Intent intent = new Intent(MainActivity.this, AddNoteActivity.class);

                        // putExtra() attaches extra data to the Intent so the next Activity can read it.
                        // We pass the note's position so AddNoteActivity knows WHICH note to update,
                        // along with its existing title and description to pre-fill the input fields.
                        intent.putExtra("note_position", position);
                        intent.putExtra("note_title", title);
                        intent.putExtra("note_description", description);

                        startActivity(intent);
                    }
                });

                // Create the "Delete" button for this note
                Button btnDelete = new Button(this);
                btnDelete.setText("Delete");

                // Set click listener on the Delete button
                btnDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Delete the note at this exact array position and refresh the list
                        deleteNote(position);
                    }
                });

                // Add Edit and Delete buttons into the horizontal row
                buttonRow.addView(btnEdit);
                buttonRow.addView(btnDelete);

                // Add title, description, and button row into this note's box
                noteBox.addView(tvTitle);
                noteBox.addView(tvDescription);
                noteBox.addView(buttonRow);

                // Finally, add the complete note box into the main container in activity_main.xml
                llNotesContainer.addView(noteBox);
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading notes", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * DELETE operation:
     * Removes the note at the given array position from the JSONArray,
     * saves the updated JSON string back to SharedPreferences,
     * and refreshes the displayed list.
     */
    private void deleteNote(int position) {
        // Open SharedPreferences in private mode
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Retrieve the current JSON string
        String notesJsonString = sharedPreferences.getString(NOTES_KEY, "[]");

        try {
            // Convert the JSON string into a JSONArray
            JSONArray notesArray = new JSONArray(notesJsonString);

            // Check that the position is valid, then remove the JSONObject at that position
            if (position >= 0 && position < notesArray.length()) {
                notesArray.remove(position);

                // edit() creates a SharedPreferences.Editor object, which is required whenever
                // we want to add, change, or delete values in SharedPreferences.
                SharedPreferences.Editor editor = sharedPreferences.edit();

                // Convert the updated JSONArray back into a String using notesArray.toString(),
                // and save it using putString().
                editor.putString(NOTES_KEY, notesArray.toString());

                // apply() saves the changes to storage in the background without blocking the UI.
                editor.apply();

                Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();

                // Refresh the notes list so the deleted note disappears and positions update
                loadAndDisplayNotes();
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error deleting note", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Helper method to convert dp (density-independent pixels) into actual screen pixels
     * so padding and margins look consistent on different phone screen sizes.
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
