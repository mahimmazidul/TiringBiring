package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.AppMetaDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.AppMetaEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity

@Database(
    entities = [AppMetaEntity::class, TaskEntity::class],
    version = TiringBiringDatabase.VERSION,
    exportSchema = true,
)
abstract class TiringBiringDatabase : RoomDatabase() {

    abstract fun appMetaDao(): AppMetaDao

    abstract fun taskDao(): TaskDao

    companion object {
        const val NAME = "tiringbiring.db"
        const val VERSION = 1
    }
}
