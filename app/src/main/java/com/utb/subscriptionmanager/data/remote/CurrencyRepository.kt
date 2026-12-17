package com.utb.subscriptionmanager.data.remote

import com.utb.subscriptionmanager.data.local.ExchangeRateDao
import com.utb.subscriptionmanager.data.local.ExchangeRateEntity
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.domain.ExchangeRates
import com.utb.subscriptionmanager.domain.RefreshFailureReason
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyRepository @Inject constructor(
    private val frankfurterApi: FrankfurterApi,
    private val exchangeRateDao: ExchangeRateDao
) {

    fun observeRates(): Flow<ExchangeRates> =
        exchangeRateDao.observeAll().map { entities ->
            entities.toExchangeRates()
        }

    suspend fun refreshRates(): RefreshFailureReason? {
        return try {
            val response = frankfurterApi.getLatestRates()
            val nowMillis = System.currentTimeMillis()
            val entities = response.toEntities(updatedAtMillis = nowMillis)

            if (entities.size <= 1) {
                return RefreshFailureReason.SERVER_ERROR
            }

            exchangeRateDao.upsertAll(entities)
            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            RefreshFailureReason.TIMEOUT
        } catch (_: IOException) {
            RefreshFailureReason.NO_INTERNET
        } catch (_: HttpException) {
            RefreshFailureReason.SERVER_ERROR
        } catch (_: SerializationException) {
            RefreshFailureReason.SERVER_ERROR
        } catch (_: Exception) {
            RefreshFailureReason.UNKNOWN
        }
    }
}

private fun List<ExchangeRateEntity>.toExchangeRates(): ExchangeRates {
    if (isEmpty()) {
        return ExchangeRates(
            ratesToEur = SubscriptionCalculator.DEFAULT_RATES_TO_EUR,
            updatedAtMillis = null
        )
    }

    val mergedRates = SubscriptionCalculator.DEFAULT_RATES_TO_EUR.toMutableMap()
    for (entity in this) {
        val currency = Currency.entries.firstOrNull {
            it.name.equals(entity.currencyCode, ignoreCase = true)
        } ?: continue
        if (entity.rateToEur > 0.0) {
            mergedRates[currency] = entity.rateToEur
        }
    }
    mergedRates[Currency.EUR] = 1.0

    return ExchangeRates(
        ratesToEur = mergedRates.toMap(),
        updatedAtMillis = maxOf { it.updatedAtMillis }
    )
}

private fun ExchangeRatesResponse.toEntities(updatedAtMillis: Long): List<ExchangeRateEntity> {
    val entities = mutableListOf(
        ExchangeRateEntity(
            currencyCode = Currency.EUR.name,
            rateToEur = 1.0,
            updatedAtMillis = updatedAtMillis
        )
    )

    for ((code, rate) in rates) {
        val currency = Currency.entries.firstOrNull {
            it.name.equals(code, ignoreCase = true)
        } ?: continue
        if (currency != Currency.EUR && rate > 0.0) {
            entities.add(
                ExchangeRateEntity(
                    currencyCode = currency.name,
                    rateToEur = rate,
                    updatedAtMillis = updatedAtMillis
                )
            )
        }
    }

    return entities
}
