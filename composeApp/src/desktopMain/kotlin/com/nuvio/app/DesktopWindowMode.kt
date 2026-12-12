package com.nuvio.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Why the window is full screen. Kept apart so that closing a video doesn't undo the user's own F11. */
internal object DesktopWindowMode {
    var byUser by mutableStateOf(false)
        private set
    var byPlayer by mutableStateOf(false)

    val fullscreen: Boolean get() = byUser || byPlayer

    /** F11: leaves full screen whatever caused it, otherwise enters it. */
    fun toggle() {
        val enter = !fullscreen
        byUser = enter
        byPlayer = false
    }

    fun exit() {
        byUser = false
        byPlayer = false
    }
}
