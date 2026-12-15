package com.miashs.fluentlyenglish;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Question;
import com.miashs.fluentlyenglish.utils.QuestionSeeder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExercisesActivity extends AppCompatActivity {

    private ScrollView scrollView;
    private TextView tvProgress, tvQuestion, tvFeedback, tvExplanation, tvLessonTitle, tvLessonRule;
    private ProgressBar progressBar;
    private final Button[] options = new Button[4];
    private Button btnNext;

    private Button btnCatGrammar, btnCatCulture, btnCatVocabulary, btnCatSyntax;

    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private boolean answered = false;
    private String currentTopic = "grammar";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercises);

        scrollView = findViewById(R.id.scrollView);
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvExplanation = findViewById(R.id.tvExplanation);
        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        tvLessonRule = findViewById(R.id.tvLessonRule);

        progressBar = findViewById(R.id.progressBar);
        btnNext = findViewById(R.id.btnNext);
        options[0] = findViewById(R.id.btnOption1);
        options[1] = findViewById(R.id.btnOption2);
        options[2] = findViewById(R.id.btnOption3);
        options[3] = findViewById(R.id.btnOption4);

        btnCatGrammar = findViewById(R.id.btnCatGrammar);
        btnCatCulture = findViewById(R.id.btnCatCulture);
        btnCatVocabulary = findViewById(R.id.btnCatVocabulary);
        btnCatSyntax = findViewById(R.id.btnCatSyntax);

        Button btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        database = AppDatabase.getDatabase(getApplicationContext());

        for (int i = 0; i < 4; i++) {
            final int chosen = i + 1;
            options[i].setOnClickListener(v -> checkAnswer(chosen));
        }
        btnNext.setOnClickListener(v -> goNext());

        btnCatGrammar.setOnClickListener(v -> selectTopic("grammar"));
        btnCatCulture.setOnClickListener(v -> selectTopic("culture"));
        btnCatVocabulary.setOnClickListener(v -> selectTopic("vocabulary"));
        btnCatSyntax.setOnClickListener(v -> selectTopic("syntax"));

        selectTopic("grammar");
    }

    private void selectTopic(String topic) {
        this.currentTopic = topic;
        updateCategoryButtonsUI();
        updateLessonCard(topic);
        loadQuestions(topic);
    }

    private void updateCategoryButtonsUI() {
        resetCategoryButton(btnCatGrammar);
        resetCategoryButton(btnCatCulture);
        resetCategoryButton(btnCatVocabulary);
        resetCategoryButton(btnCatSyntax);

        Button active = btnCatGrammar;
        if ("culture".equals(currentTopic)) active = btnCatCulture;
        else if ("vocabulary".equals(currentTopic)) active = btnCatVocabulary;
        else if ("syntax".equals(currentTopic)) active = btnCatSyntax;

        active.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3F51B5")));
        active.setTextColor(Color.WHITE);
    }

    private void resetCategoryButton(Button btn) {
        btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
        btn.setTextColor(Color.parseColor("#333333"));
    }

    private void updateLessonCard(String topic) {
        switch (topic) {
            case "grammar":
                tvLessonTitle.setText("📘 قسم القواعد والدروس - English Grammar & Tenses");
                tvLessonRule.setText("• Present Simple: Habits & facts (Subject + Verb-s/es).\n" +
                        "• Past Simple: Completed past actions (Subject + V2 / -ed).\n" +
                        "• Present Perfect: Past action connected to present (have/has + V3).\n" +
                        "• Passive Voice: Object + was/were/is + V3.");
                break;
            case "culture":
                tvLessonTitle.setText("🌍 قسم الثقافة العامة والمعلومات - General Knowledge");
                tvLessonRule.setText("• Practice your English comprehension with real-world facts!\n" +
                        "• Read questions about science, capitals, history, and geography.\n" +
                        "• Expand both your English vocabulary and general world knowledge.");
                break;
            case "vocabulary":
                tvLessonTitle.setText("🔤 قسم المفردات والمصطلحات - Vocabulary & Idioms");
                tvLessonRule.setText("• Learn new English words, synonyms (مرادفات), and antonyms (أضداد).\n" +
                        "• Master common English idioms (مصطلحات شعبية) like 'break the ice'.\n" +
                        "• Learn words used in professional and daily conversations.");
                break;
            case "syntax":
                tvLessonTitle.setText("✍️ قسم النحو وحروف الجر - Syntax & Prepositions");
                tvLessonRule.setText("• Prepositions: 'since' (starting point) vs 'for' (duration).\n" +
                        "• Fixed Expressions: 'interested in', 'look forward to'.\n" +
                        "• Articles: Use 'A' before consonants, 'An' before vowels (a, e, i, o, u).\n" +
                        "• Conjunctions: 'because' (reason), 'although' (contrast).");
                break;
        }
    }

    private void loadQuestions(String type) {
        tvQuestion.setText("Loading exercises...");
        for (Button b : options) b.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);

        executor.execute(() -> {
            try {
                QuestionSeeder.seedIfEmpty(database.questionDao());
                List<Question> result = database.questionDao().getQuestionsByType(type);
                if (result == null || result.isEmpty()) {
                    result = database.questionDao().getAllQuestions();
                }
                final List<Question> qList = result;
                runOnUiThread(() -> {
                    if (qList == null || qList.isEmpty()) {
                        tvQuestion.setText("No exercises available yet.");
                    } else {
                        questions = qList;
                        currentIndex = 0;
                        showQuestion();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        tvQuestion.setText("Could not load exercises. Please try again."));
            }
        });
    }

    private void showQuestion() {
        Question q = questions.get(currentIndex);
        answered = false;

        tvProgress.setText("Exercise " + (currentIndex + 1) + "/" + questions.size());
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

        btnNext.setVisibility(View.VISIBLE);
        btnNext.setEnabled(false);
        btnNext.setText("اختر إجابة للانتقال ➔");
        btnNext.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
    }

    private void checkAnswer(int chosen) {
        if (answered) return;
        answered = true;

        Question q = questions.get(currentIndex);
        int correct = q.getCorrectAnswer();

        for (Button b : options) b.setEnabled(false);

        setColor(options[correct - 1], "#4CAF50");
        if (chosen == correct) {
            tvFeedback.setText("Correct! / إجابة صحيحة! 👏");
            tvFeedback.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            setColor(options[chosen - 1], "#F44336");
            tvFeedback.setText("Not quite, check the explanation / إجابة خاطئة، راجع الشرح");
            tvFeedback.setTextColor(Color.parseColor("#C62828"));
        }

        tvExplanation.setText("💡 Explanation: " + q.getExplanation());
        tvFeedback.setVisibility(View.VISIBLE);
        tvExplanation.setVisibility(View.VISIBLE);

        btnNext.setEnabled(true);
        btnNext.setText(currentIndex == questions.size() - 1 ? "Finish Category Exercises 🎉" : "Next Exercise ➔");
        btnNext.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3F51B5")));

        if (scrollView != null) {
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        }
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
            tvProgress.setText("Done!");
            tvQuestion.setText("Category exercises completed! Great job! 🎉");
            for (Button b : options) b.setVisibility(View.GONE);
            tvFeedback.setVisibility(View.GONE);
            tvExplanation.setVisibility(View.GONE);
            btnNext.setEnabled(true);
            btnNext.setText("Close & Return Home 🏠");
            btnNext.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3F51B5")));
            btnNext.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
