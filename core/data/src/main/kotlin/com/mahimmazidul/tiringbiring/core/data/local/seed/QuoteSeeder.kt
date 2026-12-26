package com.mahimmazidul.tiringbiring.core.data.local.seed

import android.content.Context
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Fills the quote table from the bundled asset exactly once. Favourites live in the same row,
 * so re-seeding is skipped while the table is populated — an app update never wipes a heart.
 */
@Singleton
class QuoteSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quoteDao: QuoteDao,
) {

    private val mutex = Mutex()

    @Volatile
    private var seeded = false

    suspend fun ensureSeeded() {
        if (seeded) return

        mutex.withLock {
            if (seeded) return

            if (quoteDao.count() == 0) {
                quoteDao.upsertAll(readAsset().map(QuoteSeed::toEntity))
            }

            seeded = true
        }
    }

    private fun readAsset(): List<QuoteSeed> {
        val json = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        return jsonParser.decodeFromString(json)
    }

    private fun QuoteSeed.toEntity(): QuoteEntity = QuoteEntity(
        id = id,
        text = text,
        author = author,
        category = category,
        isDailyRotation = isDailyRotation,
        isFavourite = false,
    )

    private companion object {
        const val ASSET_NAME = "quotes.json"
        val jsonParser = Json { ignoreUnknownKeys = true }
    }
}
