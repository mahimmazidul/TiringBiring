package com.mahimmazidul.tiringbiring.core.data.local.seed

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The shape of `assets/quotes.json`, shipped with the app. */
@Serializable
data class QuoteSeed(
    val id: Int,
    val text: String,
    val author: String,
    val category: String,
    @SerialName("daily")
    val isDailyRotation: Boolean = false,
)
