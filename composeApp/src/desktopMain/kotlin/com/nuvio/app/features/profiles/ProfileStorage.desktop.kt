package com.nuvio.app.features.profiles

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object ProfileStorage {
    private val store = DesktopStorage.store("nuvio_profile_storage")
    actual fun onActiveProfileChanged(id: Int) {}
    actual fun onProfileRemoved(id: Int) {}
    actual fun loadPayload(): String? = store.getString(ProfileScopedKey.of("payload"))
    actual fun savePayload(payload: String) = store.putString(ProfileScopedKey.of("payload"), payload)
}
