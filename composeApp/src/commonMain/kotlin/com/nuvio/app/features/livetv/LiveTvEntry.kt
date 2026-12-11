package com.nuvio.app.features.livetv

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nuvio.app.features.player.PlayerLaunch

/**
 * Live TV (IPTV guide + sports) is Android-only for now. The Android app registers its screen at
 * start; on other platforms [screen] stays null and the Live tab is not shown.
 */
object LiveTvEntry {
    var screen: (@Composable (modifier: Modifier, onPlay: (PlayerLaunch) -> Unit) -> Unit)? = null

    val available: Boolean get() = screen != null
}
