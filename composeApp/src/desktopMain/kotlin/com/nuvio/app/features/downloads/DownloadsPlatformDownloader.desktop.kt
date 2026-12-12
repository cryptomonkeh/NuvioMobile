package com.nuvio.app.features.downloads

import java.io.File
import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean

/** Plain HTTP downloader: streams the file into %USERPROFILE%\Downloads\Nuvio. Cancel keeps nothing half-written. */
internal actual object DownloadsPlatformDownloader {
    private val client: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.ALWAYS)
        .connectTimeout(Duration.ofSeconds(20))
        .build()

    private val downloadsDir: File by lazy {
        File(System.getProperty("user.home").orEmpty(), "Downloads/Nuvio").apply { mkdirs() }
    }

    private fun safeName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "download" }

    private fun finalFile(name: String) = File(downloadsDir, safeName(name))
    private fun partialFile(name: String) = File(downloadsDir, safeName(name) + ".part")

    actual fun start(
        request: DownloadPlatformRequest,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
        onSuccess: (localFileUri: String, totalBytes: Long?) -> Unit,
        onFailure: (message: String) -> Unit,
        onPaused: () -> Unit,
    ): DownloadsTaskHandle {
        val cancelled = AtomicBoolean(false)
        Thread({
            val part = partialFile(request.destinationFileName)
            try {
                val builder = HttpRequest.newBuilder(URI.create(request.sourceUrl)).GET()
                request.sourceHeaders.forEach { (k, v) ->
                    if (!k.equals("host", true) && !k.equals("content-length", true)) runCatching { builder.header(k, v) }
                }
                val response = client.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream())
                if (response.statusCode() !in 200..299) {
                    onFailure("HTTP ${response.statusCode()}")
                    return@Thread
                }
                val total = response.headers().firstValueAsLong("content-length").let { if (it.isPresent) it.asLong else null }
                var downloaded = 0L
                response.body().use { input: InputStream ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var lastReport = 0L
                        while (true) {
                            if (cancelled.get()) break
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReport > 400) {
                                lastReport = now
                                onProgress(downloaded, total)
                            }
                        }
                    }
                }
                if (cancelled.get()) {
                    part.delete()
                    return@Thread
                }
                val target = finalFile(request.destinationFileName)
                target.delete()
                if (!part.renameTo(target)) {
                    part.copyTo(target, overwrite = true)
                    part.delete()
                }
                onProgress(downloaded, total)
                onSuccess(target.toURI().toString(), downloaded)
            } catch (t: Throwable) {
                part.delete()
                if (!cancelled.get()) onFailure(t.message ?: t::class.simpleName.orEmpty())
            }
        }, "nuvio-download").apply { isDaemon = true }.start()
        return object : DownloadsTaskHandle {
            override fun cancel() { cancelled.set(true) }
        }
    }

    actual fun restoreItem(item: DownloadItem): DownloadItem = item

    actual fun removeFile(localFileUri: String?): Boolean {
        val uri = localFileUri?.takeIf { it.isNotBlank() } ?: return false
        return runCatching { File(URI.create(uri)).delete() }.getOrDefault(false)
    }

    actual fun removePartialFile(destinationFileName: String): Boolean =
        partialFile(destinationFileName).delete()

    actual fun resolveLocalFileUri(localFileUri: String?, destinationFileName: String): String? {
        val existing = localFileUri?.takeIf { it.isNotBlank() }?.let { runCatching { File(URI.create(it)) }.getOrNull() }
        if (existing != null && existing.isFile) return existing.toURI().toString()
        return finalFile(destinationFileName).takeIf { it.isFile }?.toURI()?.toString()
    }

    actual fun openDownloadsDirectory(): Boolean = runCatching {
        java.awt.Desktop.getDesktop().open(downloadsDir)
        true
    }.getOrDefault(false)
}
