package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Lesson;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Screen 3: read one lesson and watch its video.
 * It receives the lesson id (EXTRA_LESSON_ID) and loads the lesson from the database.
 *
 * The "Watch video" button opens the YouTube link of the lesson
 * (in the YouTube app, or in the browser if the app is not installed).
 *
 * NOTE FOR PERSON 4 (Progress): the id of the lesson being read is `lessonId`.
 * A "Mark as completed" button can be added here later and call Person 4's ProgressDao.
 */
public class LessonDetailActivity extends AppCompatActivity {

    public static final String EXTRA_LESSON_ID = "lesson_id";

    private TextView tvLessonLevel, tvLessonTitle, tvLessonContent, tvLessonMessage;
    private Button btnWatchVideo;
    private AppDatabase database;
    private String videoUrl; // filled when the lesson is loaded

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_detail);

        tvLessonLevel = findViewById(R.id.tvLessonLevel);
        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        tvLessonContent = findViewById(R.id.tvLessonContent);
        tvLessonMessage = findViewById(R.id.tvLessonMessage);
        btnWatchVideo = findViewById(R.id.btnWatchVideo);
        Button btnBack = findViewById(R.id.btnBack);

        database = AppDatabase.getDatabase(getApplicationContext());

        btnBack.setOnClickListener(v -> finish()); // close this screen, go back to the list
        btnWatchVideo.setOnClickListener(v -> openVideo());

        int lessonId = getIntent().getIntExtra(EXTRA_LESSON_ID, -1);
        if (lessonId == -1) {
            tvLessonMessage.setText(R.string.lesson_not_found);
            return;
        }

        loadLesson(lessonId);
    }

    private void loadLesson(int lessonId) {
        tvLessonMessage.setVisibility(View.VISIBLE);
        tvLessonMessage.setText(R.string.lessons_loading);

        executor.execute(() -> {
            try {
                Lesson lesson = database.lessonDao().getLessonById(lessonId);

                runOnUiThread(() -> {
                    if (lesson == null) {
                        tvLessonMessage.setText(R.string.lesson_not_found);
                    } else {
                        tvLessonMessage.setVisibility(View.GONE);
                        tvLessonLevel.setText(lesson.getLevel());
                        tvLessonTitle.setText(lesson.getTitle());
                        tvLessonContent.setText(lesson.getContent());

                        // Show the video button only if the lesson has a video link.
                        videoUrl = lesson.getVideoUrl();
                        if (videoUrl != null && !videoUrl.isEmpty()) {
                            btnWatchVideo.setVisibility(View.VISIBLE);
                        }
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> tvLessonMessage.setText(R.string.lessons_load_failed));
            }
        });
    }

    // Opens the video link with another app (YouTube or the browser).
    private void openVideo() {
        if (videoUrl == null || videoUrl.isEmpty()) {
            return;
        }
        try {
            Toast.makeText(this, R.string.lesson_video_opening, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl)));
        } catch (Exception e) {
            // No app can open the link: show a clear message instead of crashing.
            Toast.makeText(this, R.string.lesson_video_failed, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
