package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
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
