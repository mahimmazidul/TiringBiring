package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.HabitDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitCheckEntity
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
) : HabitRepository {

    override fun observeHabits(): Flow<List<Habit>> =
        habitDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeChecks(since: LocalDate): Flow<Map<String, Set<LocalDate>>> =
        habitDao.observeChecks(since.toString()).map { entities ->
            entities.groupBy({ it.habitId }, { LocalDate.parse(it.day) })
                .mapValues { (_, days) -> days.toSet() }
        }

    override suspend fun upsert(habit: Habit) = habitDao.upsert(habit.toEntity())

    override suspend fun delete(habitId: String) = habitDao.deleteById(habitId)

    override suspend fun setChecked(habitId: String, day: LocalDate, checked: Boolean) {
        if (checked) {
            habitDao.tick(HabitCheckEntity(habitId = habitId, day = day.toString()))
        } else {
            habitDao.untick(habitId = habitId, day = day.toString())
        }
    }
}
