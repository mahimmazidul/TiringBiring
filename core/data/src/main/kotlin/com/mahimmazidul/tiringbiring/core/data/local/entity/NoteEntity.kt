package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * A line about the day, and the day it belongs to.
 *
 * [day] is an ISO date (`2026-12-31`) rather than a millisecond stamp because a note belongs to a
 * day, not to an instant: "clear the days before today" is a string comparison in SQL, and a note
 * written at 23:59 keeps its own day after the clock rolls over. [createdAt] still holds the moment,
 * so a list can be ordered by when it was written inside that day.
 */
@Entity(
    tableName = NoteEntity.TABLE_NAME,
    indices = [Index(value = ["day"])],
)
@Serializable
data class NoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "day")
    val day: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "notes"
    }
}
