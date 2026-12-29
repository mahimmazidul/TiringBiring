package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val clockProvider: ClockProvider,
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeSubtasks(): Flow<List<Task>> =
        taskDao.observeSubtasks().map { entities -> entities.map { it.toDomain() } }

    override fun observeCompleted(): Flow<List<Task>> =
        taskDao.observeCompleted().map { entities -> entities.map { it.toDomain() } }

    override fun observeTask(taskId: String): Flow<Task?> =
        taskDao.observeById(taskId).map { entity -> entity?.toDomain() }

    override suspend fun findTask(taskId: String): Task? = taskDao.findById(taskId)?.toDomain()

    override suspend fun upsert(task: Task) = taskDao.upsert(task.toEntity())

    override suspend fun upsertAll(tasks: List<Task>) =
        taskDao.upsertAll(tasks.map(Task::toEntity))

    override suspend fun addSpentTime(taskId: String, millis: Long) {
        if (millis <= 0) return
        taskDao.addSpentTime(
            taskId = taskId,
            millis = millis,
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override suspend fun setCompleted(taskId: String, completedAt: Instant?) {
        taskDao.setCompleted(
            taskId = taskId,
            completed = completedAt != null,
            completedAt = completedAt?.toEpochMilli(),
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override suspend fun delete(tasks: List<Task>) {
        taskDao.deleteByIds(tasks.map(Task::id))
    }

    override suspend fun updateSortIndex(taskId: String, sortIndex: Double) {
        taskDao.updateSortIndex(
            taskId = taskId,
            sortIndex = sortIndex,
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override suspend fun countTasks(): Int = taskDao.count()
}
