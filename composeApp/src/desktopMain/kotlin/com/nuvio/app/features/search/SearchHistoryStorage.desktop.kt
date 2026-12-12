package com.nuvio.app.features.search

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object SearchHistoryStorage {
    private val store = DesktopStorage.store("nuvio_search_history_storage")
    actual fun loadPayload(): String? = store.getString(ProfileScopedKey.of("payload"))
    actual fun savePayload(payload: String) = store.putString(ProfileScopedKey.of("payload"), payload)
    actual fun loadEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("enabled"))
    actual fun saveEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enabled"), enabled)
}
