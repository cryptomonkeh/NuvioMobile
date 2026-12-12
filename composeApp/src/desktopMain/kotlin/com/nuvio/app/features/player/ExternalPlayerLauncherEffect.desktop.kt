package com.nuvio.app.features.player

import androidx.compose.runtime.Composable

/** No external player integration on desktop (see ExternalPlayerPlatform). */
@Composable
actual fun rememberExternalPlayerLauncher(
    onResult: (ExternalPlaybackResult?) -> Unit,
): (ExternalPlayerIntentResult.Success) -> Boolean = { false }
