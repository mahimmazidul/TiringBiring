package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import kotlinx.coroutines.flow.Flow

interface QuoteRepository {

    fun observeDailyPool(): Flow<List<Quote>>

    fun observeLibrary(): Flow<List<Quote>>

    suspend fun search(query: String): List<Quote>

    suspend fun setFavourite(quoteId: Int, favourite: Boolean)

    suspend fun count(): Int
}
