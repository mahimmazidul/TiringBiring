package com.mahimmazidul.tiringbiring.core.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.data.local.TiringBiringDatabase
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitCheckEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.NoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ProjectEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import com.mahimmazidul.tiringbiring.core.data.local.seed.QuoteSeeder
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.io.File
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The backup is the app's only escape hatch, so the round trip is checked rather than assumed: every
 * kind of row that can be exported is written to a file and read back into a second, empty database,
 * and then compared field by field. A test that only counted rows would pass while the file quietly
 * lost a column.
 */
@RunWith(AndroidJUnit4::class)
class BackupRoundTripTest {

    private lateinit var context: Context
    private lateinit var source: TiringBiringDatabase
    private lateinit var restored: TiringBiringDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        source = open()
        restored = open()
    }

    @After
    fun tearDown() {
        source.close()
        restored.close()
    }

    @Test
    fun everyKindOfRowSurvivesTheRoundTrip() = runTest {
        val file = backupFile()
        seedEverything(source)
        val uri = Uri.fromFile(file).toString()

        val exported = repositoryFor(source).export(uri).getOrThrow()

        assertThat(exported.tasks).isEqualTo(3)
        assertThat(exported.projects).isEqualTo(1)
        assertThat(exported.tags).isEqualTo(1)
        assertThat(exported.habits).isEqualTo(1)
        assertThat(exported.people).isEqualTo(1)
        assertThat(exported.moments).isEqualTo(1)
        assertThat(exported.reminders).isEqualTo(1)
        assertThat(exported.timerSessions).isEqualTo(1)
        assertThat(exported.quotes).isEqualTo(1)
        assertThat(exported.notes).isEqualTo(1)

        repositoryFor(restored).import(uri).getOrThrow()

        with(restored) {
            val task = taskDao().findById("plan")!!
            assertThat(task.title).isEqualTo("Plan the quarter")
            assertThat(task.priority).isEqualTo(2)
            assertThat(task.dueAt).isEqualTo(DUE_AT)
            assertThat(task.projectId).isEqualTo("work")
            assertThat(task.spentMillis).isEqualTo(25 * 60_000L)
            assertThat(task.repeatRule).isEqualTo("weekly")
            assertThat(taskDao().findById("step")!!.parentTaskId).isEqualTo("plan")
            assertThat(taskDao().findById("done")!!.isCompleted).isTrue()

            assertThat(projectDao().listAll().single().name).isEqualTo("Work")
            assertThat(tagDao().listAll().single().name).isEqualTo("Home")
            assertThat(tagDao().tagIdsForTask("plan")).containsExactly("home")

            assertThat(habitDao().listAll().single().days).isEqualTo("1,5")
            assertThat(habitDao().listAllChecks().single().day).isEqualTo("2026-12-29")

            val person = personDao().listAll().single()
            assertThat(person.name).isEqualTo("Amma")
            assertThat(person.anniversaryMonth).isEqualTo(3)
            assertThat(person.anniversaryLabel).isEqualTo("married")
            assertThat(person.contactCadenceDays).isEqualTo(14)
            assertThat(personMomentDao().listAll().single().kind).isEqualTo("call")

            val reminder = reminderDao().listAll().single()
            assertThat(reminder.title).isEqualTo("Water the plants again")
            assertThat(reminder.remindAt).isEqualTo(REMIND_AT)
            assertThat(reminder.repeatRule).isEqualTo("daily")

            val session = timerSessionDao().listAll().single()
            assertThat(session.phase).isEqualTo("focus")
            assertThat(session.actualMillis).isEqualTo(25 * 60_000L)

            val note = noteDao().listAll().single()
            assertThat(note.text).isEqualTo("The boiler man comes at four.")
            assertThat(note.day).isEqualTo("2026-12-30")
            assertThat(note.createdAt).isEqualTo(CREATED_AT)

            assertThat(quoteDao().listAll().single().author).isEqualTo("Marcus Aurelius")
            assertThat(taskExtrasDao().listTemplates().single().title).isEqualTo("Weekly review")
        }
    }

    @Test
    fun theFileSaysWhichFormatItIsAndRefusesOneFromTheFuture() = runTest {
        val file = backupFile()
        seedEverything(source)
        val uri = Uri.fromFile(file).toString()

        repositoryFor(source).export(uri).getOrThrow()

        val written = Json.decodeFromString(BackupFile.serializer(), file.readText())
        assertThat(written.version).isEqualTo(BackupFile.CURRENT_VERSION)

        file.writeText("""{"version":${BackupFile.CURRENT_VERSION + 1},"exportedAt":"2026-12-30T00:00:00Z"}""")

        val refused = repositoryFor(restored).import(uri)
        assertThat(refused.isFailure).isTrue()
        assertThat(restored.taskDao().listAll()).isEmpty()
    }

    @Test
    fun importingTwiceMergesInsteadOfDuplicating() = runTest {
        val file = backupFile()
        seedEverything(source)
        val uri = Uri.fromFile(file).toString()

        repositoryFor(source).export(uri).getOrThrow()
        repositoryFor(restored).import(uri).getOrThrow()
        repositoryFor(restored).import(uri).getOrThrow()

        with(restored) {
            assertThat(taskDao().listAll()).hasSize(3)
            assertThat(tagDao().listAllLinks()).hasSize(1)
            assertThat(personDao().listAll()).hasSize(1)
            assertThat(noteDao().listAll()).hasSize(1)
            assertThat(quoteDao().listAll()).hasSize(1)
        }
    }

    private suspend fun seedEverything(db: TiringBiringDatabase) {
        seedBoard(db)
        seedHabitsAndPeople(db)
        seedTimeAndQuotes(db)
    }

    /** The board: a project, a task with a step, one already finished, a tag and the link. */
    private suspend fun seedBoard(db: TiringBiringDatabase) {
        with(db) {
            projectDao().upsert(
                ProjectEntity(id = "work", name = "Work", sortIndex = 1.0, createdAt = 1L, updatedAt = 1L),
            )
            taskDao().upsertAll(listOf(task(), subtask(), finished()))
            tagDao().upsert(
                TagEntity(id = "home", name = "Home", sortIndex = 1.0, createdAt = 1L, updatedAt = 1L),
            )
            tagDao().upsertLinks(listOf(TaskTagEntity(taskId = "plan", tagId = "home")))
        }
    }

    private suspend fun seedHabitsAndPeople(db: TiringBiringDatabase) {
        with(db) {
            habitDao().upsert(
                HabitEntity(
                    id = "read",
                    name = "Read 20 pages",
                    sortIndex = 1.0,
                    isArchived = false,
                    days = "1,5",
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            )
            habitDao().upsertAllChecks(listOf(HabitCheckEntity(habitId = "read", day = "2026-12-29")))
            personDao().upsert(person())
            personMomentDao().upsert(
                PersonMomentEntity(
                    id = "moment",
                    personId = "amma",
                    kind = "call",
                    occurredAt = 1_800_000_000_000L,
                    note = "Talked about the garden",
                ),
            )
        }
    }

    private suspend fun seedTimeAndQuotes(db: TiringBiringDatabase) {
        with(db) {
            // A quote of its own keeps the seeder from reaching for the bundled asset, which the
            // test apk may or may not carry.
            quoteDao().upsertAll(listOf(quote()))
            reminderDao().upsert(
                ReminderEntity(
                    id = "plants",
                    title = "Water the plants again",
                    remindAt = REMIND_AT,
                    repeatRule = "daily",
                    taskId = "plan",
                    isCompleted = false,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            )
            noteDao().upsert(
                NoteEntity(
                    id = "boiler",
                    text = "The boiler man comes at four.",
                    day = "2026-12-30",
                    createdAt = CREATED_AT,
                    updatedAt = CREATED_AT,
                ),
            )
            timerSessionDao().upsert(
                TimerSessionEntity(
                    id = "session",
                    phase = "focus",
                    startedAt = 1L,
                    endedAt = 2L,
                    plannedMillis = 25 * 60_000L,
                    actualMillis = 25 * 60_000L,
                    wasCompleted = true,
                ),
            )
            taskExtrasDao().upsertTemplate(
                TaskTemplateEntity(
                    id = "shape",
                    title = "Weekly review",
                    notes = "Three lines, no more",
                    priority = 2,
                    createdAt = 1L,
                ),
            )
        }
    }

    private fun open(): TiringBiringDatabase = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        TiringBiringDatabase::class.java,
    ).allowMainThreadQueries().build()

    private fun repositoryFor(db: TiringBiringDatabase): BackupRepositoryImpl = BackupRepositoryImpl(
        context = context,
        tables = BackupTables(
            taskDao = db.taskDao(),
            projectDao = db.projectDao(),
            tagDao = db.tagDao(),
            habitDao = db.habitDao(),
            personDao = db.personDao(),
            personMomentDao = db.personMomentDao(),
            reminderDao = db.reminderDao(),
            timerSessionDao = db.timerSessionDao(),
            quoteDao = db.quoteDao(),
            noteDao = db.noteDao(),
        ),
        templateTables = BackupTemplateTables(db.taskExtrasDao()),
        quoteSeeder = QuoteSeeder(context, db.quoteDao()),
        clockProvider = FixedClock,
    )

    private fun backupFile(): File = File(context.cacheDir, "round-trip.json").apply { delete() }

    private fun task() = TaskEntity(
        id = "plan",
        title = "Plan the quarter",
        description = "Two pages at most",
        dueAt = DUE_AT,
        priority = 2,
        projectId = "work",
        parentTaskId = null,
        isCompleted = false,
        completedAt = null,
        sortIndex = 1.0,
        spentMillis = 25 * 60_000L,
        streakCount = 3,
        repeatDays = "1,3",
        repeatRule = "weekly",
        createdAt = 10L,
        updatedAt = 20L,
    )

    private fun subtask() = task().copy(
        id = "step",
        title = "List the three outcomes",
        parentTaskId = "plan",
        sortIndex = 2.0,
    )

    private fun finished() = task().copy(
        id = "done",
        title = "Send the invoice",
        parentTaskId = null,
        isCompleted = true,
        completedAt = DUE_AT,
        sortIndex = 3.0,
    )

    private fun person() = PersonEntity(
        id = "amma",
        name = "Amma",
        relationship = "Mother",
        birthdayMonth = 7,
        birthdayDay = 12,
        birthYear = 1962,
        anniversaryMonth = 3,
        anniversaryDay = 4,
        anniversaryYear = 1988,
        anniversaryLabel = "married",
        lastContactedAt = 1_800_000_000_000L,
        contactCadenceDays = 14,
        accent = "rose",
        notes = "Favourite flower: jasmine",
        isArchived = false,
        createdAt = 1L,
        updatedAt = 1L,
    )

    private fun quote() = QuoteEntity(
        id = 1,
        text = "What stands in the way becomes the way.",
        author = "Marcus Aurelius",
        category = "stoicism",
        isDailyRotation = true,
        isFavourite = false,
    )

    private object FixedClock : ClockProvider {
        override fun now(): Instant = Instant.parse("2026-12-30T10:00:00Z")
        override fun zone(): ZoneId = ZoneId.of("Asia/Dhaka")
    }

    private companion object {
        const val DUE_AT = 1_800_000_000_000L
        const val REMIND_AT = 1_800_003_600_000L
        const val CREATED_AT = 1_800_003_000_000L
    }
}
