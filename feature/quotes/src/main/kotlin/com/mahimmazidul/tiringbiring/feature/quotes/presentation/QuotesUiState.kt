package com.mahimmazidul.tiringbiring.feature.quotes.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Quote

data class QuotesUiState(
    val daily: Quote? = null,
    val library: List<Quote> = emptyList(),
    val query: String = "",
    val favouritesOnly: Boolean = false,
    val isLoading: Boolean = true,
    val spotlight: Quote? = null,
) {
    val isEmptyLibrary: Boolean get() = !isLoading && library.isEmpty()

    val showSpotlight: Boolean get() = spotlight != null
}

sealed interface QuotesIntent {
    data class QueryChanged(val value: String) : QuotesIntent

    data object ToggleFavouritesOnly : QuotesIntent

    data class ToggleFavourite(val quoteId: Int, val favourite: Boolean) : QuotesIntent

    data object SurpriseMe : QuotesIntent
}
