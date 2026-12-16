package com.miashs.fluentlyenglish.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.miashs.fluentlyenglish.dao.LearnerDao;
import com.miashs.fluentlyenglish.dao.LessonDao;
import com.miashs.fluentlyenglish.dao.QuestionDao;
import com.miashs.fluentlyenglish.dao.QuizResultDao;
import com.miashs.fluentlyenglish.dao.ChatDao;
import com.miashs.fluentlyenglish.dao.WordDao;
import com.miashs.fluentlyenglish.dao.FavoriteDao;

import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.models.Lesson;
import com.miashs.fluentlyenglish.models.Question;
import com.miashs.fluentlyenglish.models.QuizResult;
import com.miashs.fluentlyenglish.models.ChatHistory;
import com.miashs.fluentlyenglish.models.Word;
import com.miashs.fluentlyenglish.models.FavoriteWord;

@Database(
        entities = {
                Learner.class,
                Question.class,
                QuizResult.class,
                Lesson.class,
                ChatHistory.class,
                Word.class,
                FavoriteWord.class
        },
        version = 7,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract LearnerDao learnerDao();
    public abstract QuestionDao questionDao();
    public abstract QuizResultDao quizResultDao();
    public abstract LessonDao lessonDao();
    public abstract ChatDao chatDao();
    public abstract WordDao wordDao();
    public abstract FavoriteDao favoriteDao();

    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS chat_history (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "message TEXT, " +
                            "sender TEXT, " +
                            "timestamp INTEGER NOT NULL)"
            );
        }
    };

    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "fluently_english_database"
                            )
                            .addMigrations(MIGRATION_5_6)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static AppDatabase getInstance(Context context) {
        return getDatabase(context);
    }
}