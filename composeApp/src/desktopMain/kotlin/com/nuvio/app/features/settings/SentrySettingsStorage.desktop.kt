package com.nuvio.app.features.settings

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object SentrySettingsStorage {
    private val store = DesktopStorage.store("nuvio_sentry_settings_storage")
    actual fun loadEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("enabled"))
    actual fun saveEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enabled"), enabled)
}
