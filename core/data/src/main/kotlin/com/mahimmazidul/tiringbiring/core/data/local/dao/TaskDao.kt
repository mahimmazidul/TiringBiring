package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE parent_task_id IS NULL ORDER BY is_completed ASC, sort_index ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query(
        "SELECT * FROM tasks WHERE parent_task_id IS NOT NULL " +
            "ORDER BY is_completed ASC, sort_index ASC",
    )
    fun observeSubtasks(): Flow<List<TaskEntity>>

    /** Finished work, newest stamp first — the Done page's whole read. */
    @Query(
        "SELECT * FROM tasks WHERE is_completed = 1 ORDER BY completed_at DESC",
    )
    fun observeCompleted(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun observeById(taskId: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun findById(taskId: String): TaskEntity?

    @Query("SELECT * FROM tasks")
    suspend fun listAll(): List<TaskEntity>

    @Upsert
    suspend fun upsert(entity: TaskEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TaskEntity>)

    @Query(
        "UPDATE tasks SET spent_millis = spent_millis + :millis, updated_at = :updatedAt " +
            "WHERE id = :taskId",
    )
    suspend fun addSpentTime(taskId: String, millis: Long, updatedAt: Long)

    @Query(
        "UPDATE tasks SET is_completed = :completed, completed_at = :completedAt, updated_at = :updatedAt " +
            "WHERE id = :taskId",
    )
    suspend fun setCompleted(
        taskId: String,
        completed: Boolean,
        completedAt: Long?,
        updatedAt: Long,
    )

    @Query("DELETE FROM tasks WHERE id IN (:taskIds)")
    suspend fun deleteByIds(taskIds: List<String>)

    @Query("UPDATE tasks SET sort_index = :sortIndex, updated_at = :updatedAt WHERE id = :taskId")
    suspend fun updateSortIndex(taskId: String, sortIndex: Double, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int
}
