package com.partha.eposscraper.repo

import android.util.Log
import com.partha.eposscraper.model.SrcItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jsoup.Connection
import org.jsoup.Jsoup
import java.io.IOException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Repository: fetches HTML via Jsoup and parses the #Report table's 2nd column.
 *
 * Note: We run network & parsing on Dispatchers.IO using withContext to avoid blocking main thread.
 * We also provide a simple retry mechanism for transient network failures.
 */
class Repository(
    private val baseUrl: String = "https://epos.assam.gov.in"
) {

    private fun trustAllCertificates() {
        try {
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(
                        chain: Array<X509Certificate>,
                        authType: String
                    ) {
                    }

                    override fun checkServerTrusted(
                        chain: Array<X509Certificate>,
                        authType: String
                    ) {
                    }

                    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                }
            )

            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.socketFactory)
            HttpsURLConnection.setDefaultHostnameVerifier { _, _ -> true }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    /**
     * Fetch and parse data for given parameters.
     * Returns list of SrcItem or throws IOException on permanent failure.
     *
     * @param distCode district code value (string)
     * @param fpsId fps id value
     * @param month numeric month (1-12) or "10" etc.
     * @param year e.g., "2025"
     * @param maxRetries retry attempts for transient errors
     */
    suspend fun fetchSrcList(
        distCode: String,
        fpsId: String,
        month: String,
        year: String,
        maxRetries: Int = 2
    ): List<SrcItem> = withContext(Dispatchers.IO) {
        Log.e("TAG", "📍👉 fetchSrcList fps params:  $distCode $fpsId $month $year")
        trustAllCertificates() // ⚠️ DEV-ONLY
        var attempt = 0
        var lastEx: Exception? = null
        val result = mutableListOf<SrcItem>()

        while (attempt <= maxRetries) {
            try {
                // Step 1: GET initial page to obtain any session cookie
                val getUrl = "$baseUrl/FPS_Trans_Abstract.jsp"
                val sessionResp = Jsoup.connect(getUrl)
                    .userAgent(USER_AGENT)
                    .method(Connection.Method.GET)
                    .timeout(30_000)
                    .execute()

                val cookies = sessionResp.cookies()

                // Step 2: perform POST to details endpoint with the cookies
                val postUrl = "$baseUrl/FPS_Trans_Details.jsp"

                val response = Jsoup.connect(postUrl)
                    .userAgent(USER_AGENT)
                    .cookies(cookies) // preserve session
                    .header("X-Requested-With", "XMLHttpRequest")
                    .referrer(getUrl)
                    .ignoreContentType(true)
                    .timeout(30_000)
                    .requestBody(buildFormBody(distCode, fpsId, month, year))
                    .method(Connection.Method.POST)
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .execute()

                val html = response.body()
                val doc = Jsoup.parse(html)

                // parse second column of table with id Report
                val tds = doc.select("#Report > tbody > tr > td:nth-child(2)")
                for (td in tds) {
                    val txt = td.text().trim()
                    if (txt.isNotEmpty()) result.add(SrcItem(txt))
                }

                // success -> return
                return@withContext result

            } catch (ex: Exception) {
                lastEx = ex
                // simple backoff
                val backoff = (1000L * (attempt + 1))
                try {
                    delay(backoff)
                } catch (_: InterruptedException) {
                }
                attempt++
            }
        }

        throw IOException(
            "Failed to fetch data after $maxRetries attempts. Last error: ${lastEx?.message}",
            lastEx
        )
    }

    private fun buildFormBody(dist: String, fps: String, month: String, year: String): String {
        // Build url-encoded body exactly as server expects
        // If there are hidden fields required, add them here.
        return "dist_code=${encode(dist)}&fps_id=${encode(fps)}&month=${encode(month)}&year=${
            encode(
                year
            )
        }"
    }

    private fun encode(s: String) = java.net.URLEncoder.encode(s, "UTF-8")

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Android) EposScraper/1.0"
    }
}
