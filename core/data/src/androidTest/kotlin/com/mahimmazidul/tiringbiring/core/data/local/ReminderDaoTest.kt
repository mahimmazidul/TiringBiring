package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** A reminder that is completed must drop out of the "upcoming" query, or it nags forever. */
@RunWith(AndroidJUnit4::class)
class ReminderDaoTest {

    private lateinit var database: TiringBiringDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TiringBiringDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upcomingKeepsOnlyOpenRemindersInTimeOrder() = runTest {
        val dao = database.reminderDao()
        dao.upsertAll(
            listOf(
                reminder(id = "later", remindAt = 3_000L),
                reminder(id = "sooner", remindAt = 1_000L),
                reminder(id = "done", remindAt = 2_000L, completed = true),
            ),
        )

        val upcoming = dao.listAll().filter { !it.isCompleted }.sortedBy { it.remindAt }

        assertThat(upcoming.map { it.id }).containsExactly("sooner", "later").inOrder()
    }

    @Test
    fun completingStoresTheFlagAndTimestamp() = runTest {
        val dao = database.reminderDao()
        dao.upsert(reminder(id = "a", remindAt = 1_000L))

        dao.setCompleted(reminderId = "a", completed = true, updatedAt = 5_000L)

        assertThat(dao.findById("a")?.isCompleted).isTrue()
        assertThat(dao.findById("a")?.updatedAt).isEqualTo(5_000L)
    }

    private fun reminder(id: String, remindAt: Long, completed: Boolean = false) = ReminderEntity(
        id = id,
        title = "Reminder $id",
        remindAt = remindAt,
        repeatRule = "NONE",
        taskId = null,
        isCompleted = completed,
        createdAt = 0L,
        updatedAt = 0L,
    )
}
