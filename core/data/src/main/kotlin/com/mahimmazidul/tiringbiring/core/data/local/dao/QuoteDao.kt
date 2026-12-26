package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Query("SELECT * FROM quotes WHERE is_daily_rotation = 1 ORDER BY id ASC")
    fun observeDailyRotation(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes ORDER BY id ASC")
    fun observeAll(): Flow<List<QuoteEntity>>

    @Query(
        "SELECT * FROM quotes WHERE text LIKE '%' || :query || '%' " +
            "OR author LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' " +
            "ORDER BY id ASC",
    )
    suspend fun search(query: String): List<QuoteEntity>

    @Query("SELECT * FROM quotes")
    suspend fun listAll(): List<QuoteEntity>

    @Upsert
    suspend fun upsertAll(entities: List<QuoteEntity>)

    @Query("UPDATE quotes SET is_favourite = :favourite WHERE id = :quoteId")
    suspend fun setFavourite(quoteId: Int, favourite: Boolean)

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun count(): Int
}
