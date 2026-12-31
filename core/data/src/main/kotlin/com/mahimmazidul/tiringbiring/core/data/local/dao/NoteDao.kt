package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

/**
 * The notes table. Everything is ordered the way the screen reads: the newest day first, and the
 * newest line inside that day first.
 */
@Dao
interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY day DESC, created_at DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE day = :day ORDER BY created_at DESC")
    fun observeDay(day: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun byId(noteId: String): NoteEntity?

    @Upsert
    suspend fun upsert(entity: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun delete(noteId: String)

    /** Everything written before [day], which is what "clear previous" means. */
    @Query("DELETE FROM notes WHERE day < :day")
    suspend fun deleteBefore(day: String): Int

    @Query("DELETE FROM notes")
    suspend fun deleteAll(): Int

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM notes WHERE day < :day")
    suspend fun countBefore(day: String): Int

    @Query("SELECT * FROM notes ORDER BY day ASC, created_at ASC")
    suspend fun listAll(): List<NoteEntity>

    @Upsert
    suspend fun upsertAll(entities: List<NoteEntity>)
}
