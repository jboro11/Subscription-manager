package com.utb.subscriptionmanager.ui.stats

import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.Subscription

data class CategorySpendItem(
    val category: Category,
    val monthlyAmount: Double,
    val share: Float
)

data class StatsUiState(
    val categorySpends: List<CategorySpendItem> = emptyList(),
    val totalMonthlyCost: Double = 0.0,
    val totalYearlyCost: Double = 0.0,
    val subscriptions: List<Subscription> = emptyList(),
    val mainCurrency: Currency = Currency.CZK,
    val reminderLeadDays: Int = 3,
    val hasAnySubscriptions: Boolean = false
)
