package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;

@Entity(tableName = "favorite_words", primaryKeys = {"learnerId", "wordId"})
public class FavoriteWord {
    public int learnerId;
    public int wordId;

    public FavoriteWord(int learnerId, int wordId) {
        this.learnerId = learnerId;
        this.wordId = wordId;
    }
}