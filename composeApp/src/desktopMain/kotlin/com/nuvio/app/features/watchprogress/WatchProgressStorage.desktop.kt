package com.nuvio.app.features.watchprogress

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object WatchProgressStorage {
    private val store = DesktopStorage.store("nuvio_watch_progress_storage")
    actual fun loadPayload(profileId: Int): String? = store.getString("payload_" + profileId)
    actual fun savePayload(profileId: Int, payload: String) = store.putString("payload_" + profileId, payload)
}
