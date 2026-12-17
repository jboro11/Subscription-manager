package com.utb.subscriptionmanager.ui.overview

import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.RefreshFailureReason
import com.utb.subscriptionmanager.domain.Subscription
import java.time.LocalDate

data class OverviewSubscriptionItem(
    val subscription: Subscription,
    val resolvedNextBillingDate: LocalDate,
    val daysUntilNextBilling: Long,
    val convertedPrice: Double
)

data class OverviewUiState(
    val items: List<OverviewSubscriptionItem> = emptyList(),
    val selectedCategory: Category? = null,
    val displayCurrency: Currency = Currency.CZK,
    val totalMonthlyCost: Double = 0.0,
    val totalYearlyCost: Double = 0.0,
    val hasAnySubscriptions: Boolean = false,
    val ratesUpdatedAtMillis: Long? = null,
    val isRefreshingRates: Boolean = false,
    val refreshError: RefreshFailureReason? = null
)
