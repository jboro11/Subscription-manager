package com.utb.subscriptionmanager.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.utb.subscriptionmanager.domain.Currency
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val preferencesFlow: Flow<Preferences> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val mainCurrency: Flow<Currency> = preferencesFlow.map { preferences ->
        val savedCode = preferences[KEY_MAIN_CURRENCY]
        if (savedCode != null) {
            Currency.fromCode(savedCode, fallback = DEFAULT_CURRENCY)
        } else {
            DEFAULT_CURRENCY
        }
    }

    val reminderLeadDays: Flow<Int> = preferencesFlow.map { preferences ->
        preferences[KEY_REMINDER_LEAD_DAYS] ?: DEFAULT_REMINDER_LEAD_DAYS
    }

    suspend fun setMainCurrency(currency: Currency) {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[KEY_MAIN_CURRENCY] = currency.name
        }
    }

    suspend fun setReminderLeadDays(days: Int) {
        val sanitizedDays = if (days in ALLOWED_LEAD_DAYS) days else DEFAULT_REMINDER_LEAD_DAYS
        context.userPreferencesDataStore.edit { preferences ->
            preferences[KEY_REMINDER_LEAD_DAYS] = sanitizedDays
        }
    }

    suspend fun getMainCurrencyOnce(): Currency = mainCurrency.first()

    suspend fun getReminderLeadDaysOnce(): Int = reminderLeadDays.first()

    companion object {
        val DEFAULT_CURRENCY = Currency.CZK
        const val DEFAULT_REMINDER_LEAD_DAYS = 3
        val ALLOWED_LEAD_DAYS = listOf(1, 3, 7)

        private val KEY_MAIN_CURRENCY = stringPreferencesKey("main_currency")
        private val KEY_REMINDER_LEAD_DAYS = intPreferencesKey("reminder_lead_days")
    }
}
