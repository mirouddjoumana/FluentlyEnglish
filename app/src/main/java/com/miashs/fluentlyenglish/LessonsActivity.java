package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.adapters.LessonAdapter;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Lesson;
import com.miashs.fluentlyenglish.utils.LessonSeeder;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Screen 2: the list of lessons of the chosen level (a RecyclerView).
 * Tapping a lesson opens LessonDetailActivity.
 */
public class LessonsActivity extends AppCompatActivity {

    // Key used to pass the level between screens (LevelsActivity -> LessonsActivity).
    public static final String EXTRA_LEVEL = "level";

    private TextView tvLessonsTitle, tvLessonsMessage;
    private RecyclerView rvLessons;
    private LessonAdapter adapter;
    private AppDatabase database;
    private String level;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lessons);

        tvLessonsTitle = findViewById(R.id.tvLessonsTitle);
        tvLessonsMessage = findViewById(R.id.tvLessonsMessage);
        rvLessons = findViewById(R.id.rvLessons);

        database = AppDatabase.getDatabase(getApplicationContext());

        // Read the level sent by LevelsActivity (default A1 if nothing was sent).
        level = getIntent().getStringExtra(EXTRA_LEVEL);
        if (level == null) {
            level = "A1";
        }
        tvLessonsTitle.setText(getString(R.string.lessons_title, level));

        // RecyclerView needs a LayoutManager (vertical list) and an Adapter (the data).
        rvLessons.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LessonAdapter(lesson -> openLesson(lesson));
        rvLessons.setAdapter(adapter);

        loadLessons();
    }

    private void loadLessons() {
        // Progress message
        tvLessonsMessage.setVisibility(View.VISIBLE);
        tvLessonsMessage.setText(R.string.lessons_loading);

        executor.execute(() -> {
            try {
                // First launch only: fill the empty table with the 12 lessons.
                LessonSeeder.seedIfEmpty(database);

                List<Lesson> lessons = database.lessonDao().getLessonsByLevel(level);

                runOnUiThread(() -> {
                    if (lessons.isEmpty()) {
                        tvLessonsMessage.setText(R.string.lessons_empty);
                    } else {
                        tvLessonsMessage.setVisibility(View.GONE);
                        adapter.setLessons(lessons);
                    }
                });
            } catch (Exception e) {
                // Error message (the app must never crash)
                runOnUiThread(() -> tvLessonsMessage.setText(R.string.lessons_load_failed));
            }
        });
    }

    private void openLesson(Lesson lesson) {
        Intent intent = new Intent(this, LessonDetailActivity.class);
        intent.putExtra(LessonDetailActivity.EXTRA_LESSON_ID, lesson.getId());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
