package com.partha.eposscraper.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.partha.eposscraper.ui.UiState
import java.io.File
import java.io.FileOutputStream

/**
 * Generate a simple visual report image from UiState.Success and share via WhatsApp.
 * For brevity, we render text onto a white bitmap; in Phase 3 you can render full Compose card snapshot.
 */
suspend fun shareReportAsImage(context: Context, state: UiState.Success) {
    val text = buildString {
        appendLine("📊 Missing SRC Report")
        appendLine("For the month: ${state.month}, ${state.year}")
        appendLine("Expected: ${state.expectedCount} Present: ${state.presentCount}")
        appendLine("Missing: ${state.missingCount}")
        appendLine("Required occurrences per SRC: ${state.requiredOccurrences}")
        appendLine()
        state.missing.forEachIndexed { i, entry ->
            appendLine("${i + 1}. ${entry.src} (found ${entry.actualCount}/${state.requiredOccurrences}) → ${entry.names.joinToString(", ")}")
        }
    }

    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 36f
        isAntiAlias = true
    }
    val lines = text.lines()
    val maxLineWidth = lines.maxOfOrNull { paint.measureText(it) } ?: paint.measureText(" ")
    val width = kotlin.math.max(1080, kotlin.math.ceil(maxLineWidth + 80.0).toInt())
    val height = 100 + lines.size * 50
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)
    var y = 60f
    for (line in lines) {
        canvas.drawText(line, 40f, y, paint)
        y += 50f
    }

    val file = File(context.cacheDir, "report.png")
    FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        `package` = "com.whatsapp"
    }

    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        val chooser = Intent.createChooser(intent.apply { `package` = null }, "Share via")
        context.startActivity(chooser)
    }
}
