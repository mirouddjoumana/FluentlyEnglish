package com.miashs.fluentlyenglish;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.NotificationHelper;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final int REQ_NOTIF = 101;

    private TextView tvWelcome, tvLevel, tvStreak, tvContinueLesson;
    private ImageButton btnNotifications;
    private Button btnLogout, btnContinue;
    private Button btnLevelA1, btnLevelA2, btnLevelB1, btnLevelB2;
    private View cardLessons, cardVocabulary, cardExercises,
            cardQuizzes, cardFavorites, cardProgress;
    private ExtendedFloatingActionButton fabChatbot;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean destroyed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // ===== ربط جميع العناصر =====
        tvWelcome = findViewById(R.id.tvWelcome);
        tvLevel = findViewById(R.id.tvLevel);
        tvStreak = findViewById(R.id.tvStreak);
        tvContinueLesson = findViewById(R.id.tvContinueLesson);

        btnNotifications = findViewById(R.id.btnNotifications);
        btnLogout = findViewById(R.id.btnLogout);
        btnContinue = findViewById(R.id.btnContinue);

        btnLevelA1 = findViewById(R.id.btnLevelA1);
        btnLevelA2 = findViewById(R.id.btnLevelA2);
        btnLevelB1 = findViewById(R.id.btnLevelB1);
        btnLevelB2 = findViewById(R.id.btnLevelB2);

        cardLessons = findViewById(R.id.cardLessons);
        cardVocabulary = findViewById(R.id.cardVocabulary);
        cardExercises = findViewById(R.id.cardExercises);
        cardQuizzes = findViewById(R.id.cardQuizzes);
        cardFavorites = findViewById(R.id.cardFavorites);
        cardProgress = findViewById(R.id.cardProgress);

        fabChatbot = findViewById(R.id.fabChatbot);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        NotificationHelper.createChannel(this);
        NotificationHelper.scheduleDailyReminder(this);
        requestNotificationPermission();

        loadUser();

        // Logout
        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(DashboardActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });

        // FAB Chatbot
        fabChatbot.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ChatActivity.class)));

        // Notifications icon (شخص 5)
        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, NotificationActivity.class)));

        // Level chips -> LevelsActivity
        View.OnClickListener openLevels = v ->
                startActivity(new Intent(DashboardActivity.this, LevelsActivity.class));
        btnLevelA1.setOnClickListener(openLevels);
        btnLevelA2.setOnClickListener(openLevels);
        btnLevelB1.setOnClickListener(openLevels);
        btnLevelB2.setOnClickListener(openLevels);

        // Cards (تم جمع كل البطاقات هنا داخل onCreate)
        cardLessons.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, LessonsActivity.class)));

        cardVocabulary.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, VocabularyActivity.class)));

        cardExercises.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ExercisesActivity.class)));

        cardQuizzes.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, QuizActivity.class)));

        cardFavorites.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, FavoritesActivity.class)));

        cardProgress.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ProgressActivity.class)));

        btnContinue.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, LessonsActivity.class)));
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
                    if (tvLevel != null) tvLevel.setText(l.getLevel());
                    // tvStreak و tvContinueLesson: تُحدَّث عند دمج Progress/Lessons (شخص 4/2)
                });
            });
        } catch (RejectedExecutionException e) {
            Log.w(TAG, "Executor rejected task (activity destroyed)");
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQ_NOTIF);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        destroyed = true;
        executor.shutdownNow();
    }
}