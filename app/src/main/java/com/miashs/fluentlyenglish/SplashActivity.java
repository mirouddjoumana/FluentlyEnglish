package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean destroyed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(this::resolveDestination, 1000);
    }

    private void resolveDestination() {
        if (destroyed || isFinishing()) return;

        if (!session.hasValidSessionData()) {
            goToLogin();
            return;
        }

        final int learnerId = session.getLearnerId();

        executor.execute(() -> {
            boolean exists = false;
            try {
                Learner learner = database.learnerDao().getLearnerById(learnerId);
                exists = (learner != null);
            } catch (Exception e) {
                Log.e(TAG, "Error checking learner existence", e);
                exists = false;
            }

            final boolean accountExists = exists;

            runOnUiThread(() -> {
                if (destroyed || isFinishing()) return;

                if (accountExists) {
                    goToDashboard();
                } else {

                    session.logout();
                    goToLogin();
                }
            });
        });
    }

    private void goToDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        destroyed = true;
        executor.shutdownNow();
    }
}