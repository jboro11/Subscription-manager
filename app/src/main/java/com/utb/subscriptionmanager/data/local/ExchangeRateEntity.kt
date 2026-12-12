package com.utb.subscriptionmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kurzy")
data class ExchangeRateEntity(
    @PrimaryKey val currencyCode: String,
    val rateToEur: Double,
    val updatedAtMillis: Long
)
