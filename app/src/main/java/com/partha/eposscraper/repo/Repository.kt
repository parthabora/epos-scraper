package com.partha.eposscraper.repo

import android.util.Log
import com.partha.eposscraper.model.srcNameMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

data class ReportData(
    val presentSrcs: List<String>,
    val expectedCount: Int,
    val presentCount: Int,
    val missingCount: Int,
    val missingPct: Double
)

class Repository {

    private val client = OkHttpClient()

    suspend fun fetchReportData(month: Int, year: Int): ReportData =
        withContext(Dispatchers.IO) {

            val url =
                "https://epos.assam.gov.in/Epos_Spring/fps/fpstransaction?fpsId=131200100458&month=$month&year=$year"
            Log.d("Repository", "🎯 url=$url")
            val request = Request.Builder()
                .url(url)
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                throw Exception("HTTP error ${response.code}")
            }

            val body = response.body?.string() ?: throw Exception("Empty response")

            val jsonArray = JSONArray(body)

            val present = mutableListOf<String>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                val src = obj.optString("existingRcNumber")

                if (src.isNotEmpty()) {
                    present.add(src.trim())
                }
            }

            val expected = srcNameMap.size
            val presentCount = present.size
            val missingCount = expected - presentCount
            val pct = if (expected == 0) 0.0 else missingCount * 100.0 / expected

            ReportData(
                presentSrcs = present,
                expectedCount = expected,
                presentCount = presentCount,
                missingCount = missingCount,
                missingPct = pct
            )
        }
}