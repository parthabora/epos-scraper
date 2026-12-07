package com.partha.eposscraper.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.partha.eposscraper.ui.ReportState
import com.partha.eposscraper.ui.Selection
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.createBitmap

/**
 * Generate a simple visual report image from a report + selection and share via WhatsApp.
 * For brevity, we render text onto a white bitmap; in Phase 3 you can render full Compose card snapshot.
 */
suspend fun shareReportAsImage(
    context: Context,
    state: ReportState.Success,
    selection: Selection
) {
    // 1. Convert month number to name safely
    val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val monthName = if (selection.month in 1..12) monthNames[selection.month - 1] else "Unknown"

    val text = buildString {
        appendLine("📊 Missing SRCs Report ($monthName, ${selection.year})")
        appendLine("🎯 Expected: ${state.expectedCount}  |  ✅ Present: ${state.presentCount}  |  ❌ Missing: ${state.missingCount}")
        appendLine()
        state.missing.forEachIndexed { i, entry ->
            appendLine("${i + 1}. ${entry.src} (found ${entry.actualCount}/${selection.required}) → ${entry.names.joinToString(", ")}")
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
    val bmp = createBitmap(width, height)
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
