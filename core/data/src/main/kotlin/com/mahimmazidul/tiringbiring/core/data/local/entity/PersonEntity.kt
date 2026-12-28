package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = PersonEntity.TABLE_NAME,
    indices = [Index(value = ["birthday_month", "birthday_day"]), Index(value = ["is_archived"])],
)
@Serializable
data class PersonEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "relationship")
    val relationship: String?,
    @ColumnInfo(name = "birthday_month")
    val birthdayMonth: Int?,
    @ColumnInfo(name = "birthday_day")
    val birthdayDay: Int?,
    @ColumnInfo(name = "birth_year")
    val birthYear: Int?,
    @ColumnInfo(name = "anniversary_month")
    val anniversaryMonth: Int? = null,
    @ColumnInfo(name = "anniversary_day")
    val anniversaryDay: Int? = null,
    @ColumnInfo(name = "anniversary_year")
    val anniversaryYear: Int? = null,
    @ColumnInfo(name = "anniversary_label")
    val anniversaryLabel: String? = null,
    @ColumnInfo(name = "last_contacted_at")
    val lastContactedAt: Long?,
    @ColumnInfo(name = "contact_cadence_days")
    val contactCadenceDays: Int?,
    @ColumnInfo(name = "accent")
    val accent: String,
    @ColumnInfo(name = "photo_path")
    val photoPath: String? = null,
    @ColumnInfo(name = "notes")
    val notes: String?,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "people"
    }
}
