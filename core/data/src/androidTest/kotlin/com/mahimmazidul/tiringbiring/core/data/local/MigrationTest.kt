package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The migrations had never been run by a machine — only read by a person — which is a weak kind of
 * proof for the one part of the app that can lose data silently on an update.
 *
 * Each step is validated against the schema Room exported at the time, so the SQL in `Migrations.kt`
 * has to produce exactly the shape Room believes it produces: same columns, same order, same
 * defaults, same `NOT NULL`s, same foreign keys. The climb test below then walks a row from the
 * oldest exported version to the current one and asks whether it is still there, and still itself.
 *
 * The exported schemas start at version 7 — the earlier ones were never checked in — so versions
 * 1 to 6 cannot be replayed here. That gap is written down in `docs/QA.md` rather than pretended
 * away.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        TiringBiringDatabase::class.java,
    )

    @Test
    fun everyStepFromSevenToTwelveMatchesTheSchemaRoomExported() {
        helper.createDatabase(DB_NAME, 7).close()

        helper.runMigrationsAndValidate(DB_NAME, 8, true, MIGRATION_7_8).close()
        helper.runMigrationsAndValidate(DB_NAME, 9, true, MIGRATION_8_9).close()
        helper.runMigrationsAndValidate(DB_NAME, 10, true, MIGRATION_9_10).close()
        helper.runMigrationsAndValidate(DB_NAME, 11, true, MIGRATION_10_11).close()
        helper.runMigrationsAndValidate(DB_NAME, 12, true, MIGRATION_11_12).close()
    }

    @Test
    fun aTaskWrittenAtSevenIsStillThereAtTwelve() {
        helper.createDatabase(DB_NAME, 7).apply {
            execSQL(
                "INSERT INTO `tasks` (" +
                    "`id`, `title`, `description`, `due_at`, `priority`, `project_id`," +
                    " `parent_task_id`, `is_completed`, `completed_at`, `sort_index`," +
                    " `spent_millis`, `streak_count`, `created_at`, `updated_at`" +
                    ") VALUES (?, ?, NULL, NULL, 1, NULL, NULL, 0, NULL, 1.0, 0, 0, 100, 100)",
                arrayOf("carried", "Send the invoice"),
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            DB_NAME,
            12,
            true,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
        )

        db.query("SELECT `title`, `priority`, `repeat_rule` FROM `tasks` WHERE `id` = 'carried'").use { cursor ->
            assertThat(cursor.moveToFirst()).isTrue()
            assertThat(cursor.getString(0)).isEqualTo("Send the invoice")
            assertThat(cursor.getInt(1)).isEqualTo(1)
            // The column 9→10 added, with its default, on a row that existed before it did.
            assertThat(cursor.getString(2)).isEmpty()
        }
        db.close()
    }

    @Test
    fun theTablesTenToElevenAddedStartEmptyRatherThanMissing() {
        helper.createDatabase(DB_NAME, 10).close()

        val db = helper.runMigrationsAndValidate(DB_NAME, 11, true, MIGRATION_10_11)

        listOf("task_attachments", "task_templates").forEach { table ->
            db.query("SELECT COUNT(*) FROM `$table`").use { cursor ->
                assertThat(cursor.moveToFirst()).isTrue()
                assertThat(cursor.getInt(0)).isEqualTo(0)
            }
        }
        db.close()
    }

    @Test
    fun theNotesTableElevenToTwelveAddedStartsEmptyAndTakesALine() {
        helper.createDatabase(DB_NAME, 11).close()

        val db = helper.runMigrationsAndValidate(DB_NAME, 12, true, MIGRATION_11_12)

        db.query("SELECT COUNT(*) FROM `notes`").use { cursor ->
            assertThat(cursor.moveToFirst()).isTrue()
            assertThat(cursor.getInt(0)).isEqualTo(0)
        }

        // The day is a string on purpose: "before today" is then a comparison the database can do
        // with an index, rather than a range of timestamps the app has to convert on every clear.
        db.execSQL(
            "INSERT INTO `notes` (`id`, `text`, `day`, `created_at`, `updated_at`)" +
                " VALUES (?, ?, ?, ?, ?)",
            arrayOf<Any?>("n1", "the boiler man comes at four", "2026-12-30", 1L, 1L),
        )
        db.query("SELECT `text`, `day` FROM `notes` WHERE `day` < '2026-12-31'").use { cursor ->
            assertThat(cursor.moveToFirst()).isTrue()
            assertThat(cursor.getString(0)).isEqualTo("the boiler man comes at four")
            assertThat(cursor.getString(1)).isEqualTo("2026-12-30")
        }
        db.close()
    }

    private companion object {
        const val DB_NAME = "migration-test.db"
    }
}
