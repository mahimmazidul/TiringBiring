package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = HabitEntity.TABLE_NAME,
    indices = [Index(value = ["is_archived"])],
)
@Serializable
data class HabitEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "sort_index")
    val sortIndex: Double,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean,
    /** ISO day-of-week numbers, comma separated: "1,5" is Mondays and Fridays. Empty is every day. */
    @ColumnInfo(name = "days", defaultValue = "''")
    val days: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "habits"
    }
}
