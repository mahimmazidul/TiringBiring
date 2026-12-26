package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE is_completed = 0 ORDER BY remind_at ASC")
    fun observeUpcoming(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY remind_at DESC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders")
    suspend fun listAll(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :reminderId")
    suspend fun findById(reminderId: String): ReminderEntity?

        @Upsert
    suspend fun upsertAll(entities: List<ReminderEntity>)

    @Upsert
    suspend fun upsert(entity: ReminderEntity)

    @Query("UPDATE reminders SET is_completed = :completed, updated_at = :updatedAt WHERE id = :reminderId")
    suspend fun setCompleted(reminderId: String, completed: Boolean, updatedAt: Long)

    @Query("DELETE FROM reminders WHERE id = :reminderId")
    suspend fun deleteById(reminderId: String)
}
