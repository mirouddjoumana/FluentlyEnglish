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

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private Button btnProfile, btnLevels, btnVocabulary, btnFavorites,
            btnExercises, btnQuiz, btnProgress, btnChat, btnLogout;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnProfile = findViewById(R.id.btnProfile);
        btnLevels = findViewById(R.id.btnLevels);
        btnVocabulary = findViewById(R.id.btnVocabulary);
        btnFavorites = findViewById(R.id.btnFavorites);
        btnExercises = findViewById(R.id.btnExercises);
        btnQuiz = findViewById(R.id.btnQuiz);
        btnProgress = findViewById(R.id.btnProgress);
        btnChat = findViewById(R.id.btnChat);
        btnLogout = findViewById(R.id.btnLogout);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        loadUser();

        btnExercises.setOnClickListener(v -> {
            startActivity(new Intent(this, ExercisesActivity.class));
        });

        btnQuiz.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
        });

        btnProgress.setOnClickListener(v -> {
            startActivity(new Intent(this, ProgressActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    private void loadUser() {
        executor.execute(() -> {
            try {
                Learner l = database.learnerDao().getLearnerById(session.getLearnerId());
                runOnUiThread(() -> {
                    if (l != null) {
                        tvWelcome.setText("Welcome, " + l.getName() + " (" + l.getLevel() + ")");
                    } else {

                        session.logout();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    }
                });
            } catch (Exception ignored) {}
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}