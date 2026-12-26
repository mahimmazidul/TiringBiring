package com.mahimmazidul.tiringbiring.feature.quotes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDailyQuoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveQuoteLibraryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleQuoteFavouriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

@HiltViewModel
class QuotesViewModel @Inject constructor(
    private val toggleFavourite: ToggleQuoteFavouriteUseCase,
    observeDailyQuote: ObserveDailyQuoteUseCase,
    observeLibrary: ObserveQuoteLibraryUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val favouritesOnly = MutableStateFlow(false)
    private val spotlight = MutableStateFlow<Quote?>(null)

    val uiState: StateFlow<QuotesUiState> = combine(
        observeDailyQuote(),
        observeLibrary(),
        query,
        favouritesOnly,
        spotlight,
    ) { daily, library, searchTerm, onlyFavourites, spotlightQuote ->
        val visible = library.filter { quote ->
            (!onlyFavourites || quote.isFavourite) && quote.matches(searchTerm)
        }

        QuotesUiState(
            daily = daily,
            library = visible,
            query = searchTerm,
            favouritesOnly = onlyFavourites,
            isLoading = false,
            spotlight = spotlightQuote,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = QuotesUiState(),
    )

    fun onIntent(intent: QuotesIntent) {
        when (intent) {
            is QuotesIntent.QueryChanged -> query.value = intent.value
            QuotesIntent.ToggleFavouritesOnly -> favouritesOnly.value = !favouritesOnly.value
            is QuotesIntent.ToggleFavourite -> toggle(intent.quoteId, intent.favourite)
            QuotesIntent.SurpriseMe -> surprise()
        }
    }

    private fun toggle(quoteId: Int, favourite: Boolean) {
        viewModelScope.launch { toggleFavourite(quoteId = quoteId, favourite = favourite) }
    }

    private fun surprise() {
        val pool = uiState.value.library
        if (pool.isEmpty()) return

        spotlight.value = pool[Random.nextInt(pool.size)]
    }

    private fun Quote.matches(searchTerm: String): Boolean {
        val needle = searchTerm.trim()
        if (needle.isEmpty()) return true

        return text.contains(needle, ignoreCase = true) ||
            author.contains(needle, ignoreCase = true) ||
            category.contains(needle, ignoreCase = true)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
