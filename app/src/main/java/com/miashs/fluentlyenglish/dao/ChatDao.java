package com.miashs.fluentlyenglish.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.miashs.fluentlyenglish.models.ChatHistory;

import java.util.List;

@Dao
public interface ChatDao {

    @Insert
    void insertMessage(ChatHistory message);

    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    List<ChatHistory> getAllMessages();

    @Query("DELETE FROM chat_history")
    void deleteAllMessages();
}