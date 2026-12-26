package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.DailyQuotePicker
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveDailyQuoteUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<Quote?> = quoteRepository.observeDailyPool().map { quotes ->
        DailyQuotePicker.pick(quotes = quotes, date = clockProvider.today())
    }
}
