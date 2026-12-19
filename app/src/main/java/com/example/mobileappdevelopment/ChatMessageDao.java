package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ChatMessageDao {

    @Insert
    long insertMessage(ChatMessage message);

    // Get messages for a specific user and chat type
    @Query("SELECT * FROM chat_messages WHERE userId = :userId AND chatType = :chatType ORDER BY timestamp ASC")
    List<ChatMessage> getMessagesByUserAndType(int userId, String chatType);

    // For unread bot messages of a specific type
    @Query("SELECT * FROM chat_messages WHERE userId = :userId AND isFromUser = 0 AND isRead = 0 AND chatType = :chatType ORDER BY timestamp ASC")
    List<ChatMessage> getUnreadBotMessages(int userId, String chatType);

    // Mark as read for a specific type
    @Query("UPDATE chat_messages SET isRead = 1 WHERE userId = :userId AND isFromUser = 0 AND isRead = 0 AND chatType = :chatType")
    void markAllBotMessagesAsRead(int userId, String chatType);

    // Delete messages by user and type (optional)
    @Query("DELETE FROM chat_messages WHERE userId = :userId AND chatType = :chatType")
    void deleteMessagesByUserAndType(int userId, String chatType);

    // Legacy method for backward compatibility (if needed) - we won't use it
    @Query("DELETE FROM chat_messages WHERE userId = :userId")
    void deleteMessagesByUser(int userId);
}