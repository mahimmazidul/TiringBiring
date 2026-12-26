package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import javax.inject.Inject

class ToggleQuoteFavouriteUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
) {
    suspend operator fun invoke(quoteId: Int, favourite: Boolean) {
        quoteRepository.setFavourite(quoteId = quoteId, favourite = favourite)
    }
}
