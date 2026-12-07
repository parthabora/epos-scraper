package com.partha.eposscraper.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.partha.eposscraper.ErrorScreen
import com.partha.eposscraper.LoadingScreen
import com.partha.eposscraper.ui.components.MonthPickerRow
import com.partha.eposscraper.ui.components.ReportHeader
import com.partha.eposscraper.ui.components.YearPickerRow
import com.partha.eposscraper.ui.share.shareReportAsImage
import kotlinx.coroutines.launch

@Composable
fun MainScreenEntry(viewModel: MainViewModel) {
    val selection by viewModel.selection.collectAsState()
    val report by viewModel.report.collectAsState()
    val captcha by viewModel.captcha.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Surface(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colors.background)) {
        val sel = selection
        if (sel == null) {
            // Selection not yet loaded from DataStore.
            LoadingScreen()
        } else {
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)) {
                // Month + Year selector row — ALWAYS visible, bound to the persisted
                // selection, so it stays usable during loading and after errors.
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MonthPickerRow(
                        selectedMonth = sel.month,
                        onMonthSelected = { viewModel.setSelectedMonth(it) })
                    YearPickerRow(
                        selectedYear = sel.year,
                        onYearSelected = { viewModel.setSelectedYear(it) })
                }
                Spacer(Modifier.height(12.dp))
                RequiredOccurrencesRow(sel.required, { viewModel.setRequiredOccurrences(it) })
                Spacer(Modifier.height(12.dp))

                // Captcha challenge + Load action. The API requires a user-solved captcha,
                // so fetching a report is an explicit action rather than automatic.
                CaptchaSection(
                    captcha = captcha,
                    reportLoading = report is ReportState.Loading,
                    onRefresh = { viewModel.refreshCaptcha() },
                    onSubmit = { code -> viewModel.submit(code) }
                )
                Spacer(Modifier.height(16.dp))

                // Content area only — swaps on report state. The picker above is untouched.
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()) {
                    when (val r = report) {
                        is ReportState.Idle -> IdleScreen()
                        is ReportState.Loading -> LoadingScreen()
                        is ReportState.Error -> ErrorScreen(r.message) { viewModel.refreshCaptcha() }
                        is ReportState.Success -> ReportBody(
                            report = r,
                            requiredOccurrences = sel.required,
                            onShare = {
                                coroutineScope.launch {
                                    shareReportAsImage(context, r, sel)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaptchaSection(
    captcha: CaptchaState,
    reportLoading: Boolean,
    onRefresh: () -> Unit,
    onSubmit: (String) -> Unit
) {
    Card(elevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            when (val c = captcha) {
                is CaptchaState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Loading captcha…")
                }

                is CaptchaState.Error -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Captcha error: ${c.message}", modifier = Modifier.weight(1f))
                    Button(onClick = onRefresh) { Text("Retry") }
                }

                is CaptchaState.Ready -> {
                    // Key remembered state on the salt so a new captcha clears the field
                    // and re-decodes the image.
                    var code by remember(c.salt) { mutableStateOf("") }
                    val imageBitmap = remember(c.salt) {
                        BitmapFactory
                            .decodeByteArray(c.imageBytes, 0, c.imageBytes.size)
                            ?.asImageBitmap()
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "Captcha image",
                                modifier = Modifier.height(48.dp)
                            )
                        } else {
                            Text("Couldn't render captcha image")
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh captcha")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("Enter captcha") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onSubmit(code) },
                            enabled = code.isNotBlank() && !reportLoading
                        ) {
                            Text("Load")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IdleScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Enter the captcha above and tap 'Load' to fetch the report.")
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ReportBody(
    report: ReportState.Success,
    requiredOccurrences: Int,
    onShare: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ReportHeader(report.expectedCount, report.presentCount, report.missingCount)
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(report.missing) { index, entry ->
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
            IconButton(onClick = {
                onRequiredOccurrencesChange(
                    (requiredOccurrences - 1).coerceAtLeast(
                        1
                    )
                )
            }) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease required occurrences")
            }
            Text(
                "$requiredOccurrences",
                style = MaterialTheme.typography.h6,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = {
                onRequiredOccurrencesChange(
                    (requiredOccurrences + 1).coerceAtMost(
                        12
                    )
                )
            }) {
                Icon(Icons.Default.Add, contentDescription = "Increase required occurrences")
            }
        }
    }
}

