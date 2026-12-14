package com.miashs.fluentlyenglish.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.miashs.fluentlyenglish.dao.LearnerDao;
import com.miashs.fluentlyenglish.models.Learner;

@Database(
        entities = {Learner.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract LearnerDao learnerDao();

    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "fluently_english_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}