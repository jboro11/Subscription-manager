package com.utb.subscriptionmanager.ui.detail

import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import java.time.LocalDate

data class DetailUiState(
    val subscriptionId: Long? = null,
    val name: String = "",
    val priceText: String = "",
    val currency: Currency = Currency.CZK,
    val billingPeriod: BillingPeriod = BillingPeriod.MONTHLY,
    val nextBillingDate: LocalDate = LocalDate.now().plusMonths(1),
    val category: Category = Category.STREAMING,
    val note: String = "",
    val nameError: Boolean = false,
    val priceError: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isFinished: Boolean = false
) {
    val isEditMode: Boolean
        get() = subscriptionId != null
}
