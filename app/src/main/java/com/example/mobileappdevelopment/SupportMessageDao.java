package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SupportMessageDao {

    @Insert
    long insertMessage(SupportMessage message);

    @Query("SELECT * FROM support_messages WHERE userId = :userId ORDER BY timestamp ASC")
    List<SupportMessage> getMessagesByUser(int userId);

    @Query("SELECT * FROM support_messages WHERE userId = :userId AND isFromUser = 0 AND isRead = 0 ORDER BY timestamp ASC")
    List<SupportMessage> getUnreadSupportMessages(int userId);

    @Query("UPDATE support_messages SET isRead = 1 WHERE userId = :userId AND isFromUser = 0 AND isRead = 0")
    void markAllSupportMessagesAsRead(int userId);

    @Query("DELETE FROM support_messages WHERE userId = :userId")
    void deleteMessagesByUser(int userId);
}