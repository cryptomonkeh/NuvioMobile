package com.nuvio.app.core.storage

import com.nuvio.app.features.livetv.data.PrefValue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * A preference map kept in one encrypted file, each value with its own type (the five in [PrefValue]).
 * The values hold provider logins, so the whole file is sealed with DPAPI and nothing here is logged.
 */
internal class DesktopTypedPrefs(private val file: Path) {
    @Synchronized
    fun read(): Map<String, PrefValue> {
        if (!Files.isRegularFile(file)) return emptyMap()
        return try {
            decode(DesktopDpapi.open(Files.readAllBytes(file)).decodeToString())
        } catch (e: Exception) {
            // Keep what can't be read instead of letting the next save write over it.
            val aside = file.resolveSibling("${file.fileName}.unreadable-${System.currentTimeMillis()}")
            Files.move(file, aside)
            println("A settings file could not be read and was set aside (${e.javaClass.simpleName}).")
            emptyMap()
        }
    }

    /** Written beside the file and then moved over it, so a crash leaves the old or the new one. */
    @Synchronized
    fun write(data: Map<String, PrefValue>) {
        Files.createDirectories(file.parent)
        val temp = file.resolveSibling("${file.fileName}.tmp")
        Files.write(temp, DesktopDpapi.seal(encode(data).encodeToByteArray()))
        try {
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    /** For edits that must be known to have reached disk and still be wanted afterwards. */
    @Synchronized
    fun writeAcknowledged(data: Map<String, PrefValue>, current: () -> Boolean): Boolean {
        if (!current()) return false
        val previous = read()
        if (runCatching { write(data) }.isFailure) return false
        if (current()) return true
        write(previous)
        return false
    }

    private fun encode(data: Map<String, PrefValue>): String = JsonObject(
        data.mapValues { (_, value) ->
            val (type, stored) = when (value) {
                is PrefValue.Bool -> "b" to JsonPrimitive(value.value)
                is PrefValue.Int -> "i" to JsonPrimitive(value.value)
                is PrefValue.Long -> "l" to JsonPrimitive(value.value)
                is PrefValue.Str -> "s" to JsonPrimitive(value.value)
                is PrefValue.StringSet -> "ss" to JsonArray(value.value.map(::JsonPrimitive))
                is PrefValue.UnavailableBackupSecret -> "s" to JsonPrimitive(value.stored)
            }
            JsonObject(mapOf("t" to JsonPrimitive(type), "v" to stored))
        },
    ).toString()

    private fun decode(text: String): Map<String, PrefValue> =
        Json.parseToJsonElement(text).jsonObject.mapValues { (_, entry) ->
            val stored = entry.jsonObject.getValue("v")
            when (entry.jsonObject.getValue("t").jsonPrimitive.content) {
                "b" -> PrefValue.Bool(stored.jsonPrimitive.boolean)
                "i" -> PrefValue.Int(stored.jsonPrimitive.int)
                "l" -> PrefValue.Long(stored.jsonPrimitive.long)
                "s" -> PrefValue.Str(stored.jsonPrimitive.content)
                "ss" -> PrefValue.StringSet(stored.jsonArray.map { it.jsonPrimitive.content }.toSet())
                else -> error("Unknown setting type")
            }
        }
}
