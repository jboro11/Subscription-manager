package com.utb.subscriptionmanager.domain

import java.time.LocalDate

data class Subscription(
    val id: Long = 0L,
    val name: String,
    val price: Double,
    val currency: Currency,
    val billingPeriod: BillingPeriod,
    val nextBillingDate: LocalDate,
    val category: Category,
    val note: String = ""
)
