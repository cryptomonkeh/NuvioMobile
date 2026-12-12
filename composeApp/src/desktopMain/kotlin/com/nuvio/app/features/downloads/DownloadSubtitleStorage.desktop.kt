package com.nuvio.app.features.downloads

import java.io.File
import java.net.URI

internal actual class DownloadSubtitleStorage actual constructor(localVideoUri: String) {
    private val dir: File = run {
        val video = runCatching { File(URI.create(localVideoUri)) }.getOrNull() ?: File(localVideoUri)
        File(video.parentFile ?: File("."), video.name + ".subs")
    }

    private fun file(name: String) = File(dir, name.replace(Regex("[\\\\/:*?\"<>|]"), "_"))

    actual fun read(fileName: String): String? = runCatching { file(fileName).takeIf { it.isFile }?.readText() }.getOrNull()

    actual fun write(fileName: String, text: String) {
        dir.mkdirs()
        file(fileName).writeText(text)
    }

    actual fun localFileUri(fileName: String): String? = file(fileName).takeIf { it.isFile }?.toURI()?.toString()

    actual fun remove() {
        dir.deleteRecursively()
    }
}
