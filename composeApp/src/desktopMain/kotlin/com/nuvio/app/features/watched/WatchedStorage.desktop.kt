package com.nuvio.app.features.watched

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

actual object WatchedStorage {
    private val store = DesktopStorage.store("nuvio_watched_storage")
    actual fun loadPayload(profileId: Int): String? = store.getString("payload_" + profileId)
    actual fun savePayload(profileId: Int, payload: String) = store.putString("payload_" + profileId, payload)
}
