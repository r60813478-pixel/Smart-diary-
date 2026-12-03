package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries WHERE isChatMessage = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun observeJournalEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE isChatMessage = 1 ORDER BY createdAt ASC")
    fun observeChatMessages(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): DiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DiaryEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("SELECT * FROM custom_emojis ORDER BY createdAt DESC")
    fun observeCustomEmojis(): Flow<List<CustomEmojiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomEmoji(emoji: CustomEmojiEntity): Long

    @Query("DELETE FROM custom_emojis WHERE id = :id")
    suspend fun deleteCustomEmojiById(id: Long)
}
