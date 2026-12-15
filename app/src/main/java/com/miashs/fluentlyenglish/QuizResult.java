package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResult {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int learnerId;
    private String level;
    private int score;
    private int total;
    private long date;

    public QuizResult(int learnerId, String level, int score, int total, long date) {
        this.learnerId = learnerId;
        this.level = level;
        this.score = score;
        this.total = total;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getLearnerId() { return learnerId; }
    public String getLevel() { return level; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public long getDate() { return date; }
}