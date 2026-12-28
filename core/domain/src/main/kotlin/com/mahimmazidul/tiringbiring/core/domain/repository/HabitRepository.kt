package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(): Flow<List<Habit>>

    /** Every tick on or after [since], keyed by habit id. */
    fun observeChecks(since: LocalDate): Flow<Map<String, Set<LocalDate>>>

    suspend fun upsert(habit: Habit)

    suspend fun delete(habitId: String)

    suspend fun setChecked(habitId: String, day: LocalDate, checked: Boolean)
}
