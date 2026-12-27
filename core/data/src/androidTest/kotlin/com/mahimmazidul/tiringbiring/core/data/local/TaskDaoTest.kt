package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The DAO is where the ordering contract actually lives, so it is checked against a real
 * SQLite database rather than a fake: `sort_index` ties, completion stamps and cascading
 * deletes all behave differently in memory than they do in the mapper.
 */
@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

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
    fun spentTimeAccumulatesAndSurvivesACompletion() = runTest {
        val dao = database.taskDao()
        dao.upsert(task(id = "focus", title = "Draft the Q1 plan"))

        dao.addSpentTime(taskId = "focus", millis = 25 * 60_000L, updatedAt = 1L)
        dao.addSpentTime(taskId = "focus", millis = 5 * 60_000L, updatedAt = 2L)

        assertThat(dao.findById("focus")?.spentMillis).isEqualTo(30 * 60_000L)

        // Finishing the task does not erase what it cost.
        dao.setCompleted(taskId = "focus", completed = true, completedAt = 3L, updatedAt = 3L)
        assertThat(dao.findById("focus")?.spentMillis).isEqualTo(30 * 60_000L)
    }

    @Test
    fun spentTimeOnAnUnknownTaskDoesNothing() = runTest {
        val dao = database.taskDao()

        dao.addSpentTime(taskId = "ghost", millis = 60_000L, updatedAt = 1L)

        assertThat(dao.listAll()).isEmpty()
    }

    @Test
    fun upsertReplacesTheSameId() = runTest {
        val dao = database.taskDao()
        dao.upsert(task(id = "a", title = "First"))
        dao.upsert(task(id = "a", title = "Renamed"))

        assertThat(dao.listAll()).hasSize(1)
        assertThat(dao.findById("a")?.title).isEqualTo("Renamed")
    }

    @Test
    fun observeAllOrdersBySortIndexAndPushesDoneToTheBottom() = runTest {
        val dao = database.taskDao()
        dao.upsertAll(
            listOf(
                task(id = "c", sortIndex = 2.0),
                task(id = "a", sortIndex = 0.0),
                task(id = "done", sortIndex = 0.5, completed = true),
                task(id = "b", sortIndex = 1.0),
            ),
        )

        assertThat(dao.observeAll().first().map { it.id })
            .containsExactly("a", "b", "c", "done")
            .inOrder()
    }

    @Test
    fun completingATaskStoresTheStamp() = runTest {
        val dao = database.taskDao()
        dao.upsert(task(id = "a"))

        dao.setCompleted(taskId = "a", completed = true, completedAt = 1_000L, updatedAt = 1_000L)

        assertThat(dao.findById("a")?.completedAt).isEqualTo(1_000L)
        assertThat(dao.findById("a")?.isCompleted).isTrue()
    }

    @Test
    fun deleteByIdsRemovesOnlyTheSelection() = runTest {
        val dao = database.taskDao()
        dao.upsertAll(listOf(task(id = "a"), task(id = "b"), task(id = "c")))

        dao.deleteByIds(listOf("a", "c"))

        assertThat(dao.listAll().map { it.id }).containsExactly("b")
    }

    private fun task(
        id: String,
        title: String = "Task $id",
        sortIndex: Double = 0.0,
        completed: Boolean = false,
    ) = TaskEntity(
        id = id,
        title = title,
        description = null,
        dueAt = null,
        priority = 4,
        projectId = null,
        parentTaskId = null,
        isCompleted = completed,
        completedAt = if (completed) 1_000L else null,
        sortIndex = sortIndex,
        streakCount = 0,
        createdAt = 0L,
        updatedAt = 0L,
    )
}
