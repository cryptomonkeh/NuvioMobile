package com.nuvio.app.features.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nuvio.app.core.storage.DesktopStorage

internal actual object AppIconPlatform {
    private val store = DesktopStorage.store("nuvio_app_icon")
    actual val requiresCloseConfirmation: Boolean = false

    /** Observed by the window, which redraws its icon when this changes. */
    var selectedKey by mutableStateOf(store.getString("selected_icon_key"))
        private set

    actual fun loadSelectedIconKey(): String? = selectedKey
    actual fun saveSelectedIconKey(key: String) {
        store.putString("selected_icon_key", key)
        selectedKey = key
    }
    actual fun currentIconName(): String? = null
    actual suspend fun activateIcon(name: String?): Boolean = true
}

internal actual object SentrySettingsPlatform {
    actual val crashReportsSupported: Boolean = false
}
