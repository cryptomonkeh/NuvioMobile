package com.nuvio.app.features.autosync

import com.nuvio.app.features.addons.AddonHttpClientProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

internal actual suspend fun <T> autoSyncHttpGet(
    url: String,
    headers: Map<String, String>,
    kind: AutoSyncHttpClientKind,
    timeoutMs: Long?,
    block: suspend (AutoSyncHttpResponse) -> T,
): T = withContext(Dispatchers.IO) {
    val client = AddonHttpClientProvider.get().newBuilder().apply {
        if (kind == AutoSyncHttpClientKind.CONTAINER_INDEX) {
            connectTimeout(10, TimeUnit.SECONDS)
            readTimeout(15, TimeUnit.SECONDS)
        }
        if (timeoutMs != null) callTimeout(timeoutMs, TimeUnit.MILLISECONDS)
    }.build()
    val builder = Request.Builder().url(url)
    headers.forEach { (k, v) -> builder.header(k, v) }
    val call = client.newCall(builder.build())
    val handle = coroutineContext[Job]?.invokeOnCompletion { cause ->
        if (cause is CancellationException) call.cancel()
    }
    try {
        call.execute().use { response ->
            val stream = response.body?.byteStream()
            val body = object : AutoSyncHttpBody {
                override suspend fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                    withContext(Dispatchers.IO) { stream?.read(buffer, offset, length) ?: -1 }
            }
            block(
                AutoSyncHttpResponse(
                    status = response.code,
                    statusText = response.message,
                    finalUrl = response.request.url.toString(),
                    headers = response.headers.toMultimap().mapKeys { it.key.lowercase() }
                        .mapValues { it.value.joinToString(",") },
                    body = body,
                ),
            )
        }
    } finally {
        handle?.dispose()
    }
}

internal actual fun autoSyncIsCharsetSupported(charsetName: String): Boolean =
    runCatching { Charset.isSupported(charsetName) }.getOrDefault(false)

internal actual fun autoSyncDecodeBytes(
    bytes: ByteArray,
    offset: Int,
    length: Int,
    charsetName: String,
    strict: Boolean,
): String? {
    val charset = runCatching { Charset.forName(charsetName) }.getOrNull() ?: return null
    val action = if (strict) CodingErrorAction.REPORT else CodingErrorAction.REPLACE
    return runCatching {
        charset.newDecoder().onMalformedInput(action).onUnmappableCharacter(action)
            .decode(ByteBuffer.wrap(bytes, offset, length)).toString()
    }.getOrNull()
}
