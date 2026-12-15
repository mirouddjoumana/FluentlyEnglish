package com.miashs.fluentlyenglish.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.miashs.fluentlyenglish.dao.LearnerDao;
import com.miashs.fluentlyenglish.dao.QuestionDao;
import com.miashs.fluentlyenglish.dao.QuizResultDao;
// import com.miashs.fluentlyenglish.dao.WordDao;
// import com.miashs.fluentlyenglish.dao.LessonDao;
// import com.miashs.fluentlyenglish.dao.FavoriteDao;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.models.Question;
import com.miashs.fluentlyenglish.models.QuizResult;
// import com.miashs.fluentlyenglish.models.Word;
// import com.miashs.fluentlyenglish.models.Lesson;
// import com.miashs.fluentlyenglish.models.FavoriteWord;

@Database(
        entities = {
                Learner.class,        // Person 1
                Question.class,       // mine
                QuizResult.class      // mine
                // , Word.class, Lesson.class, FavoriteWord.class   // teammates
        },
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract LearnerDao learnerDao();
    public abstract QuestionDao questionDao();
    public abstract QuizResultDao quizResultDao();
    // public abstract WordDao wordDao();
    // public abstract LessonDao lessonDao();
    // public abstract FavoriteDao favoriteDao();

    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "fluently_english_database"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}