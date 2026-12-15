package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.models.Question;
import com.miashs.fluentlyenglish.models.QuizResult;
import com.miashs.fluentlyenglish.utils.QuestionSeeder;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizActivity extends AppCompatActivity {

    private int learnerId = 1;
    private String learnerLevel = "A1";

    private TextView tvProgress, tvQuestion, tvFeedback, tvExplanation;
    private ProgressBar progressBar;
    private final Button[] options = new Button[4];
    private Button btnNext;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private boolean answered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvExplanation = findViewById(R.id.tvExplanation);
        progressBar = findViewById(R.id.progressBar);
        btnNext = findViewById(R.id.btnNext);
        options[0] = findViewById(R.id.btnOption1);
        options[1] = findViewById(R.id.btnOption2);
        options[2] = findViewById(R.id.btnOption3);
        options[3] = findViewById(R.id.btnOption4);

        Button btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        for (int i = 0; i < 4; i++) {
            final int chosen = i + 1;
            options[i].setOnClickListener(v -> checkAnswer(chosen));
        }
        btnNext.setOnClickListener(v -> goNext());

        loadQuestions();
    }

    private void loadQuestions() {
        tvQuestion.setText("Loading questions...");
        for (Button b : options) b.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);

        executor.execute(() -> {
            try {
                int currentLearnerId = session.getLearnerId();
                if (currentLearnerId != -1) {
                    Learner learner = database.learnerDao().getLearnerById(currentLearnerId);
                    if (learner != null) {
                        learnerId = learner.getId();
                        if (learner.getLevel() != null && !learner.getLevel().isEmpty()) {
                            learnerLevel = learner.getLevel();
                        }
                    }
                }

                QuestionSeeder.seedIfEmpty(database.questionDao());
                List<Question> result = database.questionDao().getQuestionsByLevel(learnerLevel);
                if (result == null || result.isEmpty()) {
                    result = database.questionDao().getAllQuestions();
                }

                final List<Question> qList = result;
                runOnUiThread(() -> {
                    if (qList == null || qList.isEmpty()) {
                        tvQuestion.setText("No questions available yet.");
                    } else {
                        questions = qList;
                        currentIndex = 0;
                        score = 0;
                        showQuestion();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        tvQuestion.setText("Could not load questions. Please try again."));
            }
        });
    }

    private void showQuestion() {
        Question q = questions.get(currentIndex);
        answered = false;

        tvProgress.setText("Question " + (currentIndex + 1) + "/" + questions.size());
        progressBar.setMax(questions.size());
        progressBar.setProgress(currentIndex + 1);

        tvQuestion.setText(q.getText());
        options[0].setText(q.getOption1());
        options[1].setText(q.getOption2());
        options[2].setText(q.getOption3());
        options[3].setText(q.getOption4());

        for (Button b : options) {
            b.setEnabled(true);
            b.setVisibility(View.VISIBLE);
            b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
            b.setTextColor(Color.BLACK);
        }
        tvFeedback.setVisibility(View.GONE);
        tvExplanation.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
    }

    private void checkAnswer(int chosen) {
        if (answered) return;
        answered = true;

        Question q = questions.get(currentIndex);
        int correct = q.getCorrectAnswer();

        for (Button b : options) b.setEnabled(false);

        setColor(options[correct - 1], "#4CAF50");
        if (chosen == correct) {
            score++;
            tvFeedback.setText("Correct! / إجابة صحيحة!");
            tvFeedback.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            setColor(options[chosen - 1], "#F44336");
            tvFeedback.setText("Wrong answer / إجابة خاطئة");
            tvFeedback.setTextColor(Color.parseColor("#C62828"));
        }

        tvExplanation.setText(q.getExplanation());
        tvFeedback.setVisibility(View.VISIBLE);
        tvExplanation.setVisibility(View.VISIBLE);

        btnNext.setText(currentIndex == questions.size() - 1 ? "Finish" : "Next");
        btnNext.setVisibility(View.VISIBLE);
    }

    private void setColor(Button b, String color) {
        b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(color)));
        b.setTextColor(Color.WHITE);
    }

    private void goNext() {
        currentIndex++;
        if (currentIndex < questions.size()) {
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    // save the result in the database, then open the result screen
    private void finishQuiz() {
        btnNext.setEnabled(false);
        tvFeedback.setVisibility(View.GONE);
        tvExplanation.setVisibility(View.GONE);
        for (Button b : options) b.setVisibility(View.GONE);
        tvQuestion.setText("Calculating score...");

        final int finalScore = score;
        final int total = questions.size();

        executor.execute(() -> {
            try {
                QuizResult result = new QuizResult(
                        learnerId, learnerLevel, finalScore, total, System.currentTimeMillis());
                database.quizResultDao().insertResult(result);
            } catch (Exception e) {
                // even if saving fails, the learner still sees the score
            }
            runOnUiThread(() -> {
                Intent intent = new Intent(QuizActivity.this, QuizResultActivity.class);
                intent.putExtra("score", finalScore);
                intent.putExtra("total", total);
                startActivity(intent);
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}