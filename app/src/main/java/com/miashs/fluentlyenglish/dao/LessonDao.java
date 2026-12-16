package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.Lesson;

import java.util.List;

/**
 * DAO = Data Access Object.
 * It contains the database operations (insert / select) for the lessons table.
 * We only write the method signatures and the SQL; Room writes the code for us.
 */
@Dao
public interface LessonDao {

    // Insert many lessons at once (used once, to fill the table the first time).
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<Lesson> lessons);

    // All lessons of one level (A1, A2, B1 or B2), in the right order.
    @Query("SELECT * FROM lessons WHERE level = :level ORDER BY orderNumber ASC")
    List<Lesson> getLessonsByLevel(String level);

    // One lesson, found by its id (used by the lesson detail screen).
    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    Lesson getLessonById(int id);

    // How many lessons exist (0 = the table is empty, we must fill it).
    @Query("SELECT COUNT(*) FROM lessons")
    int getLessonCount();
}
