package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Profile screen: the learner sees and edits his personal information
 * (name, age, English level). The email is shown but cannot be changed,
 * because it is the login identifier.
 */
public class ProfileActivity extends AppCompatActivity {

    private static final String[] LEVELS = {"A1", "A2", "B1", "B2"};

    // Colours of the feedback message
    private static final String COLOR_INFO = "#6B7280";
    private static final String COLOR_SUCCESS = "#16A34A";
    private static final String COLOR_ERROR = "#EF4444";

    private EditText etName, etAge;
    private TextView tvEmail, tvProfileMessage;
    private Spinner spLevel;
    private Button btnSave, btnLogout;

    private AppDatabase database;
    private int learnerId;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        tvEmail = findViewById(R.id.tvEmail);
        tvProfileMessage = findViewById(R.id.tvProfileMessage);
        spLevel = findViewById(R.id.spLevel);
        btnSave = findViewById(R.id.btnSave);
        btnLogout = findViewById(R.id.btnLogout);

        // Fill the spinner (drop-down list) with the 4 levels.
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, LEVELS);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLevel.setAdapter(levelAdapter);

        database = AppDatabase.getDatabase(getApplicationContext());

        // Who is logged in? (saved by Person 1's LoginActivity)
        learnerId = new SessionManager(this).getLearnerId();
        if (learnerId == -1) {
            Toast.makeText(this, R.string.profile_not_logged_in, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnSave.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> logout());

        loadProfile();
    }

    // ------------------------------------------------------------------
    // 1) Read the learner from the database and show his data
    // ------------------------------------------------------------------
    private void loadProfile() {
        showMessage(getString(R.string.profile_loading), COLOR_INFO);

        executor.execute(() -> {
            try {
                Learner learner = database.learnerDao().getLearnerById(learnerId);

                runOnUiThread(() -> {
                    if (learner == null) {
                        showMessage(getString(R.string.profile_not_found), COLOR_ERROR);
                        return;
                    }
                    etName.setText(learner.getName());
                    etAge.setText(String.valueOf(learner.getAge()));
                    tvEmail.setText(learner.getEmail());
                    spLevel.setSelection(indexOfLevel(learner.getLevel()));
                    showMessage("", COLOR_INFO);
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        showMessage(getString(R.string.profile_load_failed), COLOR_ERROR));
            }
        });
    }

    // ------------------------------------------------------------------
    // 2) Check the form, then save the changes in the database
    // ------------------------------------------------------------------
    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String ageText = etAge.getText().toString().trim();

        // --- Validation (each error stops the method with return) ---
        if (name.isEmpty() || ageText.isEmpty()) {
            showMessage(getString(R.string.profile_error_empty_fields), COLOR_ERROR);
            return;
        }
        if (name.length() < 2) {
            showMessage(getString(R.string.profile_error_name_short), COLOR_ERROR);
            return;
        }

        int age = parseAge(ageText);
        if (age == -1) {
            showMessage(getString(R.string.profile_error_invalid_age), COLOR_ERROR);
            return;
        }
        if (age < 5 || age > 120) {
            showMessage(getString(R.string.profile_error_age_range), COLOR_ERROR);
            return;
        }

        String level = LEVELS[spLevel.getSelectedItemPosition()];

        // --- Saving ---
        btnSave.setEnabled(false); // avoid double taps while saving
        showMessage(getString(R.string.profile_saving), COLOR_INFO);

        executor.execute(() -> {
            try {
                int updatedRows = database.learnerDao().updateProfile(learnerId, name, age, level);

                runOnUiThread(() -> {
                    btnSave.setEnabled(true);
                    if (updatedRows > 0) {
                        showMessage(getString(R.string.profile_updated), COLOR_SUCCESS);
                    } else {
                        showMessage(getString(R.string.profile_update_failed), COLOR_ERROR);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnSave.setEnabled(true); // always re-enable the button
                    showMessage(getString(R.string.profile_update_failed), COLOR_ERROR);
                });
            }
        });
    }

    // ------------------------------------------------------------------
    // 3) Logout: forget the session and go back to the login screen
    // ------------------------------------------------------------------
    private void logout() {
        new SessionManager(this).logout();

        Intent intent = new Intent(this, LoginActivity.class); // Person 1's screen
        // These flags clear the history, so the Back button cannot return to the profile.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ------------------------------------------------------------------
    // Small helper methods
    // ------------------------------------------------------------------

    // Returns the age as a number, or -1 if the text is not a valid number.
    private int parseAge(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Position of the learner's level in the spinner (A1=0, A2=1, B1=2, B2=3).
    private int indexOfLevel(String level) {
        if (level != null) {
            for (int i = 0; i < LEVELS.length; i++) {
                if (level.startsWith(LEVELS[i])) {
                    return i;
                }
            }
        }
        return 0;
    }

    private void showMessage(String message, String colorHex) {
        tvProfileMessage.setText(message);
        tvProfileMessage.setTextColor(Color.parseColor(colorHex));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
