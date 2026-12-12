package com.nuvio.app.features.trakt

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object TraktAuthStorage {
    private val store = DesktopStorage.store("nuvio_trakt_auth_storage")
    actual fun loadPayload(profileId: Int): String? = store.getString("payload_" + profileId)
    actual fun savePayload(profileId: Int, payload: String) = store.putString("payload_" + profileId, payload)
    actual fun removeProfile(profileId: Int) {}
}
