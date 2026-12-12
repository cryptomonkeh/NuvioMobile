package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.text.font.FontFamily
import java.io.File

internal actual object SubtitleFontStorage {
    private val dir: File by lazy {
        val base = System.getenv("APPDATA")?.takeIf { it.isNotBlank() } ?: System.getProperty("user.home").orEmpty()
        File(base, "NuvioPlusIPTV/subtitle_fonts").apply { mkdirs() }
    }
    private fun file(name: String) = File(dir, name.replace(Regex("[\\\\/:*?\"<>|]"), "_"))

    actual fun defaultFamily(): FontFamily = FontFamily.Default
    actual fun read(name: String): ByteArray? = runCatching { file(name).takeIf { it.isFile }?.readBytes() }.getOrNull()
    actual fun write(name: String, bytes: ByteArray) { runCatching { file(name).writeBytes(bytes) } }
    actual fun remove(name: String) { file(name).delete() }
    actual fun fontFamily(id: String): FontFamily? =
        read(id)?.let { bytes -> runCatching { FontFamily(Font(identity = id, data = bytes)) }.getOrNull() }
}

/** Importing custom subtitle fonts is not wired up on desktop yet. */
@Composable
internal actual fun rememberSubtitleFontImporter(onResult: (Result<SubtitleFont>) -> Unit): () -> Unit =
    { onResult(Result.failure(UnsupportedOperationException("Font import is not available on desktop yet."))) }
