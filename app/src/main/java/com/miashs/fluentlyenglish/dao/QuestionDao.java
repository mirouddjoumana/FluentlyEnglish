package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.Question;

import java.util.List;

@Dao
public interface QuestionDao {

    @Insert
    void insertQuestion(Question question);

    @Query("SELECT * FROM questions WHERE level = :level ORDER BY RANDOM() LIMIT 5")
    List<Question> getQuestionsByLevel(String level);

    @Query("SELECT * FROM questions WHERE type = :type ORDER BY RANDOM() LIMIT 5")
    List<Question> getQuestionsByType(String type);

    @Query("SELECT * FROM questions ORDER BY RANDOM() LIMIT 5")
    List<Question> getAllQuestions();

    @Query("SELECT COUNT(*) FROM questions")
    int getQuestionCount();
}