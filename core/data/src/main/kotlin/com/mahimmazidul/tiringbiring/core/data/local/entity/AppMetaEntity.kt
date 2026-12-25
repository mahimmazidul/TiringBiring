package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = AppMetaEntity.TABLE_NAME)
data class AppMetaEntity(
    @PrimaryKey
    @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "value")
    val value: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "app_meta"
        const val KEY_QUOTES_IMPORTED = "quotes_imported"
        const val KEY_SCHEMA_BOOTSTRAPPED_AT = "schema_bootstrapped_at"
    }
}
