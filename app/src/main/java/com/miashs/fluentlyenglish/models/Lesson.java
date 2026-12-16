package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Lesson = one English lesson stored in the database.
 *
 * @Entity tells Room: "create a table called 'lessons' from this class".
 * Every field of the class becomes a column of the table.
 */
@Entity(tableName = "lessons")
public class Lesson {

    // The id is generated automatically (1, 2, 3, ...)
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String level;      // "A1", "A2", "B1" or "B2"
    private String title;      // e.g. "Greetings and Introductions"
    private String content;    // the full text of the lesson
    private int orderNumber;   // used to sort the lessons inside one level
    private String videoUrl;   // link of the explanation video (YouTube)

    public Lesson(String level, String title, String content, int orderNumber, String videoUrl) {
        this.level = level;
        this.title = title;
        this.content = content;
        this.orderNumber = orderNumber;
        this.videoUrl = videoUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLevel() {
        return level;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public String getVideoUrl() {
        return videoUrl;
    }
}
