package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public class  DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";

    private TextView tvWelcome;
    private Button btnLogout;
    private ExtendedFloatingActionButton fabChatbot;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean destroyed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        fabChatbot = findViewById(R.id.fabChatbot);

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
            Intent i = new Intent(DashboardActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });


    }

    private void loadUser() {
        final int learnerId = session.getLearnerId();
        if (learnerId <= 0) {

            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        try {
            executor.execute(() -> {
                Learner learner = null;
                try {
                    learner = database.learnerDao().getLearnerById(learnerId);
                } catch (Exception e) {
                    Log.e(TAG, "Error loading learner", e);
                }

                final Learner l = learner;
                runOnUiThread(() -> {
                    if (destroyed || isFinishing()) return;

                    if (l == null) {

                        session.logout();
                        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
                        finish();
                        return;
                    }

                    tvWelcome.setText("Hello, " + l.getName());


                    TextView tvLevel = findViewById(R.id.tvLevel);
                    if (tvLevel != null) tvLevel.setText(l.getLevel());
                });
            });
        } catch (RejectedExecutionException e) {
            Log.w(TAG, "Executor rejected task (activity destroyed)");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        destroyed = true;
        executor.shutdownNow();
    }
}