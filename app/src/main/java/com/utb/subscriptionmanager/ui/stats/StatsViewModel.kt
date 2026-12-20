package com.utb.subscriptionmanager.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utb.subscriptionmanager.data.local.PreferencesRepository
import com.utb.subscriptionmanager.data.local.SubscriptionRepository
import com.utb.subscriptionmanager.data.remote.CurrencyRepository
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import com.utb.subscriptionmanager.worker.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    subscriptionRepository: SubscriptionRepository,
    currencyRepository: CurrencyRepository,
    private val preferencesRepository: PreferencesRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        subscriptionRepository.observeSubscriptions(),
        currencyRepository.observeRates(),
        preferencesRepository.mainCurrency,
        preferencesRepository.reminderLeadDays
    ) { subscriptions, exchangeRates, mainCurrency, leadDays ->
        val rates = exchangeRates.ratesToEur
        val totalMonthly = SubscriptionCalculator.totalMonthlyCost(
            subscriptions = subscriptions,
            targetCurrency = mainCurrency,
            ratesToEur = rates
        )
        val totalYearly = SubscriptionCalculator.totalYearlyCost(
            subscriptions = subscriptions,
            targetCurrency = mainCurrency,
            ratesToEur = rates
        )

        val categorySpends = subscriptions
            .groupBy { it.category }
            .map { (category, categorySubscriptions) ->
                val monthly = SubscriptionCalculator.totalMonthlyCost(
                    subscriptions = categorySubscriptions,
                    targetCurrency = mainCurrency,
                    ratesToEur = rates
                )
                val share = if (totalMonthly > 0.0) {
                    (monthly / totalMonthly).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                CategorySpendItem(
                    category = category,
                    monthlyAmount = monthly,
                    share = share
                )
            }
            .sortedByDescending { it.monthlyAmount }

        StatsUiState(
            categorySpends = categorySpends,
            totalMonthlyCost = totalMonthly,
            totalYearlyCost = totalYearly,
            subscriptions = subscriptions,
            mainCurrency = mainCurrency,
            reminderLeadDays = leadDays,
            hasAnySubscriptions = subscriptions.isNotEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun onMainCurrencySelected(currency: Currency) {
        viewModelScope.launch {
            preferencesRepository.setMainCurrency(currency)
        }
    }

    fun onReminderLeadDaysSelected(days: Int) {
        viewModelScope.launch {
            preferencesRepository.setReminderLeadDays(days)
        }
    }

    fun sendTestNotification(): Boolean = notificationHelper.showTestNotification()
}
