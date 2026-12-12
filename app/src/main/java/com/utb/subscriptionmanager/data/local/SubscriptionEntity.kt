package com.utb.subscriptionmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.Subscription
import java.time.LocalDate

@Entity(tableName = "predplatna")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val price: Double,
    val currencyCode: String,
    val billingPeriod: String,
    val nextBillingEpochDay: Long,
    val category: String,
    val note: String = ""
)

fun SubscriptionEntity.toDomain(): Subscription = Subscription(
    id = id,
    name = name,
    price = price,
    currency = Currency.fromCode(currencyCode),
    billingPeriod = runCatching { BillingPeriod.valueOf(billingPeriod) }
        .getOrDefault(BillingPeriod.MONTHLY),
    nextBillingDate = LocalDate.ofEpochDay(nextBillingEpochDay),
    category = runCatching { Category.valueOf(category) }
        .getOrDefault(Category.OTHER),
    note = note
)

fun Subscription.toEntity(): SubscriptionEntity = SubscriptionEntity(
    id = id,
    name = name,
    price = price,
    currencyCode = currency.name,
    billingPeriod = billingPeriod.name,
    nextBillingEpochDay = nextBillingDate.toEpochDay(),
    category = category.name,
    note = note
)
