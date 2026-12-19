package com.utb.subscriptionmanager.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ExchangeRatesResponse(
    val amount: Double = 1.0,
    val base: String = "EUR",
    val date: String = "",
    val rates: Map<String, Double> = emptyMap()
)
