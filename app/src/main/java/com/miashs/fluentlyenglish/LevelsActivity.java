package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Screen 1 of the learning path: the learner chooses a level (A1, A2, B1 or B2).
 * Tapping a card opens LessonsActivity and sends the chosen level with an Intent.
 */
public class LevelsActivity extends AppCompatActivity {

    private TextView tvCurrentLevel;
    private AppDatabase database;

    // Database work must NOT run on the main (UI) thread -> we use a background thread.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_levels);

        tvCurrentLevel = findViewById(R.id.tvCurrentLevel);
        Button btnOpenProfile = findViewById(R.id.btnOpenProfile);

        database = AppDatabase.getDatabase(getApplicationContext());

        // Each card opens the lessons of its level.
        findViewById(R.id.cardA1).setOnClickListener(v -> openLevel("A1"));
        findViewById(R.id.cardA2).setOnClickListener(v -> openLevel("A2"));
        findViewById(R.id.cardB1).setOnClickListener(v -> openLevel("B1"));
        findViewById(R.id.cardB2).setOnClickListener(v -> openLevel("B2"));

        btnOpenProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        loadCurrentLevel();
    }

    // Shows "Your level: B1" (the level chosen at registration / edited in the profile).
    private void loadCurrentLevel() {
        int learnerId = new SessionManager(this).getLearnerId();

        if (learnerId == -1) {
            // Nobody is logged in: just hide this line, the cards still work.
            tvCurrentLevel.setVisibility(TextView.GONE);
            return;
        }

        executor.execute(() -> {
            try {
                Learner learner = database.learnerDao().getLearnerById(learnerId);
                runOnUiThread(() -> {
                    if (learner != null) {
                        tvCurrentLevel.setText(
                                getString(R.string.levels_your_level, learner.getLevel()));
                    }
                });
            } catch (Exception e) {
                // This line is only a bonus information: if it fails, we simply hide it.
                runOnUiThread(() -> tvCurrentLevel.setVisibility(TextView.GONE));
            }
        });
    }

    private void openLevel(String level) {
        Intent intent = new Intent(this, LessonsActivity.class);
        intent.putExtra(LessonsActivity.EXTRA_LEVEL, level); // send the level to the next screen
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown(); // stop the background thread when the screen is closed
    }
}

