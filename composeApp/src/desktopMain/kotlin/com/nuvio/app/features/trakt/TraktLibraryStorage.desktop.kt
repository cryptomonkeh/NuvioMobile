package com.nuvio.app.features.trakt

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object TraktLibraryStorage {
    private val store = DesktopStorage.store("nuvio_trakt_library_storage")
    actual fun loadPayload(): String? = store.getString(ProfileScopedKey.of("payload"))
    actual fun savePayload(payload: String) = store.putString(ProfileScopedKey.of("payload"), payload)
}
