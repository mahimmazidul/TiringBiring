package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.VoiceNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceNoteDao {

    @Query("SELECT * FROM voice_notes WHERE task_id = :taskId ORDER BY created_at DESC")
    fun observeForTask(taskId: String): Flow<List<VoiceNoteEntity>>

    @Query("SELECT * FROM voice_notes WHERE task_id = :taskId ORDER BY created_at DESC")
    suspend fun listForTask(taskId: String): List<VoiceNoteEntity>

    @Upsert
    suspend fun upsert(entity: VoiceNoteEntity)

    @Query("DELETE FROM voice_notes WHERE id = :noteId")
    suspend fun deleteById(noteId: String)
}
