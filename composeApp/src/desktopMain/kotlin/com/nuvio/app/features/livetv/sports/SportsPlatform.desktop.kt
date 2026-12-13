// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.sports

import com.nuvio.app.core.network.DesktopIPv4FirstDns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.TimeUnit

/** The Sports hub's JSON feeds, read with the desktop's own HTTP stack. */
internal actual object SportsPlatform {
    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(DesktopIPv4FirstDns())
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(40, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private const val MAIN_HOST = "https://site.api.espn.com/"
    private const val OTHER_HOST = "https://site.web.api.espn.com/"
    private const val OTHER_HOST_FOR_MS = 30 * 60_000L

    /** When [MAIN_HOST] last refused us; 0 if it hasn't. */
    @Volatile private var mainHostRefusedAt = 0L

    /**
     * ESPN's main host refuses many VPN addresses (HTTP 403). The phone app sidesteps that by going
     * outside the VPN; on a desktop we leave the VPN alone and ask ESPN's other host, which serves
     * the same feeds. It takes single days and months, not day ranges (HTTP 400).
     */
    actual suspend fun get(url: String, headers: Map<String, String>): String {
        if (!url.startsWith(MAIN_HOST)) return request(url, headers)
        val other = OTHER_HOST + url.removePrefix(MAIN_HOST)
        if (System.currentTimeMillis() - mainHostRefusedAt < OTHER_HOST_FOR_MS) return request(other, headers)
        return try {
            request(url, headers)
        } catch (e: IOException) {
            if (e.message != "HTTP 403") throw e
            mainHostRefusedAt = System.currentTimeMillis()
            request(other, headers)
        }
    }

    private suspend fun request(url: String, headers: Map<String, String>): String = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            // No made-up browser name: ESPN's network turns away requests that claim to be Chrome
            // but don't connect like it.
            .apply { headers.forEach { (k, v) -> header(k, v) } }
            .build()
        try {
            http.newCall(req).execute().use { r ->
                if (!r.isSuccessful) throw IOException("HTTP ${r.code}")
                r.body?.string() ?: throw IOException("empty answer")
            }
        } catch (e: IOException) {
            if (e.message?.startsWith("HTTP ") == true || e.message == "empty answer") throw e
            throw IOException(
                when (e) {
                    is UnknownHostException -> "no internet or the address can't be found"
                    is SocketTimeoutException -> "timed out"
                    else -> e.message?.take(80)?.ifBlank { null } ?: e.javaClass.simpleName
                },
                e,
            )
        }
    }

    actual fun countryCode(): String = Locale.getDefault().country.uppercase(Locale.ROOT)

    actual fun languageCode(): String = Locale.getDefault().language.lowercase(Locale.ROOT)

    private val MARKS = Regex("\\p{M}+")

    actual fun pause(ms: Long) {
        try {
            Thread.sleep(ms)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    actual fun composeUnicode(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFC)
    actual fun foldAccents(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD).replace(MARKS, "")
}
