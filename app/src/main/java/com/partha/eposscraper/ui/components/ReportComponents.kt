package com.partha.eposscraper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MonthPickerRow(selectedMonth: Int, onMonthSelected: (Int) -> Unit) {
    val months = (1..12).toList()
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val selectedLabel = monthNames.getOrNull((selectedMonth - 1).coerceIn(0, 11)) ?: selectedMonth.toString()
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("Month: $selectedLabel") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            months.forEach { m ->
                DropdownMenuItem(onClick = { expanded = false; onMonthSelected(m) }) {
                    Text(monthNames[m - 1])
                }
            }
        }
    }
}

@Composable
fun YearPickerRow(selectedYear: Int, onYearSelected: (Int) -> Unit) {
    val currentYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    val years = (currentYear - 1..currentYear + 10).toList()
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("Year: $selectedYear") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            years.forEach { y ->
                DropdownMenuItem(onClick = { expanded = false; onYearSelected(y) }) {
                    Text("$y")
                }
            }
        }
    }
}

@Composable
fun ReportHeader(expected: Int, present: Int, missing: Int) {
    Card(
        elevation = 4.dp,
        backgroundColor = MaterialTheme.colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiChip(label = "Expected", value = "$expected")
                KpiChip(label = "Present", value = "$present")
                KpiChip(label = "Missing", value = "$missing", emphasize = true)
                val successPct = if (expected == 0) 0.0 else present * 100.0 / expected
                KpiChip(
                    label = "Sold",
                    value = "${String.format("%.1f", successPct)}%"
                )
            }
        }
    }
}

@Composable
fun KpiChip(label: String, value: String, emphasize: Boolean = false) {
    val color =
        if (emphasize) MaterialTheme.colors.error.copy(alpha = 0.2f) else MaterialTheme.colors.primary.copy(
            alpha = 0.15f
        )
    Card(backgroundColor = color, elevation = 2.dp) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.caption)
            Text(value, style = MaterialTheme.typography.body1)
        }
    }
}

