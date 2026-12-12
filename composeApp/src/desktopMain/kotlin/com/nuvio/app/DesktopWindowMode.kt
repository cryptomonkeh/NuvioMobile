package com.nuvio.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.features.settings.FullScreenSetting

/** Why the window is full screen. Kept apart so that closing a video doesn't undo the user's own F11. */
internal object DesktopWindowMode {
    init {
        val store = DesktopStorage.store("nuvio_window")
        FullScreenSetting.attach(store.getString("full_screen") == "true") { store.putString("full_screen", it.toString()) }
    }

    /** The saved choice: the Settings switch and F11. */
    val byUser: Boolean get() = FullScreenSetting.enabled
    var byPlayer by mutableStateOf(false)

    val fullscreen: Boolean get() = byUser || byPlayer

    /** F11: leaves full screen whatever caused it, otherwise enters it. */
    fun toggle() {
        val enter = !fullscreen
        FullScreenSetting.set(enter)
        byPlayer = false
    }

    fun exit() {
        FullScreenSetting.set(false)
        byPlayer = false
    }
}
