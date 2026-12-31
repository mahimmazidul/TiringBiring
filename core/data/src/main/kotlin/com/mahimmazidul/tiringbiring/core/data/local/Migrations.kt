package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private const val SCHEMA_V2 = 2
private const val SCHEMA_V3 = 3
private const val SCHEMA_V4 = 4
private const val SCHEMA_V5 = 5
private const val SCHEMA_V6 = 6
private const val SCHEMA_V7 = 7
private const val SCHEMA_V8 = 8
private const val SCHEMA_V9 = 9
private const val SCHEMA_V10 = 10
private const val SCHEMA_V11 = 11
private const val SCHEMA_V12 = 12

val MIGRATION_1_2 = object : Migration(1, SCHEMA_V2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `timer_sessions` (" +
                "`id` TEXT NOT NULL, " +
                "`phase` TEXT NOT NULL, " +
                "`started_at` INTEGER NOT NULL, " +
                "`ended_at` INTEGER NOT NULL, " +
                "`planned_millis` INTEGER NOT NULL, " +
                "`actual_millis` INTEGER NOT NULL, " +
                "`was_completed` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_timer_sessions_ended_at` " +
                "ON `timer_sessions` (`ended_at`)",
        )
    }
}

val MIGRATION_2_3 = object : Migration(SCHEMA_V2, SCHEMA_V3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `people` (" +
                "`id` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`relationship` TEXT, " +
                "`birthday_month` INTEGER, " +
                "`birthday_day` INTEGER, " +
                "`birth_year` INTEGER, " +
                "`last_contacted_at` INTEGER, " +
                "`contact_cadence_days` INTEGER, " +
                "`accent` TEXT NOT NULL, " +
                "`notes` TEXT, " +
                "`is_archived` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_people_birthday_month_birthday_day` " +
                "ON `people` (`birthday_month`, `birthday_day`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_people_is_archived` ON `people` (`is_archived`)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `person_moments` (" +
                "`id` TEXT NOT NULL, " +
                "`person_id` TEXT NOT NULL, " +
                "`kind` TEXT NOT NULL, " +
                "`occurred_at` INTEGER NOT NULL, " +
                "`note` TEXT, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`person_id`) REFERENCES `people`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_person_moments_person_id` " +
                "ON `person_moments` (`person_id`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_person_moments_occurred_at` " +
                "ON `person_moments` (`occurred_at`)",
        )
    }
}

val MIGRATION_3_4 = object : Migration(SCHEMA_V3, SCHEMA_V4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `quotes` (" +
                "`id` INTEGER NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`author` TEXT NOT NULL, " +
                "`category` TEXT NOT NULL, " +
                "`is_daily_rotation` INTEGER NOT NULL, " +
                "`is_favourite` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_quotes_is_favourite` ON `quotes` (`is_favourite`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_quotes_is_daily_rotation` " +
                "ON `quotes` (`is_daily_rotation`)",
        )
    }
}

val MIGRATION_4_5 = object : Migration(SCHEMA_V4, SCHEMA_V5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `reminders` (" +
                "`id` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`remind_at` INTEGER NOT NULL, " +
                "`repeat_rule` TEXT NOT NULL, " +
                "`task_id` TEXT, " +
                "`is_completed` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_remind_at` ON `reminders` (`remind_at`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_is_completed` " +
                "ON `reminders` (`is_completed`)",
        )
    }
}

val MIGRATION_5_6 = object : Migration(SCHEMA_V5, SCHEMA_V6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // People can carry a face instead of a monogram.
        db.execSQL("ALTER TABLE `people` ADD COLUMN `photo_path` TEXT")

        // And a task can carry a recording of the thought that made it.
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `voice_notes` (" +
                "`id` TEXT NOT NULL, " +
                "`task_id` TEXT NOT NULL, " +
                "`file_path` TEXT NOT NULL, " +
                "`duration_millis` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`task_id`) REFERENCES `tasks`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_voice_notes_task_id` ON `voice_notes` (`task_id`)",
        )
    }
}

val MIGRATION_6_7 = object : Migration(SCHEMA_V6, SCHEMA_V7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Time the timer books against a task. Existing rows start at zero, which is the truth.
        db.execSQL("ALTER TABLE `tasks` ADD COLUMN `spent_millis` INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_7_8 = object : Migration(SCHEMA_V7, SCHEMA_V8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        createProjects(db)
        createTags(db)
        addRepeatDays(db)
        createHabits(db)
        addAnniversary(db)
    }
}

