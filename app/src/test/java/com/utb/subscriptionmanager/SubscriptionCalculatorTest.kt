package com.utb.subscriptionmanager

import com.utb.subscriptionmanager.domain.BillingPeriod
import com.utb.subscriptionmanager.domain.Category
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.Subscription
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SubscriptionCalculatorTest {

    @Test
    fun convertCrossCurrencyAndNormalizePeriods() {
        val ratesToEur = mapOf(
            Currency.EUR to 1.0,
            Currency.CZK to 25.0,
            Currency.USD to 1.25,
            Currency.GBP to 0.85
        )

        // 10 USD -> 8 EUR -> 200 CZK
        val converted = SubscriptionCalculator.convert(
            amount = 10.0,
            from = Currency.USD,
            to = Currency.CZK,
            ratesToEur = ratesToEur
        )
        assertEquals(200.0, converted, 0.001)

        val yearlySub = Subscription(
            id = 1L,
            name = "JetBrains",
            price = 120.0,
            currency = Currency.EUR,
            billingPeriod = BillingPeriod.YEARLY,
            nextBillingDate = LocalDate.of(2026, 12, 20),
            category = Category.SOFTWARE
        )
        val monthlySub = Subscription(
            id = 2L,
            name = "Spotify",
            price = 200.0,
            currency = Currency.CZK,
            billingPeriod = BillingPeriod.MONTHLY,
            nextBillingDate = LocalDate.of(2026, 12, 20),
            category = Category.MUSIC
        )

        // 120 EUR / 12 = 10 EUR = 250 CZK monthly; + 200 CZK = 450 CZK total monthly
        assertEquals(
            250.0,
            SubscriptionCalculator.monthlyPrice(yearlySub, Currency.CZK, ratesToEur),
            0.001
        )
        assertEquals(
            450.0,
            SubscriptionCalculator.totalMonthlyCost(
                subscriptions = listOf(yearlySub, monthlySub),
                targetCurrency = Currency.CZK,
                ratesToEur = ratesToEur
            ),
            0.001
        )
        assertEquals(
            5400.0,
            SubscriptionCalculator.totalYearlyCost(
                subscriptions = listOf(yearlySub, monthlySub),
                targetCurrency = Currency.CZK,
                ratesToEur = ratesToEur
            ),
            0.001
        )
    }

    @Test
    fun advancePastBillingDateAndDetectDueWithinLeadDays() {
        val today = LocalDate.of(2026, 12, 19)

        val pastMonthlySub = Subscription(
            id = 1L,
            name = "Netflix",
            price = 259.0,
            currency = Currency.CZK,
            billingPeriod = BillingPeriod.MONTHLY,
            nextBillingDate = LocalDate.of(2026, 10, 21),
            category = Category.STREAMING
        )

        val resolvedDate = SubscriptionCalculator.resolveNextBillingDate(
            nextBillingDate = pastMonthlySub.nextBillingDate,
            billingPeriod = pastMonthlySub.billingPeriod,
            today = today
        )
        assertEquals(LocalDate.of(2026, 12, 21), resolvedDate)
        assertEquals(2L, SubscriptionCalculator.daysUntilNextBilling(pastMonthlySub, today))
        assertTrue(SubscriptionCalculator.isDueWithinDays(pastMonthlySub, leadDays = 3, today = today))
        assertFalse(SubscriptionCalculator.isDueWithinDays(pastMonthlySub, leadDays = 1, today = today))
    }
}
