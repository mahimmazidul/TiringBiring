package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {

    fun observeUpcoming(): Flow<List<Reminder>>

    fun observeAll(): Flow<List<Reminder>>

    suspend fun findById(reminderId: String): Reminder?

    suspend fun listAll(): List<Reminder>

    suspend fun upsert(reminder: Reminder)

    suspend fun setCompleted(reminderId: String, completed: Boolean)

    suspend fun delete(reminderId: String)
}
