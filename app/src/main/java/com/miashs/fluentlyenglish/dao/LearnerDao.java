package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.miashs.fluentlyenglish.models.Learner;

@Dao
public interface LearnerDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertLearner(Learner learner);

    @Query("SELECT * FROM learners WHERE email = :email LIMIT 1")
    Learner getLearnerByEmail(String email);

    @Query("SELECT * FROM learners WHERE id = :id LIMIT 1")
    Learner getLearnerById(int id);

    @Query("SELECT COUNT(*) FROM learners")
    int getLearnerCount();

    @Update
    void updateLearner(Learner learner);

    // ForgotPassword
    @Query("UPDATE learners SET passwordHash = :hash, passwordSalt = :salt WHERE id = :id")
    void updatePassword(int id, String hash, String salt);
}
