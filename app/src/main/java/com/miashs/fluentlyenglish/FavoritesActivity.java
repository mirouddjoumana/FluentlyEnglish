package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.adapters.WordAdapter;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Word;
import com.miashs.fluentlyenglish.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private TextView tvEmptyFavorites;
    private ImageButton btnBackFavorites;
    private WordAdapter adapter;
    private AppDatabase db;
    private ExecutorService executor;
    private int currentLearnerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        btnBackFavorites = findViewById(R.id.btnBackFavorites);
        rvFavorites = findViewById(R.id.rvFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);

        currentLearnerId = new SessionManager(this).getLearnerId();

        btnBackFavorites.setOnClickListener(v -> finish());

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WordAdapter(new ArrayList<>(), word -> {
            Intent intent = new Intent(FavoritesActivity.this, WordDetailActivity.class);
            intent.putExtra("WORD_ID", word.id);
            startActivity(intent);
        });

        adapter.setOnDeleteClickListener(this::removeFavoriteWord);
        rvFavorites.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        if (currentLearnerId <= 0) {
            tvEmptyFavorites.setVisibility(View.VISIBLE);
            rvFavorites.setVisibility(View.GONE);
            return;
        }

        executor.execute(() -> {
            try {
                List<Word> favs = db.favoriteDao().getFavoriteWordsForLearner(currentLearnerId);
                runOnUiThread(() -> {
                    if (favs == null || favs.isEmpty()) {
                        tvEmptyFavorites.setVisibility(View.VISIBLE);
                        rvFavorites.setVisibility(View.GONE);
                    } else {
                        tvEmptyFavorites.setVisibility(View.GONE);
                        rvFavorites.setVisibility(View.VISIBLE);
                        adapter.updateList(favs);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error loading favorites", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void removeFavoriteWord(Word word) {
        executor.execute(() -> {
            try {
                db.favoriteDao().removeFavorite(currentLearnerId, word.id);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Removed \"" + word.term + "\"", Toast.LENGTH_SHORT).show();
                    loadFavorites();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Failed to remove word", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) executor.shutdown();
    }
}