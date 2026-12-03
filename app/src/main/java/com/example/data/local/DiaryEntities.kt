package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val moodToken: String,
    val wallpaperId: Int,
    val isChatMessage: Boolean = false,
    val isPinned: Boolean = false,
    val reactions: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_emojis")
data class CustomEmojiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val baseShape: String,
    val expression: String,
    val accessory: String,
    val palette: String,
    val createdAt: Long = System.currentTimeMillis(),
)
