package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.adapters.WordAdapter;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.FavoriteWord;
import com.miashs.fluentlyenglish.models.Word;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WordDetailActivity extends AppCompatActivity {

    private TextView tvTerm, tvLevel, tvTranslation, tvExample;
    private ImageButton btnBackDetail, btnSpeak, btnSpeakExample, btnFavorite;
    private RecyclerView rvSimilarWords;
    private WordAdapter similarAdapter;

    private AppDatabase db;
    private ExecutorService executor;
    private TextToSpeech tts;
    private boolean isTtsReady = false;

    private Word currentWord;
    private boolean isFavorite = false;
    private int currentLearnerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_detail);

        btnBackDetail = findViewById(R.id.btnBackDetail);
        tvTerm = findViewById(R.id.tvTerm);
        tvLevel = findViewById(R.id.tvLevel);
        tvTranslation = findViewById(R.id.tvTranslation);
        tvExample = findViewById(R.id.tvExample);
        btnSpeak = findViewById(R.id.btnSpeak);
        btnSpeakExample = findViewById(R.id.btnSpeakExample);
        btnFavorite = findViewById(R.id.btnFavorite);
        rvSimilarWords = findViewById(R.id.rvSimilarWords);

        currentLearnerId = new SessionManager(this).getLearnerId();

        btnBackDetail.setOnClickListener(v -> finish());

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        rvSimilarWords.setLayoutManager(new LinearLayoutManager(this));
        similarAdapter = new WordAdapter(new ArrayList<>(), word -> {
            Intent intent = new Intent(WordDetailActivity.this, WordDetailActivity.class);
            intent.putExtra("WORD_ID", word.id);
            startActivity(intent);
            finish();
        });
        rvSimilarWords.setAdapter(similarAdapter);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.US);
                isTtsReady = (result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });

        int wordId = getIntent().getIntExtra("WORD_ID", -1);
        if (wordId != -1) {
            loadWordDetails(wordId);
        }

        btnSpeak.setOnClickListener(v -> speakText(currentWord != null ? currentWord.term : null));
        btnSpeakExample.setOnClickListener(v -> speakText(currentWord != null ? currentWord.example : null));
        btnFavorite.setOnClickListener(v -> toggleFavorite());
    }

    private void speakText(String text) {
        if (text == null || text.isEmpty()) return;
        if (isTtsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_UTTERANCE");
        } else {
            Toast.makeText(this, "Pronunciation engine not ready", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadWordDetails(int wordId) {
        executor.execute(() -> {
            try {
                currentWord = db.wordDao().getWordById(wordId);
                if (currentWord != null) {
                    isFavorite = currentLearnerId > 0
                            && db.favoriteDao().isFavorite(currentLearnerId, wordId) > 0;

                    List<Word> levelWords = db.wordDao().getWordsByLevel(currentWord.level);
                    List<Word> similar = new ArrayList<>();
                    for (Word w : levelWords) {
                        if (w.id != currentWord.id) similar.add(w);
                    }

                    runOnUiThread(() -> {
                        tvTerm.setText(currentWord.term);
                        tvLevel.setText("Level: " + currentWord.level);
                        tvTranslation.setText(currentWord.translation);
                        tvExample.setText("\"" + currentWord.example + "\"");
                        updateFavoriteIcon();
                        similarAdapter.updateList(similar);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error loading word details", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void toggleFavorite() {
        if (currentWord == null) return;

        if (currentLearnerId <= 0) {
            Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
            return;
        }

        btnFavorite.setEnabled(false);

        executor.execute(() -> {
            try {
                if (isFavorite) {
                    db.favoriteDao().removeFavorite(currentLearnerId, currentWord.id);
                    isFavorite = false;
                    runOnUiThread(() -> {
                        updateFavoriteIcon();
                        Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
                        btnFavorite.setEnabled(true);
                    });
                } else {
                    db.favoriteDao().addFavorite(new FavoriteWord(currentLearnerId, currentWord.id));
                    isFavorite = true;
                    runOnUiThread(() -> {
                        updateFavoriteIcon();
                        Toast.makeText(this, "Added to favorites ⭐", Toast.LENGTH_SHORT).show();
                        btnFavorite.setEnabled(true);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Database error", Toast.LENGTH_SHORT).show();
                    btnFavorite.setEnabled(true);
                });
            }
        });
    }

    private void updateFavoriteIcon() {
        btnFavorite.setImageResource(isFavorite
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (executor != null) executor.shutdown();
    }
}