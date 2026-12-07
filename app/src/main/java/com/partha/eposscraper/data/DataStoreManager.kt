package com.partha.eposscraper.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.util.Calendar

private val Context.dataStore by preferencesDataStore("user_prefs")

class DataStoreManager(private val context: Context) {
    private val KEY_MONTH = intPreferencesKey("selected_month")
    private val KEY_YEAR  = intPreferencesKey("selected_year")
    private val KEY_REQUIRED_OCCURRENCES = intPreferencesKey("required_occurrences")

    /**
     * DataStore.data can emit an [IOException] on a corrupt/failed read. Without this
     * guard the exception propagates into whatever collects the derived flows and
     * permanently cancels that collector. Degrade to empty prefs so the defaults apply.
     */
    private val preferences = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    val selectedMonthFlow = preferences.map { prefs ->
        ((prefs[KEY_MONTH]
            ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)))
            .coerceIn(1, 12)
    }

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    val selectedYearFlow = preferences.map { prefs ->
        (prefs[KEY_YEAR] ?: currentYear)
            .coerceIn(currentYear - 1, currentYear + 10)
    }

    val requiredOccurrencesFlow: Flow<Int> = preferences.map { prefs ->
        prefs[KEY_REQUIRED_OCCURRENCES] ?: 4
    }

    suspend fun setSelectedMonth(month: Int) {
        context.dataStore.edit { it[KEY_MONTH] = month }
    }

    suspend fun setSelectedYear(year: Int) {
        context.dataStore.edit { it[KEY_YEAR] = year }
    }

    suspend fun setRequiredOccurrences(value: Int) {
        context.dataStore.edit { it[KEY_REQUIRED_OCCURRENCES] = value }
    }
}
