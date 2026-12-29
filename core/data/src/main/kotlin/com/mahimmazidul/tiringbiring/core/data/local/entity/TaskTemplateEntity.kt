package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** A task shape worth writing again: same words, same note, same priority. */
@Entity(tableName = TaskTemplateEntity.TABLE_NAME)
@Serializable
data class TaskTemplateEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "notes")
    val notes: String?,
    @ColumnInfo(name = "priority")
    val priority: Int,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
) {
    companion object {
        const val TABLE_NAME = "task_templates"
    }
}
