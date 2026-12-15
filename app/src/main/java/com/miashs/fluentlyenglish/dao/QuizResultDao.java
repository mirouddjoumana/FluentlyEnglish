package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.QuizResult;

import java.util.List;

@Dao
public interface QuizResultDao {

    @Insert
    long insertResult(QuizResult result);

    @Query("SELECT * FROM quiz_results WHERE learnerId = :learnerId ORDER BY date DESC")
    List<QuizResult> getResultsByLearner(int learnerId);
}