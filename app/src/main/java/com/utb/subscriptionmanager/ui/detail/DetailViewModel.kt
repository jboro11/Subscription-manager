package com.utb.subscriptionmanager.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.utb.subscriptionmanager.data.local.SubscriptionRepository
import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.Subscription
import com.utb.subscriptionmanager.ui.navigation.DetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<DetailRoute>()

    private val _uiState = MutableStateFlow(
        DetailUiState(
            subscriptionId = route.subscriptionId,
            isLoading = route.subscriptionId != null
        )
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        route.subscriptionId?.let { id ->
            loadSubscription(id)
        }
    }

    private fun loadSubscription(id: Long) {
        viewModelScope.launch {
            val subscription = subscriptionRepository.getSubscription(id)
            if (subscription != null) {
                _uiState.update {
                    it.copy(
                        subscriptionId = subscription.id,
                        name = subscription.name,
                        priceText = formatPriceForInput(subscription.price),
                        currency = subscription.currency,
                        billingPeriod = subscription.billingPeriod,
                        nextBillingDate = subscription.nextBillingDate,
                        category = subscription.category,
                        note = subscription.note,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = false) }
    }

    fun onPriceChange(value: String) {
        _uiState.update { it.copy(priceText = value, priceError = false) }
    }

    fun onCurrencyChange(currency: Currency) {
        _uiState.update { it.copy(currency = currency) }
    }

    fun onBillingPeriodChange(period: BillingPeriod) {
        _uiState.update { it.copy(billingPeriod = period) }
    }

    fun onNextBillingDateChange(date: LocalDate) {
        _uiState.update { it.copy(nextBillingDate = date) }
    }

    fun onCategoryChange(category: Category) {
        _uiState.update { it.copy(category = category) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun save() {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        val parsedPrice = current.priceText.trim().replace(',', '.').toDoubleOrNull()

        val nameInvalid = trimmedName.isEmpty()
        val priceInvalid = parsedPrice == null || parsedPrice <= 0.0

        if (nameInvalid || priceInvalid) {
            _uiState.update {
                it.copy(nameError = nameInvalid, priceError = priceInvalid)
            }
            return
        }

        val subscription = Subscription(
            id = current.subscriptionId ?: 0L,
            name = trimmedName,
            price = parsedPrice,
            currency = current.currency,
            billingPeriod = current.billingPeriod,
            nextBillingDate = current.nextBillingDate,
            category = current.category,
            note = current.note.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            subscriptionRepository.saveSubscription(subscription)
            _uiState.update { it.copy(isSaving = false, isFinished = true) }
        }
    }

    fun delete() {
        val id = _uiState.value.subscriptionId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            subscriptionRepository.deleteSubscription(id)
            _uiState.update { it.copy(isSaving = false, isFinished = true) }
        }
    }

    private fun formatPriceForInput(price: Double): String {
        return if (price % 1.0 == 0.0) {
            price.toLong().toString()
        } else {
            price.toString()
        }
    }
}
