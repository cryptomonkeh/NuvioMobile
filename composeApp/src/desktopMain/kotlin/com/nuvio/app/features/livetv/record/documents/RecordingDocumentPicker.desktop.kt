// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.record.documents

import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberRecordingDocumentPicker(
    expectedProfile: Int,
    onChosen: (RecordingDocumentChoice) -> Unit,
): RecordingDocumentPicker? = null
