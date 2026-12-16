package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.Word;

import java.util.List;

@Dao
public interface WordDao {

    @Insert
    void insertAll(List<Word> words);

    @Query("SELECT COUNT(*) FROM words")
    int getWordsCount();

    @Query("SELECT * FROM words ORDER BY term ASC")
    List<Word> getAllWords();

    @Query("SELECT * FROM words WHERE level = :level ORDER BY term ASC")
    List<Word> getWordsByLevel(String level);

    @Query("SELECT * FROM words WHERE term LIKE '%' || :query || '%' OR translation LIKE '%' || :query || '%' ORDER BY term ASC")
    List<Word> searchWords(String query);

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    Word getWordById(int wordId);
}