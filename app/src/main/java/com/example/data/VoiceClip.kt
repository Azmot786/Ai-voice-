package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voice_clips")
data class VoiceClip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val scriptText: String,
    val voiceId: String,
    val languageCode: String,
    val styleId: String,
    val filePath: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
