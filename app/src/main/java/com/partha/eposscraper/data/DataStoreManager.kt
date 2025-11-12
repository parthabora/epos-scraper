package com.partha.eposscraper.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

private val Context.dataStore by preferencesDataStore("user_prefs")

class DataStoreManager(private val context: Context) {
    private val KEY_MONTH = intPreferencesKey("selected_month")
    private val KEY_YEAR  = intPreferencesKey("selected_year")
    private val KEY_REQUIRED_OCCURRENCES = intPreferencesKey("required_occurrences")

    val selectedMonthFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_MONTH] ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
    }

    val selectedYearFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_YEAR] ?: Calendar.getInstance().get(Calendar.YEAR)
    }

    val requiredOccurrencesFlow: Flow<Int> = context.dataStore.data.map { prefs ->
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
