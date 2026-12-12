package com.utb.subscriptionmanager.ui.common

import androidx.annotation.StringRes
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category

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
