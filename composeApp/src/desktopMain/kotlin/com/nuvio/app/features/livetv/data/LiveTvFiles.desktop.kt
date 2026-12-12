// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.data

import com.nuvio.app.core.network.DesktopIPv4FirstDns
import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.features.livetv.model.PlaylistSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Live TV's files on desktop, in a `livetv` folder of the signed-in account's data folder
 * (beside `iptv-cache`). Same layout and format as the phone app: playlists and guides are
 * stored gzip-compressed, small state files as plain text.
 */
internal actual object LiveTvFiles {
    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(DesktopIPv4FirstDns())
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            // A provider that trickles data forever would otherwise hold up every other update.
            .callTimeout(10, TimeUnit.MINUTES)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    /** Guide files: a busy provider can take minutes to start sending one (playlists keep 90 s). */
    private val guideHttp: OkHttpClient by lazy { http.newBuilder().readTimeout(4, TimeUnit.MINUTES).build() }

    private val root: File get() = DesktopStorage.accountDir.resolve("livetv").toFile()

    private fun dir(dir: String): File = File(root, dir).also { it.mkdirs() }

    private fun file(dir: String, name: String) = File(dir(dir), name)

    actual fun exists(dir: String, name: String): Boolean = file(dir, name).isFile

    actual fun lastModified(dir: String, name: String): Long = file(dir, name).takeIf { it.isFile }?.lastModified() ?: 0L

    actual fun size(dir: String, name: String): Long = file(dir, name).takeIf { it.isFile }?.length() ?: 0L

    private val contentStamps = DesktopDecodedContentStamp { it.parentFile?.name == LiveTvDirs.EPG }

    actual fun contentStamp(dir: String, name: String): String = contentStamps.stamp(file(dir, name))

    actual fun delete(dir: String, name: String) {
        contentStamps.forget(file(dir, name))
        file(dir, name).delete()
    }

    actual fun list(dir: String): List<String> = dir(dir).listFiles()?.filter { it.isFile }?.map { it.name }.orEmpty()

    actual fun replace(dir: String, from: String, to: String): Boolean {
        val src = file(dir, from)
        if (!src.isFile) return false
        val dst = file(dir, to)
        contentStamps.forget(dst)
        return moveOver(src, dst)
    }

    /**
     * A guide file picked from disk (plain XML or .gz), kept zipped in [dir]/[name] when it looks
     * like a TV guide (XMLTV). False when it couldn't be read, or isn't one.
     */
    fun storeGuideFile(input: InputStream, dir: String, name: String, maxBytes: Long): Boolean {
        val part = file(dir, "$name.part")
        try {
            val buffered = BufferedInputStream(input, 64 * 1024)
            buffered.mark(4)
            val zipped = buffered.read() == 0x1f && buffered.read() == 0x8b
            buffered.reset()
            var read = 0L
            val fileOut = part.outputStream()
            (if (zipped) fileOut else GZIPOutputStream(fileOut, 64 * 1024)).use { out ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = buffered.read(buf)
                    if (n < 0) break
                    read += n
                    if (read > maxBytes) throw IllegalStateException("too big")
                    out.write(buf, 0, n)
                }
            }
            val head = GZIPInputStream(part.inputStream()).use { z ->
                val b = ByteArray(8 * 1024)
                var n = 0
                while (n < b.size) {
                    val r = z.read(b, n, b.size - n)
                    if (r < 0) break
                    n += r
                }
                String(b, 0, n, Charsets.UTF_8)
            }
            if (!head.contains("<tv", ignoreCase = true)) {
                part.delete()
                return false
            }
            val target = file(dir, name)
            contentStamps.forget(target)
            if (!moveOver(part, target)) {
                part.delete()
                return false
            }
            return true
        } catch (e: Exception) {
            part.delete()
            return false
        }
    }

    actual suspend fun download(
        url: String,
        dir: String,
        name: String,
        userAgent: String,
        checkPlaylist: Boolean,
        onProgress: ((bytes: Long) -> Unit)?,
    ): Boolean = withContext(Dispatchers.IO) {
        val target = file(dir, name)
        val tmp = File(target.parentFile, "$name.tmp")
        contentStamps.forget(tmp)
        try {
            val request = Request.Builder()
                .url(PlaylistSource.tidyLink(url))
                .header("User-Agent", userAgent.ifBlank { XtreamClient.DEFAULT_UA })
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip")
                .get()
                .build()
            (if (dir == LiveTvDirs.EPG) guideHttp else http).newCall(request).execute().use { response ->
                if (checkPlaylist && (response.code == 403 || response.code == 406)) {
                    throw NotAPlaylistException("an error (${XtreamClient.httpError(response.code)})")
                }
                if (!response.isSuccessful) throw HttpStatusException(response.code, XtreamClient.httpError(response.code))
                val raw: InputStream = response.body?.byteStream() ?: error("Empty response")
                // Whatever came down (gzip from the server, a .gz file, or plain text) is stored
                // compressed, so reading it back is always the same.
                val input = BufferedInputStream(raw, 64 * 1024)
                // Peeking needs a stream that can go back (a zipped one is wrapped for it).
                val plain = unzipIfNeeded(input).let { if (checkPlaylist && !it.markSupported()) BufferedInputStream(it, 64 * 1024) else it }
                if (checkPlaylist) notAPlaylist(plain)?.let { throw NotAPlaylistException(it) }
                var total = 0L
                GZIPOutputStream(tmp.outputStream().buffered(64 * 1024), 64 * 1024).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = plain.read(buf)
                        if (n < 0) break
                        if (n == 0) continue
                        out.write(buf, 0, n)
                        total += n
                        onProgress?.invoke(total)
                    }
                }
                if (total == 0L) error("Empty response")
            }
            val changed = !target.isFile || !sameDecoded(target, tmp)
            val stamp = contentStamps.stamp(tmp)
            check(moveOver(tmp, target)) { "Couldn't save the download" }
            // Touch it so "last updated" is now even when the content didn't change.
            target.setLastModified(System.currentTimeMillis())
            contentStamps.remember(target, stamp)
            changed
        } catch (e: Exception) {
            tmp.delete()
            if (e is kotlinx.coroutines.CancellationException || e is NotAPlaylistException || e is HttpStatusException) throw e
            throw IllegalStateException(describe(e), e)
        }
    }

    /**
     * Looks at the start of a (plain, unzipped) download, leaving it unread, and says what it is
     * when it's clearly not an M3U: a video or other binary file, or a web page.
     */
    private fun notAPlaylist(plain: InputStream): String? {
        val input = if (plain.markSupported()) plain else return null
        val peekSize = 16 * 1024
        input.mark(peekSize + 1)
        val raw = ByteArray(peekSize)
        var n = 0
        while (n < peekSize) {
            val r = input.read(raw, n, peekSize - n)
            if (r < 0) break
            n += r
        }
        input.reset()
        if (n == 0) return null // empty: reported as an empty response
        val text = String(raw, 0, n, Charsets.UTF_8)
        if (text.contains("#EXTM3U", ignoreCase = true) || text.contains("#EXTINF", ignoreCase = true)) return null
        val binary = (0 until minOf(n, 1024)).any { val c = raw[it].toInt() and 0xff; c == 0 || c < 0x09 }
        if (binary) return "a video or other file"
        if (text.trimStart('﻿', ' ', '\t', '\r', '\n').startsWith("<")) return "a web page"
        return null
    }

    private fun describe(e: Exception): String = when (e) {
        is UnknownHostException -> "Couldn't find the provider's server${missingHost(e)}. Check the address, your internet, or try again later."
        is SocketTimeoutException -> "The provider took too long to answer (timeout). It may be busy; try again later."
        is java.net.ConnectException -> "Couldn't connect to the provider's server."
        is javax.net.ssl.SSLException -> "Secure connection to the provider failed."
        is IllegalArgumentException -> "That isn't a valid web address."
        else -> e.message ?: e.javaClass.simpleName
    }

    /** " (cdn.example.com)" from the JVM's "cdn.example.com: Name or service not known", or "". */
    private fun missingHost(e: Exception): String {
        val message = e.message.orEmpty()
        val host = when {
            '"' in message -> message.substringAfter('"').substringBefore('"')
            ':' in message -> message.substringBefore(':').trim()
            else -> message.trim()
        }
        return if (host.isNotEmpty() && host.length <= 100 && host.none { it.isWhitespace() }) " ($host)" else ""
    }

    /** A gzip stream is read through; anything else is handed back as is. */
    private fun unzipIfNeeded(input: BufferedInputStream): InputStream {
        input.mark(2)
        val b1 = input.read()
        val b2 = input.read()
        input.reset()
        return if (b1 == 0x1f && b2 == 0x8b) GZIPInputStream(input, 64 * 1024) else input
    }

    private fun sameDecoded(a: File, b: File): Boolean = runCatching {
        contentStamps.stamp(a) == contentStamps.stamp(b)
    }.getOrDefault(false)

    private fun open(f: File): InputStream = unzipIfNeeded(BufferedInputStream(f.inputStream(), 64 * 1024))

    /** Puts [src] in [dst]'s place, atomically where the file system allows. */
    private fun moveOver(src: File, dst: File): Boolean {
        val from = src.toPath()
        val to = dst.toPath()
        return runCatching {
            try {
                Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(from, to, StandardCopyOption.REPLACE_EXISTING)
            }
            true
        }.getOrElse {
            runCatching { src.copyTo(dst, overwrite = true); src.delete(); true }.getOrDefault(false)
        }
    }

    actual fun writeText(dir: String, name: String, text: String): Boolean {
        val target = file(dir, name)
        val tmp = File(target.parentFile, "$name.tmp")
        contentStamps.forget(tmp)
        GZIPOutputStream(tmp.outputStream().buffered(64 * 1024), 64 * 1024).use { it.write(text.toByteArray(Charsets.UTF_8)) }
        val changed = !target.isFile || !sameDecoded(target, tmp)
        val stamp = contentStamps.stamp(tmp)
        if (!moveOver(tmp, target)) {
            tmp.delete()
            return false
        }
        target.setLastModified(System.currentTimeMillis())
        contentStamps.remember(target, stamp)
        return changed
    }

    actual suspend fun writeTextStream(
        dir: String,
        name: String,
        publish: (() -> Unit) -> Unit,
        producer: suspend ((String) -> Unit) -> Unit,
    ): Boolean = withContext(Dispatchers.IO) {
        val target = file(dir, name)
        val tmp = File(target.parentFile, "$name.stalker.tmp")
        contentStamps.forget(tmp)
        try {
            GZIPOutputStream(tmp.outputStream().buffered(64 * 1024), 64 * 1024).bufferedWriter(Charsets.UTF_8).use { writer ->
                producer { writer.write(it) }
            }
            val changed = !target.isFile || !sameDecoded(target, tmp)
            val stamp = contentStamps.stamp(tmp)
            publish {
                // An atomic replace; a failure leaves the previous snapshot intact.
                Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                target.setLastModified(System.currentTimeMillis())
                contentStamps.remember(target, stamp)
            }
            changed
        } finally {
            tmp.delete()
        }
    }

    actual fun <T> readChunks(dir: String, name: String, block: (Sequence<String>) -> T): T? {
        val f = file(dir, name)
        if (!f.isFile) return null
        return InputStreamReader(open(f), Charsets.UTF_8).use { reader ->
            val buf = CharArray(256 * 1024)
            val seq = generateSequence {
                val n = reader.read(buf)
                if (n < 0) null else String(buf, 0, n)
            }
            block(seq)
        }
    }

    actual fun readSmall(dir: String, name: String): String? {
        val target = file(dir, name).takeIf { it.isFile } ?: return null
        return runCatching { target.readText() }.getOrNull()
    }

    actual fun writeSmall(dir: String, name: String, text: String) {
        val target = file(dir, name)
        val tmp = File(target.parentFile, "$name.tmp")
        runCatching {
            tmp.writeText(text)
            if (!moveOver(tmp, target)) tmp.delete()
        }
    }

    private val atomicLock = Any()
    private const val ATOMIC_MAX_BYTES = 4 * 1024 * 1024
    /** As on the phone: only the private scheduling files use the acknowledged path. */
    private val ATOMIC_NAMES = setOf("recording_schedules.json", "calendar_phone_plans_v1.json")

    private fun atomicAdmitted(dir: String, name: String) = dir == LiveTvDirs.STATE && name in ATOMIC_NAMES

    actual fun readSmallAtomic(dir: String, name: String, maxBytes: Int): String? = synchronized(atomicLock) {
        if (!atomicAdmitted(dir, name) || maxBytes !in 1..ATOMIC_MAX_BYTES) return@synchronized null
        val target = file(dir, name)
        if (Files.isSymbolicLink(target.toPath()) || !target.isFile) return@synchronized null
        runCatching {
            val bytes = ByteArrayOutputStream()
            target.inputStream().use { input ->
                val buffer = ByteArray(8192)
                while (bytes.size() <= maxBytes) {
                    val count = input.read(buffer, 0, minOf(buffer.size, maxBytes + 1 - bytes.size()))
                    if (count < 0) break
                    bytes.write(buffer, 0, count)
                }
            }
            if (bytes.size() > maxBytes) return@runCatching null
            bytes.toByteArray().decodeToString(throwOnInvalidSequence = true)
        }.getOrNull()
    }

    actual fun writeSmallAtomic(dir: String, name: String, text: String, canCommit: () -> Boolean): Boolean = synchronized(atomicLock) {
        if (!atomicAdmitted(dir, name)) return@synchronized false
        val bytes = text.encodeToByteArray().takeIf { it.size <= ATOMIC_MAX_BYTES } ?: return@synchronized false
        val target = file(dir, name)
        if (Files.isSymbolicLink(target.toPath())) return@synchronized false
        val staged = File(target.parentFile, "$name.new")
        try {
            if (!canCommit()) return@synchronized false
            FileOutputStream(staged).use { output ->
                output.write(bytes)
                output.fd.sync()
            }
            if (!canCommit()) return@synchronized false
            Files.move(staged.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            readSmallAtomic(dir, name, ATOMIC_MAX_BYTES) == text
        } catch (_: Exception) {
            false
        } finally {
            staged.delete()
        }
    }

    actual val deviceName: String
        get() = System.getenv("COMPUTERNAME")?.trim()?.takeIf { it.isNotEmpty() }
            ?: runCatching { InetAddress.getLocalHost().hostName.trim() }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: "Desktop computer"
}

