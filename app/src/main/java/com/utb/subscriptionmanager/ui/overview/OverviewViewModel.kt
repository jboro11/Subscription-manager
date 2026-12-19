package com.utb.subscriptionmanager.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utb.subscriptionmanager.data.local.PreferencesRepository
import com.utb.subscriptionmanager.data.local.SubscriptionRepository
import com.utb.subscriptionmanager.data.remote.CurrencyRepository
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.RefreshFailureReason
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

private data class OverviewControls(
    val selectedCategory: Category?,
    val isRefreshingRates: Boolean,
    val refreshError: RefreshFailureReason?
)

@HiltViewModel
class OverviewViewModel @Inject constructor(
    subscriptionRepository: SubscriptionRepository,
    preferencesRepository: PreferencesRepository,
    private val currencyRepository: CurrencyRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)
    private val isRefreshingRates = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<RefreshFailureReason?>(null)

    private val controls = combine(
        selectedCategory,
        isRefreshingRates,
        refreshError
    ) { category, refreshing, error ->
        OverviewControls(
            selectedCategory = category,
            isRefreshingRates = refreshing,
            refreshError = error
        )
    }

    val uiState: StateFlow<OverviewUiState> = combine(
        subscriptionRepository.observeSubscriptions(),
        currencyRepository.observeRates(),
        preferencesRepository.mainCurrency,
        controls
    ) { subscriptions, exchangeRates, displayCurrency, uiControls ->
        val rates = exchangeRates.ratesToEur
        val today = LocalDate.now()

        val filtered = if (uiControls.selectedCategory == null) {
            subscriptions
        } else {
            subscriptions.filter { it.category == uiControls.selectedCategory }
        }

        val items = filtered
            .map { sub ->
                OverviewSubscriptionItem(
                    subscription = sub,
                    resolvedNextBillingDate = SubscriptionCalculator.resolveNextBillingDate(
                        nextBillingDate = sub.nextBillingDate,
                        billingPeriod = sub.billingPeriod,
                        today = today
                    ),
                    daysUntilNextBilling = SubscriptionCalculator.daysUntilNextBilling(sub, today),
                    convertedPrice = SubscriptionCalculator.convert(
                        amount = sub.price,
                        from = sub.currency,
                        to = displayCurrency,
                        ratesToEur = rates
                    )
                )
            }
            .sortedWith(
                compareBy<OverviewSubscriptionItem> { it.daysUntilNextBilling }
                    .thenBy { it.subscription.name.lowercase() }
            )

        OverviewUiState(
            items = items,
            selectedCategory = uiControls.selectedCategory,
            displayCurrency = displayCurrency,
            totalMonthlyCost = SubscriptionCalculator.totalMonthlyCost(
                subscriptions = filtered,
                targetCurrency = displayCurrency,
                ratesToEur = rates
            ),
            totalYearlyCost = SubscriptionCalculator.totalYearlyCost(
                subscriptions = filtered,
                targetCurrency = displayCurrency,
                ratesToEur = rates
            ),
            hasAnySubscriptions = subscriptions.isNotEmpty(),
            ratesUpdatedAtMillis = exchangeRates.updatedAtMillis,
            isRefreshingRates = uiControls.isRefreshingRates,
            refreshError = uiControls.refreshError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OverviewUiState()
    )

    init {
        refreshRates()
    }

    fun onCategorySelected(category: Category?) {
        selectedCategory.value = category
    }

    fun refreshRates() {
        if (isRefreshingRates.value) return
        viewModelScope.launch {
            isRefreshingRates.value = true
            refreshError.value = null
            try {
                refreshError.value = currencyRepository.refreshRates()
            } finally {
                isRefreshingRates.value = false
            }
        }
    }
}
