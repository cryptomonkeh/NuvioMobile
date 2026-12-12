package com.nuvio.app.features.settings

import com.nuvio.app.core.storage.DesktopStorage

internal actual object AppIconPlatform {
    private val store = DesktopStorage.store("nuvio_app_icon")
    actual val requiresCloseConfirmation: Boolean = false
    actual fun loadSelectedIconKey(): String? = store.getString("selected_icon_key")
    actual fun saveSelectedIconKey(key: String) = store.putString("selected_icon_key", key)
    actual fun currentIconName(): String? = null
    actual suspend fun activateIcon(name: String?): Boolean = false
}

internal actual object SentrySettingsPlatform {
    actual val crashReportsSupported: Boolean = false
}
