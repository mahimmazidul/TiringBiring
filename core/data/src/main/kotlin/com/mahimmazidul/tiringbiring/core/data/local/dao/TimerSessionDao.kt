package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerSessionDao {

    @Query("SELECT * FROM timer_sessions ORDER BY ended_at DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TimerSessionEntity>>

    @Query("SELECT * FROM timer_sessions WHERE ended_at >= :sinceMillis ORDER BY ended_at DESC")
    fun observeSince(sinceMillis: Long): Flow<List<TimerSessionEntity>>

        @Query("SELECT * FROM timer_sessions")
    suspend fun listAll(): List<TimerSessionEntity>

    @Upsert
    suspend fun upsertAll(entities: List<TimerSessionEntity>)

    @Upsert
    suspend fun upsert(entity: TimerSessionEntity)
}
