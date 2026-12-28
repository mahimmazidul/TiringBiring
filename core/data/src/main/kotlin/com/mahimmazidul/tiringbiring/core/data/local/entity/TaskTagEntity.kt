package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import kotlinx.serialization.Serializable

/** One tag on one task. A row, not a list in a column, so renaming a tag is one write. */
@Entity(
    tableName = TaskTagEntity.TABLE_NAME,
    primaryKeys = ["task_id", "tag_id"],
    indices = [Index(value = ["tag_id"]), Index(value = ["task_id"])],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
@Serializable
data class TaskTagEntity(
    @ColumnInfo(name = "task_id")
    val taskId: String,
    @ColumnInfo(name = "tag_id")
    val tagId: String,
) {
    companion object {
        const val TABLE_NAME = "task_tags"
    }
}
