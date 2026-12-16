package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.adapters.WordAdapter;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Word;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VocabularyActivity extends AppCompatActivity {

    private RecyclerView rvWords;
    private Spinner spinnerLevel;
    private EditText etSearchWord;
    private TextView tvEmptyState;
    private Button btnOpenFavorites;
    private WordAdapter adapter;
    private AppDatabase db;
    private ExecutorService executor;
    private final String[] levels = {"Select Level...", "A1", "A2", "B1", "B2", "All Words"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vocabulary);

        rvWords = findViewById(R.id.rvWords);
        spinnerLevel = findViewById(R.id.spinnerLevel);
        etSearchWord = findViewById(R.id.etSearchWord);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnOpenFavorites = findViewById(R.id.btnOpenFavorites);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        rvWords.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WordAdapter(new ArrayList<>(), word -> {
            Intent intent = new Intent(VocabularyActivity.this, WordDetailActivity.class);
            intent.putExtra("WORD_ID", word.id);
            startActivity(intent);
        });
        rvWords.setAdapter(adapter);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                levels
        );
        spinnerLevel.setAdapter(spinnerAdapter);

        spinnerLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = levels[position];
                if (selected.equals("Select Level...")) {
                    if (etSearchWord.getText().toString().trim().isEmpty()) {
                        showEmptyMessage("Type a word above to search, or choose a level (A1 - B2) to browse.");
                    }
                } else {
                    etSearchWord.setText("");
                    loadWordsByLevel(selected);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etSearchWord.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    String selectedLevel = levels[spinnerLevel.getSelectedItemPosition()];
                    if (selectedLevel.equals("Select Level...")) {
                        showEmptyMessage("Type a word above to search, or choose a level (A1 - B2) to browse.");
                    } else {
                        loadWordsByLevel(selectedLevel);
                    }
                } else {
                    searchWords(query);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnOpenFavorites.setOnClickListener(v ->
                startActivity(new Intent(VocabularyActivity.this, FavoritesActivity.class)));

        seedInitialWords();
    }

    private void showEmptyMessage(String message) {
        adapter.updateList(new ArrayList<>());
        rvWords.setVisibility(View.GONE);
        tvEmptyState.setText(message);
        tvEmptyState.setVisibility(View.VISIBLE);
    }

    private void showWordList(List<Word> words) {
        if (words == null || words.isEmpty()) {
            showEmptyMessage("No matching words found.");
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvWords.setVisibility(View.VISIBLE);
            adapter.updateList(words);
        }
    }

    private void seedInitialWords() {
        executor.execute(() -> {
            try {
                if (db.wordDao().getWordsCount() == 0) {
                    List<Word> initialWords = Arrays.asList(
                            new Word("Hello", "مرحباً", "Hello, how are you?", "A1"),
                            new Word("Book", "كتاب", "I am reading a good book.", "A1"),
                            new Word("Friend", "صديق", "She is my best friend.", "A1"),
                            new Word("Water", "ماء", "Please drink enough water every day.", "A1"),
                            new Word("Learn", "يتعلم", "I want to learn English.", "A1"),
                            new Word("Family", "عائلة", "My family lives in a big house.", "A1"),
                            new Word("Morning", "صباح", "Good morning! Did you sleep well?", "A1"),
                            new Word("School", "مدرسة", "The children go to school by bus.", "A1"),
                            new Word("Happy", "سعيد", "I am very happy to see you.", "A1"),
                            new Word("Time", "وقت", "What time is the meeting?", "A1"),
                            new Word("Journey", "رحلة", "Life is a long journey.", "A2"),
                            new Word("Improve", "يحسّن", "Practice helps improve your English.", "A2"),
                            new Word("Decision", "قرار", "Making a good decision takes time.", "A2"),
                            new Word("Experience", "تجربة / خبرة", "Traveling gives you great experience.", "A2"),
                            new Word("Prepare", "يستعد / يجهز", "We need to prepare for the exam.", "A2"),
                            new Word("Advice", "نصيحة", "My teacher gave me useful advice.", "A2"),
                            new Word("Weather", "طقس", "The weather is sunny and warm today.", "A2"),
                            new Word("Healthy", "صحي", "Eating vegetables keeps you healthy.", "A2"),
                            new Word("Remember", "يتذكر", "Please remember to lock the door.", "A2"),
                            new Word("Explain", "يشرح", "Can you explain this word to me?", "A2"),
                            new Word("Achieve", "يحقق", "She worked hard to achieve her goals.", "B1"),
                            new Word("Reliable", "موثوق", "He is a very reliable friend.", "B1"),
                            new Word("Opportunity", "فرصة", "This job is a great opportunity.", "B1"),
                            new Word("Challenge", "تحدي", "Learning a new language is a fun challenge.", "B1"),
                            new Word("Environment", "بيئة", "We must protect our environment.", "B1"),
                            new Word("Confident", "واثق من نفسه", "She feels confident before the interview.", "B1"),
                            new Word("Solution", "حل", "We need to find a quick solution.", "B1"),
                            new Word("Independent", "مستقل", "Living alone makes you more independent.", "B1"),
                            new Word("Encourage", "يشجع", "Good teachers always encourage their students.", "B1"),
                            new Word("Significant", "مهم / ملحوظ", "There has been a significant improvement.", "B1"),
                            new Word("Ephemeral", "عابر / قصير الأمد", "Fame in social media is often ephemeral.", "B2"),
                            new Word("Resilient", "مرن / صامد", "Children are often very resilient.", "B2"),
                            new Word("Inevitable", "حتمي / لا مفر منه", "Change is an inevitable part of life.", "B2"),
                            new Word("Eloquent", "فصيح / بليغ", "She gave an eloquent speech.", "B2"),
                            new Word("Ambiguous", "غامض", "His answer was intentionally ambiguous.", "B2"),
                            new Word("Perseverance", "مثابرة", "Success requires hard work and perseverance.", "B2"),
                            new Word("Comprehensive", "شامل", "The book offers a comprehensive guide to grammar.", "B2"),
                            new Word("Pragmatic", "عملي / واقعي", "We need a pragmatic approach to this problem.", "B2"),
                            new Word("Meticulous", "دقيق جداً", "She is meticulous about every detail.", "B2"),
                            new Word("Ubiquitous", "واسع الانتشار", "Smartphones have become ubiquitous nowadays.", "B2")
                    );
                    db.wordDao().insertAll(initialWords);
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error initializing words", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void loadWordsByLevel(String level) {
        executor.execute(() -> {
            try {
                List<Word> words = level.equals("All Words")
                        ? db.wordDao().getAllWords()
                        : db.wordDao().getWordsByLevel(level);
                runOnUiThread(() -> showWordList(words));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Failed to load words", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void searchWords(String query) {
        executor.execute(() -> {
            try {
                List<Word> results = db.wordDao().searchWords(query);
                runOnUiThread(() -> showWordList(results));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Search error", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) executor.shutdown();
    }
}