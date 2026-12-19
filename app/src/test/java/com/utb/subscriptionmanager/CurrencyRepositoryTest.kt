package com.utb.subscriptionmanager

import com.utb.subscriptionmanager.data.local.ExchangeRateDao
import com.utb.subscriptionmanager.data.local.ExchangeRateEntity
import com.utb.subscriptionmanager.data.remote.CurrencyRepository
import com.utb.subscriptionmanager.data.remote.ExchangeRatesResponse
import com.utb.subscriptionmanager.data.remote.FrankfurterApi
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.RefreshFailureReason
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

private class FakeExchangeRateDao(
    initial: List<ExchangeRateEntity> = emptyList()
) : ExchangeRateDao {
    private val state = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<ExchangeRateEntity>> = state

    override suspend fun upsertAll(rates: List<ExchangeRateEntity>) {
        state.value = rates
    }
}

private class FailingFrankfurterApi : FrankfurterApi {
    override suspend fun getLatestRates(base: String, symbols: String): ExchangeRatesResponse {
        throw IOException("No network")
    }
}

class CurrencyRepositoryTest {

    @Test
    fun offlineRefreshPreservesCachedRatesInRoom() = runTest {
        val cachedTimestamp = 1_765_000_000_000L
        val dao = FakeExchangeRateDao(
            initial = listOf(
                ExchangeRateEntity("EUR", 1.0, cachedTimestamp),
                ExchangeRateEntity("CZK", 25.4, cachedTimestamp),
                ExchangeRateEntity("USD", 1.12, cachedTimestamp),
                ExchangeRateEntity("GBP", 0.84, cachedTimestamp)
            )
        )
        val repository = CurrencyRepository(
            frankfurterApi = FailingFrankfurterApi(),
            exchangeRateDao = dao
        )

        val error = repository.refreshRates()
        val rates = repository.observeRates().first()

        assertEquals(RefreshFailureReason.NO_INTERNET, error)
        assertEquals(cachedTimestamp, rates.updatedAtMillis)
        assertEquals(25.4, rates.ratesToEur.getValue(Currency.CZK), 0.0001)
        assertEquals(1.12, rates.ratesToEur.getValue(Currency.USD), 0.0001)
    }
}
