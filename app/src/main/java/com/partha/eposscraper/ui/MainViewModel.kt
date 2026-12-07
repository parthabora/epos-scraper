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
 * The user's persisted selection. Always available, independent of whether the
 * network report loaded — this is what the month/year picker binds to.
 */
data class Selection(
    val month: Int,
    val year: Int,
    val required: Int
)

/**
 * Content-only state for the report area. Does NOT carry month/year — those come
 * from [MainViewModel.selection] so the picker stays usable in every state.
 */
sealed class ReportState {
    object Idle : ReportState()
    object Loading : ReportState()
    data class Success(
        val missing: List<MissingEntry>,
        val expectedCount: Int,
        val presentCount: Int,
        val missingCount: Int,
        val missingPct: Double
    ) : ReportState()
    data class Error(val message: String) : ReportState()
}

/**
 * State of the captcha challenge the user must solve before a report can be fetched.
 */
sealed class CaptchaState {
    object Loading : CaptchaState()
    data class Ready(val imageBytes: ByteArray, val salt: String) : CaptchaState()
    data class Error(val message: String) : CaptchaState()
}

/**
 * MainViewModel
 *
 * Responsibilities:
 * - Expose the persisted month/year/required selection ([selection]) as an always-available
 *   source of truth for the picker, independent of the report load result.
 * - Manage the captcha challenge ([captcha]) — the API now requires a user-solved captcha + salt.
 * - Fetch the report on explicit [submit] (captcha is single-use, so it can't auto-refetch).
 */
class MainViewModel(
    private val repository: Repository,
    private val srcNameMap: Map<String, List<String>>,
    private val dataStore: DataStoreManager // your existing persistence wrapper
) : ViewModel() {

    // Always-available selection, derived straight from DataStore. Survives network errors.
    val selection: StateFlow<Selection?> =
        combine(
            dataStore.selectedMonthFlow,
            dataStore.selectedYearFlow,
            dataStore.requiredOccurrencesFlow
        ) { month, year, required -> Selection(month, year, required) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _captcha = MutableStateFlow<CaptchaState>(CaptchaState.Loading)
    val captcha: StateFlow<CaptchaState> = _captcha.asStateFlow()

    private val _report = MutableStateFlow<ReportState>(ReportState.Idle)
    val report: StateFlow<ReportState> = _report.asStateFlow()

    init {
        // Load an initial captcha so the user can submit right away.
        refreshCaptcha()

        // Changing the selection invalidates any shown report — force a fresh fetch.
        // drop(1) skips the initial DataStore emission so we don't clobber the Idle state.
        viewModelScope.launch {
            selection.filterNotNull().drop(1).collect {
                _report.value = ReportState.Idle
            }
        }
    }

    fun setSelectedMonth(month: Int) {
        viewModelScope.launch {
            dataStore.setSelectedMonth(month)
        }
    }

    fun setSelectedYear(year: Int) = viewModelScope.launch {
        dataStore.setSelectedYear(year)
    }

    fun setRequiredOccurrences(value: Int) {
        val clamped = value.coerceIn(1, 12)
        viewModelScope.launch {
            dataStore.setRequiredOccurrences(clamped)
        }
    }

    /** Fetch a new captcha image + salt (also refreshes the session cookie). */
    fun refreshCaptcha() {
        viewModelScope.launch {
            _captcha.value = CaptchaState.Loading
            _captcha.value = try {
                val c = repository.fetchCaptcha()
                CaptchaState.Ready(imageBytes = c.imageBytes, salt = c.salt)
            } catch (e: Exception) {
                Log.e("MainViewModel", "❌ fetchCaptcha failed", e)
                CaptchaState.Error(e.message ?: "Failed to load captcha")
            }
        }
    }

    /**
     * Submit the report request for the current selection using the user-entered [captchaText]
     * and the salt from the currently loaded captcha. Refreshes the captcha afterwards since it
     * is single-use.
     */
    fun submit(captchaText: String) {
        val sel = selection.value ?: return
        val ready = _captcha.value as? CaptchaState.Ready ?: return
        viewModelScope.launch {
            _report.value = ReportState.Loading
            _report.value = fetchAndComputeMissing(
                month = sel.month,
                year = sel.year,
                requiredOccurrencesPerSrc = sel.required,
                captcha = captchaText,
                salt = ready.salt
            )
            // Captcha is consumed by the request above — get a fresh one for the next submit.
            refreshCaptcha()
        }
    }

    /**
     * Fetch + compute missing SRCs + metrics for the given selection.
     * Returns a [ReportState] instead of mutating shared state so it composes cleanly.
     */
    private suspend fun fetchAndComputeMissing(
        month: Int,
        year: Int,
        requiredOccurrencesPerSrc: Int,
        captcha: String,
        salt: String
    ): ReportState {
        return try {
            // NEW API call (JSON endpoint)
            val report = repository.fetchReportData(month, year, captcha, salt)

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

            ReportState.Success(
                missing = missing,
                expectedCount = expectedCount,
                presentCount = presentCount,
                missingCount = missingCount,
                missingPct = missingPct
            )

        } catch (e: Exception) {
            Log.e("MainViewModel", "❌ fetchAndComputeMissing failed", e)
            ReportState.Error(e.message ?: "Unknown error")
        }
    }
}
