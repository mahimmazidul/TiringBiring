package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitCheckEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE is_archived = 0 ORDER BY sort_index ASC, created_at ASC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_checks WHERE day >= :since")
    fun observeChecks(since: String): Flow<List<HabitCheckEntity>>

    @Upsert
    suspend fun upsert(entity: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteById(habitId: String)

    @Upsert
    suspend fun tick(entity: HabitCheckEntity)

    @Query("DELETE FROM habit_checks WHERE habit_id = :habitId AND day = :day")
    suspend fun untick(habitId: String, day: String)
}
