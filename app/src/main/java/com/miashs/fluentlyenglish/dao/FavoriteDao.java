package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.FavoriteWord;
import com.miashs.fluentlyenglish.models.Word;

import java.util.List;

@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addFavorite(FavoriteWord favoriteWord);

    @Query("DELETE FROM favorite_words WHERE learnerId = :learnerId AND wordId = :wordId")
    void removeFavorite(int learnerId, int wordId);

    @Query("SELECT COUNT(*) FROM favorite_words WHERE learnerId = :learnerId AND wordId = :wordId")
    int isFavorite(int learnerId, int wordId);

    @Query("SELECT w.* FROM words w INNER JOIN favorite_words f ON w.id = f.wordId WHERE f.learnerId = :learnerId")
    List<Word> getFavoriteWordsForLearner(int learnerId);
}