package com.utb.subscriptionmanager.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utb.subscriptionmanager.data.local.SubscriptionRepository
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)

    val uiState: StateFlow<OverviewUiState> = combine(
        subscriptionRepository.observeSubscriptions(),
        selectedCategory
    ) { subscriptions, category ->
        val displayCurrency = Currency.CZK
        val rates = SubscriptionCalculator.DEFAULT_RATES_TO_EUR
        val today = LocalDate.now()

        val filtered = if (category == null) {
            subscriptions
        } else {
            subscriptions.filter { it.category == category }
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
            selectedCategory = category,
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
            hasAnySubscriptions = subscriptions.isNotEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OverviewUiState()
    )

    fun onCategorySelected(category: Category?) {
        selectedCategory.value = category
    }
}
