// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.nuvio.app.features.livetv.data.GuideFiles
import com.nuvio.app.features.livetv.data.LiveTvDirs
import com.nuvio.app.features.livetv.data.LiveTvFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** The picked file isn't a TV guide (XMLTV), or couldn't be read in full. */
private class NotAGuideFile : Exception("The file isn't a TV guide (XMLTV) or couldn't be read")

@Composable
internal actual fun rememberGuideFilePicker(onResult: (Result<String?>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val latestResult = rememberUpdatedState(onResult)
    return {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    // XML and gzip; "All files" stays available in the chooser for untagged .xml.gz files.
                    val chosen = chooseLiveTvFile(
                        save = false,
                        title = "Choose a TV guide file",
                        filterName = "TV guide (*.xml, *.xml.gz)",
                        extensions = listOf("xml", "gz", "xmltv"),
                    ) ?: return@runCatching null
                    val id = (1..4).joinToString("") { Random.nextLong().toULong().toString(16) }.take(24)
                    val ok = chosen.inputStream().use { input ->
                        LiveTvFiles.storeGuideFile(input, LiveTvDirs.EPG, GuideFiles.pendingName(id), GuideFiles.MAX_BYTES)
                    }
                    if (!ok) throw NotAGuideFile()
                    GuideFiles.SCHEME + id
                }
            }
            latestResult.value(result)
        }
    }
}
