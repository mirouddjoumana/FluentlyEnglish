package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "words")
public class Word {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String term;
    public String translation;
    public String example;
    public String level;

    public Word() {} // مطلوب لـ Room

    public Word(String term, String translation, String example, String level) {
        this.term = term;
        this.translation = translation;
        this.example = example;
        this.level = level;
    }
}