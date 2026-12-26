package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Quote

fun QuoteEntity.toDomain(): Quote = Quote(
    id = id,
    text = text,
    author = author,
    category = category,
    isDailyRotation = isDailyRotation,
    isFavourite = isFavourite,
)

fun Quote.toEntity(): QuoteEntity = QuoteEntity(
    id = id,
    text = text,
    author = author,
    category = category,
    isDailyRotation = isDailyRotation,
    isFavourite = isFavourite,
)
