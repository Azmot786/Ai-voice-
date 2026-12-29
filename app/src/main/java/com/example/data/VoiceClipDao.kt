package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceClipDao {
    @Query("SELECT * FROM voice_clips ORDER BY createdAt DESC")
    fun observeAllClips(): Flow<List<VoiceClip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: VoiceClip): Long

    @Query("UPDATE voice_clips SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM voice_clips WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM voice_clips")
    suspend fun getAllOnce(): List<VoiceClip>

    @Query("DELETE FROM voice_clips")
    suspend fun deleteAll()
}
