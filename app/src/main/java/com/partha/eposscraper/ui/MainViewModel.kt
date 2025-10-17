package com.partha.eposscraper.ui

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
        val missingPct: Double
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


    // Trigger to refresh data - send true to fetch immediately.
    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1)

    init {
        // Whenever month or year changes, trigger refresh
        viewModelScope.launch {
            combine(selectedMonthFlow, selectedYearFlow) { m, y -> m to y }
                .collect { (month, year) ->
                    fetchAndComputeMissing(month, year)
                }
        }
    }
    fun setSelectedMonth(month: Int) {
        viewModelScope.launch {
            dataStore.setSelectedMonth(month)
            // optionally trigger immediate refresh
            refresh()
        }
    }
//    fun setSelectedMonth(month: Int) = viewModelScope.launch {
//        dataStore.setSelectedMonth(month)
//    }

    fun setSelectedYear(year: Int) = viewModelScope.launch {
        dataStore.setSelectedYear(year)
    }


    fun refresh() {
        viewModelScope.launch { refreshTrigger.emit(Unit) }
    }

    /**
     * Fetch + compute missing SRCs + metrics.
     */
    private suspend fun fetchAndComputeMissing(month: Int, year: Int) {
        _uiState.value = UiState.Loading

        try {
            // Fetch present SRC list using scraper that hits FPS_Trans_Details.jsp
            val presentItems = repository.fetchSrcList(
                distCode = "312",
                fpsId = "131200100458",
                month = month.toString(),
                year = year.toString()
            )
            val canonicalPresent = presentItems.map { it.value.filter { c -> c.isDigit() } }.toSet()
            val canonicalMap = srcNameMap.mapKeys { (k, _) -> k.filter { it.isDigit() } }

            val missing = canonicalMap.entries
                .filter { (src, _) -> !canonicalPresent.contains(src) }
                .map { (src, names) -> MissingEntry(src, names) }
                .sortedBy { it.src }

            _uiState.value = UiState.Success(
                month = month,
                year = year,
                missing = missing,
                expectedCount = canonicalMap.size,
                presentCount = canonicalPresent.size,
                missingCount = (canonicalMap.size - canonicalPresent.size).coerceAtLeast(0),
                missingPct = if (canonicalMap.isEmpty()) 0.0 else ((canonicalMap.size - canonicalPresent.size) * 100.0 / canonicalMap.size)
            )
        } catch (e: Exception) {
            _uiState.value = UiState.Error(e.message ?: "Unknown error")
        }
    }

}

