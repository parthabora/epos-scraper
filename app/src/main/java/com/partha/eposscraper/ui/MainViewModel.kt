package com.partha.eposscraper.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.partha.eposscraper.data.DataStoreManager
import com.partha.eposscraper.model.MissingEntry
import com.partha.eposscraper.repo.Repository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for Compose to render.
 */
sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(
        val month: Int,
        val year: Int,
        val missing: List<MissingEntry>,
        val expectedCount: Int,
        val presentCount: Int,
        val missingCount: Int,
        val missingPct: Double,
        val requiredOccurrences: Int
    ) : UiState()
    data class Error(val message: String) : UiState()
}
/**
 * MainViewModel
 *
 * Responsibilities:
 * - Manage selected month (persisted via DataStoreManager)
 * - Fetch present SRCs via repository (plug your implementation)
 * - Compute missing entries using srcNameMap
 * - Expose UI state as StateFlow
 */
class MainViewModel(
    private val repository: Repository,
    private val srcNameMap: Map<String, List<String>>,
    private val dataStore: DataStoreManager // your existing persistence wrapper
) : ViewModel() {

    // Combine DataStore selected month with user-triggered fetches
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Combine month + year selections
    private val selectedMonthFlow = dataStore.selectedMonthFlow
    private val selectedYearFlow = dataStore.selectedYearFlow
    private val requiredOccurrencesFlow = dataStore.requiredOccurrencesFlow

    private var latestSelection: Triple<Int, Int, Int>? = null

    init {
        // Whenever month, year or required occurrences change, trigger refresh
        viewModelScope.launch {
            combine(selectedMonthFlow, selectedYearFlow, requiredOccurrencesFlow) { m, y, req ->
                Triple(m, y, req)
            }.collect { (month, year, required) ->
                latestSelection = Triple(month, year, required)
                fetchAndComputeMissing(month, year, required)
                }
        }
    }
    fun setSelectedMonth(month: Int) {
        viewModelScope.launch {
            dataStore.setSelectedMonth(month)
        }
    }
//    fun setSelectedMonth(month: Int) = viewModelScope.launch {
//        dataStore.setSelectedMonth(month)
//    }

    fun setSelectedYear(year: Int) = viewModelScope.launch {
        dataStore.setSelectedYear(year)
    }

    fun setRequiredOccurrences(value: Int) {
        val clamped = value.coerceIn(1, 12)
        viewModelScope.launch {
            dataStore.setRequiredOccurrences(clamped)
        }
    }

    fun refresh() {
        latestSelection?.let { (month, year, required) ->
            viewModelScope.launch {
                fetchAndComputeMissing(month, year, required)
            }
        }
    }

    /**
     * Fetch + compute missing SRCs + metrics.
     */
    private suspend fun fetchAndComputeMissing(
        month: Int,
        year: Int,
        requiredOccurrencesPerSrc: Int
    ) {
        _uiState.value = UiState.Loading

        try {
            // NEW API call (JSON endpoint)
            val report = repository.fetchReportData(month, year)

            Log.d("MainViewModel", "👉 present SRC size: ${report.presentSrcs.size}")

            // Count occurrences of each SRC
            val canonicalCounts = report.presentSrcs
                .map { it.filter { c -> c.isDigit() } }
                .filter { it.isNotEmpty() }
                .groupingBy { it }
                .eachCount()

            // Normalize keys of mapping
            val canonicalMap = srcNameMap.mapKeys { (k, _) -> k.filter { it.isDigit() } }

            // Compute missing entries
            val missing = canonicalMap.entries
                .mapNotNull { (src, names) ->
                    val actualCount = canonicalCounts[src] ?: 0

                    if (actualCount >= requiredOccurrencesPerSrc) {
                        null
                    } else {
                        MissingEntry(src, names, actualCount)
                    }
                }
                .sortedBy { it.src }

            val expectedCount = canonicalMap.size

            val presentCount = canonicalMap.count { (src, _) ->
                (canonicalCounts[src] ?: 0) >= requiredOccurrencesPerSrc
            }

            val missingCount = expectedCount - presentCount

            val missingPct =
                if (expectedCount == 0) 0.0
                else (missingCount * 100.0 / expectedCount)

            _uiState.value = UiState.Success(
                month = month,
                year = year,
                missing = missing,
                expectedCount = expectedCount,
                presentCount = presentCount,
                missingCount = missingCount,
                missingPct = missingPct,
                requiredOccurrences = requiredOccurrencesPerSrc
            )

        } catch (e: Exception) {
            Log.e("MainViewModel", "❌ fetchAndComputeMissing failed", e)

            _uiState.value = UiState.Error(
                e.message ?: "Unknown error"
            )
        }
    }
}

