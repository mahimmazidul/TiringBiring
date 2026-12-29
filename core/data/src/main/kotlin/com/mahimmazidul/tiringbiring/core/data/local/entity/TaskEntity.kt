package com.mahimmazidul.tiringbiring.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = TaskEntity.TABLE_NAME,
    indices = [
        Index(value = ["due_at"]),
        Index(value = ["is_completed"]),
        Index(value = ["parent_task_id"]),
        Index(value = ["project_id"]),
    ],
)
@Serializable
data class TaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "due_at")
    val dueAt: Long?,
    @ColumnInfo(name = "priority")
    val priority: Int,
    @ColumnInfo(name = "project_id")
    val projectId: String?,
    @ColumnInfo(name = "parent_task_id")
    val parentTaskId: String?,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long?,
    @ColumnInfo(name = "sort_index")
    val sortIndex: Double,
    @ColumnInfo(name = "spent_millis", defaultValue = "0")
    val spentMillis: Long = 0,
    @ColumnInfo(name = "streak_count")
    val streakCount: Int,
    /** ISO day-of-week numbers, comma separated: "1,5" is Mondays and Fridays. Empty is one-off. */
    @ColumnInfo(name = "repeat_days", defaultValue = "''")
    val repeatDays: String = "",
    /**
     * The rules that are not weekdays: "every:3" is every third day and "cycle:3,2" is three days
     * on and two off. Empty means the row keeps whatever `repeat_days` says, which is how every
     * task written before this column existed reads.
     */
    @ColumnInfo(name = "repeat_rule", defaultValue = "''")
    val repeatRule: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "tasks"
    }
}
