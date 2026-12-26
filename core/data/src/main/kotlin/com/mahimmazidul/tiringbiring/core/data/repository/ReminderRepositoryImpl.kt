package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val clockProvider: ClockProvider,
) : ReminderRepository {

    override fun observeUpcoming(): Flow<List<Reminder>> =
        reminderDao.observeUpcoming().map { entities -> entities.map { it.toDomain() } }

    override fun observeAll(): Flow<List<Reminder>> =
        reminderDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun findById(reminderId: String): Reminder? =
        reminderDao.findById(reminderId)?.toDomain()

    override suspend fun listAll(): List<Reminder> = reminderDao.listAll().map { it.toDomain() }

    override suspend fun upsert(reminder: Reminder) = reminderDao.upsert(reminder.toEntity())

    override suspend fun setCompleted(reminderId: String, completed: Boolean) {
        reminderDao.setCompleted(
            reminderId = reminderId,
            completed = completed,
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override suspend fun delete(reminderId: String) = reminderDao.deleteById(reminderId)
}
