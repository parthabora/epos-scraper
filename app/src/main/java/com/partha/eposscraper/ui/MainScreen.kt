package com.partha.eposscraper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.partha.eposscraper.ErrorScreen
import com.partha.eposscraper.LoadingScreen
import com.partha.eposscraper.model.MissingEntry
import com.partha.eposscraper.ui.components.MonthPickerRow
import kotlinx.coroutines.launch
import com.partha.eposscraper.ui.components.ReportHeader
import com.partha.eposscraper.ui.components.YearPickerRow
import com.partha.eposscraper.ui.share.shareReportAsImage

@Composable
fun MainScreenEntry(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background)) {
        when (state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen((state as UiState.Error).message) {
                coroutineScope.launch {
                    val s = state as? UiState.Success
                    viewModel.setSelectedMonth(s?.month ?: 1)
                }
            }
            is UiState.Success -> {
                val s = state as UiState.Success
                ReportScreen(
                    month = s.month,
                    year = s.year,
                    expected = s.expectedCount,
                    present = s.presentCount,
                    missing = s.missingCount,
                    missingList = s.missing,
                    requiredOccurrences = s.requiredOccurrences,
                    onShare = {
                        coroutineScope.launch {
                            shareReportAsImage(context, s)
                        }
                    },
                    onMonthChange = { viewModel.setSelectedMonth(it) },
                    onYearChange = { viewModel.setSelectedYear(it) },
                    onRequiredOccurrencesChange = { viewModel.setRequiredOccurrences(it) }
                )
            }
            else -> IdleScreen()
        }
    }
}

@Composable
fun IdleScreen() {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
        verticalArrangement = Arrangement.Center) {
        Text("Press 'Scrape' to fetch data from ePOS")
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ReportScreen(
    month: Int,
    year: Int,
    expected: Int,
    present: Int,
    missing: Int,
    missingList: List<MissingEntry>,
    requiredOccurrences: Int,
    onShare: () -> Unit,
    onMonthChange: (Int) -> Unit,
    onYearChange: (Int) -> Unit,
    onRequiredOccurrencesChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Month + Year selector row
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MonthPickerRow(selectedMonth = month, onMonthSelected = onMonthChange)
            YearPickerRow(selectedYear = year, onYearSelected = onYearChange)
        }

        Spacer(Modifier.height(12.dp))
        RequiredOccurrencesRow(requiredOccurrences, onRequiredOccurrencesChange)
        Spacer(Modifier.height(16.dp))
        ReportHeader(expected, present, missing)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            itemsIndexed(missingList) { index, entry ->
                Card(elevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("${index + 1}. ${entry.src}", fontFamily = FontFamily.Monospace)
                        Text(
                            "Found ${entry.actualCount} of $requiredOccurrences",
                            style = MaterialTheme.typography.caption
                        )
                        Text(
                            entry.names.joinToString(", "),
                            style = MaterialTheme.typography.body2,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onShare,
            modifier = Modifier.align(Alignment.End),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = "Share")
            Spacer(Modifier.width(8.dp))
            Text("Share Report")
        }
    }
}

@Composable
private fun RequiredOccurrencesRow(
    requiredOccurrences: Int,
    onRequiredOccurrencesChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Required occurrences per SRC")
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onRequiredOccurrencesChange((requiredOccurrences - 1).coerceAtLeast(1)) }) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease required occurrences")
            }
            Text(
                "$requiredOccurrences",
                style = MaterialTheme.typography.h6,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = { onRequiredOccurrencesChange((requiredOccurrences + 1).coerceAtMost(12)) }) {
                Icon(Icons.Default.Add, contentDescription = "Increase required occurrences")
            }
        }
    }
}

