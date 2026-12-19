package com.utb.subscriptionmanager.domain

data class ExchangeRates(
    val ratesToEur: Map<Currency, Double> = SubscriptionCalculator.DEFAULT_RATES_TO_EUR,
    val updatedAtMillis: Long? = null
)
