package com.nuvio.app.core.poster

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object CustomPosterUrlStorage {
    private val store = DesktopStorage.store("nuvio_custom_poster_url_storage")
    actual fun loadPattern(): String? = store.getString(ProfileScopedKey.of("pattern"))
    actual fun savePattern(pattern: String?) = store.putString(ProfileScopedKey.of("pattern"), pattern)
    actual fun loadEnabledScreens(): Set<String>? = store.getStringSet(ProfileScopedKey.of("enabled_screens"))
    actual fun saveEnabledScreens(keys: Set<String>?) { if (keys == null) store.remove(ProfileScopedKey.of("enabled_screens")) else store.putStringSet(ProfileScopedKey.of("enabled_screens"), keys) }
}
