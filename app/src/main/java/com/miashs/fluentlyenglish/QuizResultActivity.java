package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class QuizResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnRetry = findViewById(R.id.btnRetry);
        Button btnHome = findViewById(R.id.btnHome);
        Button btnTopHome = findViewById(R.id.btnTopHome);

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);

        tvScore.setText("Your score: " + score + "/" + total);

        int percent = total == 0 ? 0 : (score * 100) / total;
        if (percent >= 80) {
            tvMessage.setText("Excellent! 🌟");
        } else if (percent >= 50) {
            tvMessage.setText("Good job! Keep going 👍");
        } else {
            tvMessage.setText("Keep practicing, you will improve 💪");
        }

        btnRetry.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });
        btnHome.setOnClickListener(v -> finish());
        if (btnTopHome != null) {
            btnTopHome.setOnClickListener(v -> finish());
        }
    }
}