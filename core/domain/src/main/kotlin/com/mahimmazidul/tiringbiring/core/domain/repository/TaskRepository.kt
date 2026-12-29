package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    fun observeTasks(): Flow<List<Task>>

    /** The tasks that hang off another one, as flat rows; the screen does the grouping. */
    fun observeSubtasks(): Flow<List<Task>>

    /** Everything that has been ticked off, most recent first: the record of what you did. */
    fun observeCompleted(): Flow<List<Task>>

    fun observeTask(taskId: String): Flow<Task?>

    suspend fun findTask(taskId: String): Task?

    suspend fun upsert(task: Task)

    suspend fun upsertAll(tasks: List<Task>)

    suspend fun setCompleted(taskId: String, completedAt: Instant?)

    /** Books focused time against a task; the timer owns this, nothing else. */
    suspend fun addSpentTime(taskId: String, millis: Long)

    suspend fun delete(tasks: List<Task>)

    suspend fun updateSortIndex(taskId: String, sortIndex: Double)

    suspend fun countTasks(): Int
}
