package com.miashs.fluentlyenglish;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.QuizResult;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProgressActivity extends AppCompatActivity {

    private TextView tvSummary, tvEmpty;
    private ListView lvResults;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        lvResults = findViewById(R.id.lvResults);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);
        loadProgress();
    }

    private void loadProgress() {
        tvSummary.setText("Loading your progress...");

        executor.execute(() -> {
            try {
                int learnerId = session.getLearnerId();
                // database work runs in the background
                List<QuizResult> results =
                        database.quizResultDao().getResultsByLearner(learnerId);

                // build the display lines and the statistics
                List<String> lines = new ArrayList<>();
                SimpleDateFormat format =
                        new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                int sumPercent = 0;
                int bestPercent = 0;

                for (QuizResult r : results) {
                    int percent = r.getTotal() == 0 ? 0 : (r.getScore() * 100) / r.getTotal();
                    sumPercent += percent;
                    if (percent > bestPercent) bestPercent = percent;

                    lines.add("Level " + r.getLevel()
                            + "  |  " + r.getScore() + "/" + r.getTotal()
                            + " (" + percent + "%)"
                            + "\n" + format.format(new Date(r.getDate())));
                }

                final int count = results.size();
                final int average = count == 0 ? 0 : sumPercent / count;
                final int best = bestPercent;

                // back to the main thread to update the screen
                runOnUiThread(() -> {
                    if (count == 0) {
                        tvSummary.setText("");
                        tvEmpty.setText("No quiz results yet. Take your first quiz!");
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvSummary.setText("Quizzes taken: " + count
                                + "\nAverage score: " + average + "%"
                                + "\nBest score: " + best + "%");
                        lvResults.setAdapter(new ArrayAdapter<>(
                                ProgressActivity.this,
                                android.R.layout.simple_list_item_1,
                                lines));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        tvSummary.setText("Could not load your progress. Please try again."));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}