package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import kotlinx.serialization.Serializable

/** One tick: this habit, that day. The day is an ISO date so a week's dots are one query. */
@Entity(
    tableName = HabitCheckEntity.TABLE_NAME,
    primaryKeys = ["habit_id", "day"],
    indices = [Index(value = ["day"])],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
@Serializable
data class HabitCheckEntity(
    @ColumnInfo(name = "habit_id")
    val habitId: String,
    @ColumnInfo(name = "day")
    val day: String,
) {
    companion object {
        const val TABLE_NAME = "habit_checks"
    }
}