/** Bounded memo of decoded file hashes (the phone app's DecodedContentStamp). */
private class DesktopDecodedContentStamp(private val persist: (File) -> Boolean = { true }) {
    private data class Entry(val size: Long, val modified: Long, val hash: String)

    private val entries = object : LinkedHashMap<String, Entry>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?) = size > 32
    }

    @Synchronized fun forget(file: File) {
        entries.remove(file.absolutePath)
        if (persist(file)) runCatching { sidecar(file).delete() }
    }

    private fun sidecar(file: File) = File(file.parentFile, file.name + ".sha256")

    @Synchronized fun remember(file: File, hash: String) {
        val entry = Entry(file.length(), file.lastModified(), hash)
        entries[file.absolutePath] = entry
        // Optional cache only. A failed or truncated write costs a hash next time, never an update.
        if (persist(file) && !file.name.endsWith(".tmp")) runCatching {
            sidecar(file).writeText("${entry.size}:${entry.modified}:$hash")
        }
    }

    @Synchronized fun stamp(file: File): String {
        if (!file.isFile) return "missing"
        entries[file.absolutePath]?.let {
            if (it.size == file.length() && it.modified == file.lastModified()) return it.hash
        }
        // Avoid unzipping large unchanged guides just to validate the cache after every launch.
        val saved = if (persist(file) && !file.name.endsWith(".tmp")) runCatching {
            val metadata = sidecar(file).takeIf { it.length() in 1..256 }?.readText()?.split(':')
            metadata?.takeIf {
                it.size == 3 && it[0].toLongOrNull() == file.length() &&
                    it[1].toLongOrNull() == file.lastModified() && it[2].length == 64 &&
                    it[2].all { ch -> ch in '0'..'9' || ch in 'a'..'f' }
            }?.get(2)
        }.getOrNull() else null
        if (saved != null) {
            entries[file.absolutePath] = Entry(file.length(), file.lastModified(), saved)
            return saved
        }
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered(64 * 1024).use { input ->
            input.mark(2)
            val gzip = input.read() == 0x1f && input.read() == 0x8b
            input.reset()
            val decoded = if (gzip) GZIPInputStream(input, 64 * 1024) else input
            decoded.use { stream ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val n = stream.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
        remember(file, hash)
        return hash
    }
}
