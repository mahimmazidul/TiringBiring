package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.AppMetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppMetaDao {

    @Upsert
    suspend fun upsert(entity: AppMetaEntity)

    @Query("SELECT value FROM app_meta WHERE key = :key")
    suspend fun find(key: String): String?

    @Query("SELECT value FROM app_meta WHERE key = :key")
    fun observe(key: String): Flow<String?>
}
