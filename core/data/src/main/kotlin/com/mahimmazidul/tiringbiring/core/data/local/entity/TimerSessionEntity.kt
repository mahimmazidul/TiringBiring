package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = TimerSessionEntity.TABLE_NAME,
    indices = [Index(value = ["ended_at"])],
)
@Serializable
data class TimerSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "phase")
    val phase: String,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "ended_at")
    val endedAt: Long,
    @ColumnInfo(name = "planned_millis")
    val plannedMillis: Long,
    @ColumnInfo(name = "actual_millis")
    val actualMillis: Long,
    @ColumnInfo(name = "was_completed")
    val wasCompleted: Boolean,
) {
    companion object {
        const val TABLE_NAME = "timer_sessions"
    }
}