/** A box a few tasks live in. */
private fun createProjects(db: SupportSQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS `projects` (" +
            "`id` TEXT NOT NULL, " +
            "`name` TEXT NOT NULL, " +
            "`tint` INTEGER NOT NULL DEFAULT 0, " +
            "`sort_index` REAL NOT NULL, " +
            "`created_at` INTEGER NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, " +
            "PRIMARY KEY(`id`))",
    )
}

/** Words you put on tasks, and the rows that attach them. */
private fun createTags(db: SupportSQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS `tags` (" +
            "`id` TEXT NOT NULL, " +
            "`name` TEXT NOT NULL, " +
            "`tint` INTEGER NOT NULL DEFAULT 0, " +
            "`sort_index` REAL NOT NULL, " +
            "`created_at` INTEGER NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, " +
            "PRIMARY KEY(`id`))",
    )
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS `task_tags` (" +
            "`task_id` TEXT NOT NULL, " +
            "`tag_id` TEXT NOT NULL, " +
            "PRIMARY KEY(`task_id`, `tag_id`), " +
            "FOREIGN KEY(`task_id`) REFERENCES `tasks`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE , " +
            "FOREIGN KEY(`tag_id`) REFERENCES `tags`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_tags_tag_id` ON `task_tags` (`tag_id`)")
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_tags_task_id` ON `task_tags` (`task_id`)")
}

/** Days a task comes back on. Existing tasks come back never, which is the truth. */
private fun addRepeatDays(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE `tasks` ADD COLUMN `repeat_days` TEXT NOT NULL DEFAULT ''")
}

/** Things done most days, and the ticks that say so. */
private fun createHabits(db: SupportSQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS `habits` (" +
            "`id` TEXT NOT NULL, " +
            "`name` TEXT NOT NULL, " +
            "`sort_index` REAL NOT NULL, " +
            "`is_archived` INTEGER NOT NULL, " +
            "`created_at` INTEGER NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, " +
            "PRIMARY KEY(`id`))",
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_is_archived` ON `habits` (`is_archived`)")
    db.execSQL(
        "CREATE TABLE IF NOT EXISTS `habit_checks` (" +
            "`habit_id` TEXT NOT NULL, " +
            "`day` TEXT NOT NULL, " +
            "PRIMARY KEY(`habit_id`, `day`), " +
            "FOREIGN KEY(`habit_id`) REFERENCES `habits`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_checks_day` ON `habit_checks` (`day`)")
}

/** Habits that only ask for some days of the week. Empty means every day, as before. */
val MIGRATION_8_9 = object : Migration(SCHEMA_V8, SCHEMA_V9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `habits` ADD COLUMN `days` TEXT NOT NULL DEFAULT ''")
    }
}

/**
 * Tasks learned two more ways to come back: a count of days, and a run followed by a rest. Both
 * live in one new column and neither disturbs the weekdays already stored in `repeat_days`.
 */
val MIGRATION_9_10 = object : Migration(SCHEMA_V9, SCHEMA_V10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `tasks` ADD COLUMN `repeat_rule` TEXT NOT NULL DEFAULT ''")
    }
}

/**
 * Tasks learned to carry files and to be copied from a saved shape. Two tables, both new, so
 * nothing already stored is touched.
 */
val MIGRATION_10_11 = object : Migration(SCHEMA_V10, SCHEMA_V11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `task_attachments` (" +
                "`id` TEXT NOT NULL, " +
                "`task_id` TEXT NOT NULL, " +
                "`label` TEXT NOT NULL, " +
                "`path` TEXT NOT NULL, " +
                "`size_bytes` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`task_id`) REFERENCES `tasks`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_task_attachments_task_id` " +
                "ON `task_attachments` (`task_id`)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `task_templates` (" +
                "`id` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`notes` TEXT, " +
                "`priority` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
    }
}

/** A second date worth remembering about a person. */
private fun addAnniversary(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE `people` ADD COLUMN `anniversary_month` INTEGER")
    db.execSQL("ALTER TABLE `people` ADD COLUMN `anniversary_day` INTEGER")
    db.execSQL("ALTER TABLE `people` ADD COLUMN `anniversary_year` INTEGER")
    db.execSQL("ALTER TABLE `people` ADD COLUMN `anniversary_label` TEXT")
}

/**
 * Notes. One table, one index: the screen reads "this day" and "everything before this day", and
 * both are a scan over `day`.
 */
val MIGRATION_11_12 = object : Migration(SCHEMA_V11, SCHEMA_V12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `notes` (" +
                "`id` TEXT NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`day` TEXT NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_day` ON `notes` (`day`)")
    }
}
