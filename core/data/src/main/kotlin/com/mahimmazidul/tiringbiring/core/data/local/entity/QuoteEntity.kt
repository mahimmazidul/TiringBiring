package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = QuoteEntity.TABLE_NAME,
    indices = [Index(value = ["is_favourite"]), Index(value = ["is_daily_rotation"])],
)
@Serializable
data class QuoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "author")
    val author: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "is_daily_rotation")
    val isDailyRotation: Boolean,
    @ColumnInfo(name = "is_favourite")
    val isFavourite: Boolean,
) {
    companion object {
        const val TABLE_NAME = "quotes"
    }
}
