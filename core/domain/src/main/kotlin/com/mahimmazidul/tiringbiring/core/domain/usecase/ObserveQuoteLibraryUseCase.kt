package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveQuoteLibraryUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
) {
    operator fun invoke(query: String = "", favouritesOnly: Boolean = false): Flow<List<Quote>> =
        quoteRepository.observeLibrary().map { quotes ->
            quotes.asSequence()
                .filter { quote -> !favouritesOnly || quote.isFavourite }
                .filter { quote -> quote.matches(query) }
                .toList()
        }

    private fun Quote.matches(query: String): Boolean {
        val needle = query.trim()
        if (needle.isEmpty()) return true

        return text.contains(needle, ignoreCase = true) ||
            author.contains(needle, ignoreCase = true) ||
            category.contains(needle, ignoreCase = true)
    }
}
