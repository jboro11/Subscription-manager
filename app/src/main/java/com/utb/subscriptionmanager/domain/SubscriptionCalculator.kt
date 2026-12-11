package com.utb.subscriptionmanager.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object SubscriptionCalculator {

    val DEFAULT_RATES_TO_EUR: Map<Currency, Double> = mapOf(
        Currency.EUR to 1.0,
        Currency.CZK to 25.0,
        Currency.USD to 1.08,
        Currency.GBP to 0.85
    )

    fun convert(
        amount: Double,
        from: Currency,
        to: Currency,
        ratesToEur: Map<Currency, Double> = DEFAULT_RATES_TO_EUR
    ): Double {
        if (from == to) return amount
        val rateFrom = rateFor(from, ratesToEur)
        val rateTo = rateFor(to, ratesToEur)
        return (amount / rateFrom) * rateTo
    }

    fun monthlyPrice(
        subscription: Subscription,
        targetCurrency: Currency,
        ratesToEur: Map<Currency, Double> = DEFAULT_RATES_TO_EUR
    ): Double {
        val monthlyInSource = when (subscription.billingPeriod) {
            BillingPeriod.MONTHLY -> subscription.price
            BillingPeriod.YEARLY -> subscription.price / 12.0
        }
        return convert(monthlyInSource, subscription.currency, targetCurrency, ratesToEur)
    }

    fun yearlyPrice(
        subscription: Subscription,
        targetCurrency: Currency,
        ratesToEur: Map<Currency, Double> = DEFAULT_RATES_TO_EUR
    ): Double {
        val yearlyInSource = when (subscription.billingPeriod) {
            BillingPeriod.MONTHLY -> subscription.price * 12.0
            BillingPeriod.YEARLY -> subscription.price
        }
        return convert(yearlyInSource, subscription.currency, targetCurrency, ratesToEur)
    }

    fun totalMonthlyCost(
        subscriptions: List<Subscription>,
        targetCurrency: Currency,
        ratesToEur: Map<Currency, Double> = DEFAULT_RATES_TO_EUR
    ): Double = subscriptions.sumOf { monthlyPrice(it, targetCurrency, ratesToEur) }

    fun totalYearlyCost(
        subscriptions: List<Subscription>,
        targetCurrency: Currency,
        ratesToEur: Map<Currency, Double> = DEFAULT_RATES_TO_EUR
    ): Double = subscriptions.sumOf { yearlyPrice(it, targetCurrency, ratesToEur) }

    fun resolveNextBillingDate(
        nextBillingDate: LocalDate,
        billingPeriod: BillingPeriod,
        today: LocalDate = LocalDate.now()
    ): LocalDate {
        var resolved = nextBillingDate
        while (resolved.isBefore(today)) {
            resolved = when (billingPeriod) {
                BillingPeriod.MONTHLY -> resolved.plusMonths(1)
                BillingPeriod.YEARLY -> resolved.plusYears(1)
            }
        }
        return resolved
    }

    fun daysUntilNextBilling(
        subscription: Subscription,
        today: LocalDate = LocalDate.now()
    ): Long {
        val resolvedDate = resolveNextBillingDate(
            nextBillingDate = subscription.nextBillingDate,
            billingPeriod = subscription.billingPeriod,
            today = today
        )
        return ChronoUnit.DAYS.between(today, resolvedDate)
    }

    fun isDueWithinDays(
        subscription: Subscription,
        leadDays: Int,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (leadDays < 0) return false
        return daysUntilNextBilling(subscription, today) <= leadDays.toLong()
    }

    private fun rateFor(
        currency: Currency,
        ratesToEur: Map<Currency, Double>
    ): Double {
        if (currency == Currency.EUR) return 1.0
        val customRate = ratesToEur[currency]
        return if (customRate != null && customRate > 0.0) {
            customRate
        } else {
            DEFAULT_RATES_TO_EUR.getValue(currency)
        }
    }
}
