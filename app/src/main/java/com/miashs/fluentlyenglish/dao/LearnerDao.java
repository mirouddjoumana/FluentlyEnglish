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

    @Query("UPDATE learners SET passwordHash = :hash, passwordSalt = :salt WHERE id = :id")
    int updatePassword(int id, String hash, String salt);

    @Update
    int updateLearner(Learner learner);

    @Query("DELETE FROM learners WHERE id = :id")
    int deleteById(int id);

    @Query("UPDATE learners SET name = :name, age = :age, level = :level WHERE id = :id")
    int updateProfile(int id, String name, int age, String level);
}