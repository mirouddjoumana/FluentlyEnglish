package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnGrammar = findViewById(R.id.btnGrammar);
        Button btnVocabulary = findViewById(R.id.btnVocabulary);
        Button btnQuiz = findViewById(R.id.btnQuiz);
        Button btnProgress = findViewById(R.id.btnProgress);

        btnGrammar.setOnClickListener(v -> openExercises("grammar"));
        btnVocabulary.setOnClickListener(v -> openExercises("vocabulary"));
        btnQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, QuizActivity.class)));
        btnProgress.setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));
    }

    private void openExercises(String type) {
        Intent intent = new Intent(this, ExercisesActivity.class);
        intent.putExtra("type", type);   // tells Exercises which type to load
        startActivity(intent);
    }
}