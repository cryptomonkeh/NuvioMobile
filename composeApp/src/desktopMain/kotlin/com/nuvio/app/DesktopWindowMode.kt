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
        // Opens full screen unless the Settings switch was turned off.
        FullScreenSetting.attach(store.getString("start_full_screen") != "false") { store.putString("start_full_screen", it.toString()) }
    }

    /** The Settings switch (saved) and F11 (until the app closes). */
    val byUser: Boolean get() = FullScreenSetting.enabled
    var byPlayer by mutableStateOf(false)

    val fullscreen: Boolean get() = byUser || byPlayer

    /** F11: leaves full screen whatever caused it, otherwise enters it. */
    fun toggle() {
        val enter = !fullscreen
        FullScreenSetting.setForNow(enter)
        byPlayer = false
    }

    fun exit() {
        FullScreenSetting.setForNow(false)
        byPlayer = false
    }
}
