package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions")
public class Question {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String level;        // A1, A2, B1, B2
    private String type;         // grammar or vocabulary
    private String text;
    private String option1;
    private String option2;
    private String option3;
    private String option4;
    private int correctAnswer;   // 1, 2, 3 or 4
    private String explanation;

    public Question(String level, String type, String text,
                    String option1, String option2,
                    String option3, String option4,
                    int correctAnswer, String explanation) {
        this.level = level;
        this.type = type;
        this.text = text;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLevel() { return level; }
    public String getType() { return type; }
    public String getText() { return text; }
    public String getOption1() { return option1; }
    public String getOption2() { return option2; }
    public String getOption3() { return option3; }
    public String getOption4() { return option4; }
    public int getCorrectAnswer() { return correctAnswer; }
    public String getExplanation() { return explanation; }
}