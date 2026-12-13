package com.utb.subscriptionmanager.ui.common

import com.utb.subscriptionmanager.domain.Currency
import java.text.NumberFormat
import java.util.Locale

private val CZECH_LOCALE: Locale = Locale.forLanguageTag("cs-CZ")

fun formatPrice(amount: Double, currency: Currency): String {
    val formatter = NumberFormat.getNumberInstance(CZECH_LOCALE).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return "${formatter.format(amount)} ${currency.symbol}"
}
