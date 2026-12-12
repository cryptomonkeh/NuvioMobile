// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.nuvio.app.features.livetv.data.LIVE_TV_BACKUP_FILE_NAME
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal actual fun rememberLiveTvBackupImporter(onResult: (Result<String?>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val latestResult = rememberUpdatedState(onResult)
    return {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val chosen = chooseLiveTvFile(
                        save = false,
                        title = "Import Live TV backup",
                        filterName = "Live TV backup (*.json)",
                        extensions = listOf("json"),
                    ) ?: return@runCatching null
                    require(chosen.length() <= MAX_BACKUP_FILE_BYTES) { "The file is too large to be a backup" }
                    chosen.readText(Charsets.UTF_8)
                }
            }
            latestResult.value(result)
        }
    }
}

@Composable
internal actual fun rememberLiveTvBackupExporter(text: () -> String, onResult: (Result<Boolean>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val latestText = rememberUpdatedState(text)
    val latestResult = rememberUpdatedState(onResult)
    return {
        scope.launch {
            val result = runCatching {
                val chosen = withContext(Dispatchers.IO) {
                    chooseLiveTvFile(
                        save = true,
                        title = "Export Live TV backup",
                        filterName = "Live TV backup (*.json)",
                        extensions = listOf("json"),
                        suggestedName = LIVE_TV_BACKUP_FILE_NAME,
                    )
                } ?: return@runCatching false
                // Read when the place is chosen, so the file holds the setup as it is then.
                val body = latestText.value()
                withContext(Dispatchers.IO) {
                    // Swing's chooser adds no extension; one the user typed is kept.
                    val target = if (chosen.extension.isNotBlank()) chosen else File("${chosen.path}.json")
                    target.writeText(body, Charsets.UTF_8)
                }
                true
            }
            latestResult.value(result)
        }
    }
}
