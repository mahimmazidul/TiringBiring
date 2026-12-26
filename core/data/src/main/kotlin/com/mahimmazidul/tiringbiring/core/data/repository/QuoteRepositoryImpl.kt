package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.seed.QuoteSeeder
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

@Singleton
class QuoteRepositoryImpl @Inject constructor(
    private val quoteDao: QuoteDao,
    private val seeder: QuoteSeeder,
) : QuoteRepository {

    override fun observeDailyPool(): Flow<List<Quote>> = seededFlow {
        quoteDao.observeDailyRotation().map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeLibrary(): Flow<List<Quote>> = seededFlow {
        quoteDao.observeAll().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun search(query: String): List<Quote> {
        seeder.ensureSeeded()
        return quoteDao.search(query).map { it.toDomain() }
    }

    override suspend fun setFavourite(quoteId: Int, favourite: Boolean) {
        quoteDao.setFavourite(quoteId = quoteId, favourite = favourite)
    }

    override suspend fun count(): Int {
        seeder.ensureSeeded()
        return quoteDao.count()
    }

    private fun <T> seededFlow(source: () -> Flow<T>): Flow<T> = flow {
        seeder.ensureSeeded()
        emitAll(source())
    }
}
