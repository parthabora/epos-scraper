package com.partha.eposscraper.repo

import android.util.Base64
import android.util.Log
import com.partha.eposscraper.model.srcNameMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class ReportData(
    val presentSrcs: List<String>,
    val expectedCount: Int,
    val presentCount: Int,
    val missingCount: Int,
    val missingPct: Double
)

/** A freshly issued captcha challenge: the JPEG bytes to show the user, and the salt to echo back. */
data class Captcha(
    val imageBytes: ByteArray,
    val salt: String
)

class Repository {

    /**
     * In-memory cookie jar. The captcha endpoint issues a fresh JSESSIONID (Set-Cookie); the
     * report POST must be sent on that same session for the captcha/salt to validate. Keeping a
     * shared jar lets OkHttp carry the cookie across both calls automatically.
     */
    private val cookieJar = object : CookieJar {
        @Volatile
        private var stored: List<Cookie> = emptyList()

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            if (cookies.isNotEmpty()) stored = cookies
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> = stored
    }

    private val client = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .build()

    private companion object {
        const val BASE = "https://epos.assam.gov.in/Epos_Spring"
        const val ENDPOINT = "$BASE/fps/fpstransaction"
        const val CAPTCHA_ENDPOINT = "$BASE/captcha/captcha-image"
//        const val FPS_ID = "131200100458"
        const val FPS_ID = "131200600085"
        const val REFERER = "https://epos.assam.gov.in/FPS_Trans_Int"
        const val ORIGIN = "https://epos.assam.gov.in"
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/149.0.0.0 Safari/537.36"

        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    /**
     * Fetch a fresh captcha image + salt. This also (re)establishes the session cookie that
     * [fetchReportData] relies on, so it must be called before each report submission.
     */
    suspend fun fetchCaptcha(): Captcha = withContext(Dispatchers.IO) {
        val url = "$CAPTCHA_ENDPOINT?t=${System.currentTimeMillis()}"
        Log.d("Repository", "🔐 GET $url")

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, text/plain, */*")
            .header("Referer", REFERER)
            .header("User-Agent", USER_AGENT)
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw Exception("Captcha HTTP error ${response.code}")
        }
        val body = response.body?.string() ?: throw Exception("Empty captcha response")

        val json = JSONObject(body)
        val base64Image = json.getString("image")
        val salt = json.getString("salt")
        val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)

        Captcha(imageBytes = imageBytes, salt = salt)
    }

    /**
     * Submit the report request. [captcha] is the code the user read off the image returned by
     * [fetchCaptcha]; [salt] is that same call's salt. Both are single-use: after this call the
     * caller should fetch a new captcha before submitting again.
     */
    suspend fun fetchReportData(
        month: Int,
        year: Int,
        captcha: String,
        salt: String
    ): ReportData = withContext(Dispatchers.IO) {

        // New API: POST with a JSON body (was previously a GET with query params).
        val payload = JSONObject().apply {
            put("fps_id", FPS_ID)
            put("month", month.toString())
            put("year", year.toString())
            put("captcha", captcha)
            put("salt", salt)
        }.toString()

        Log.d("Repository", "🎯 POST $ENDPOINT body=$payload")

        val request = Request.Builder()
            .url(ENDPOINT)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json, text/plain, */*")
            .header("Origin", ORIGIN)
            .header("Referer", REFERER)
            .header("User-Agent", USER_AGENT)
            // JSESSIONID is supplied automatically by the shared cookieJar.
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            throw Exception("HTTP error ${response.code}")
        }

        val body = response.body?.string() ?: throw Exception("Empty response")

        Log.e(
            "Repository", """
                    URL:
                    $ENDPOINT

                    HTTP:
                    ${response.code}

                    BODY:
                    $body
                    """.trimIndent()
        )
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
