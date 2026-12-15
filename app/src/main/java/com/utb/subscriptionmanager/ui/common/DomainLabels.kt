package com.utb.subscriptionmanager.ui.common

import androidx.annotation.StringRes
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.RefreshFailureReason

@StringRes
fun Category.labelRes(): Int = when (this) {
    Category.STREAMING -> R.string.category_streaming
    Category.SOFTWARE -> R.string.category_software
    Category.GAMES -> R.string.category_games
    Category.MUSIC -> R.string.category_music
    Category.OTHER -> R.string.category_other
}

@StringRes
fun BillingPeriod.labelRes(): Int = when (this) {
    BillingPeriod.MONTHLY -> R.string.period_monthly
    BillingPeriod.YEARLY -> R.string.period_yearly
}

@StringRes
fun RefreshFailureReason.messageRes(): Int = when (this) {
    RefreshFailureReason.NO_INTERNET -> R.string.rates_error_no_internet
    RefreshFailureReason.TIMEOUT -> R.string.rates_error_timeout
    RefreshFailureReason.SERVER_ERROR -> R.string.rates_error_server
    RefreshFailureReason.UNKNOWN -> R.string.rates_error_unknown
}
