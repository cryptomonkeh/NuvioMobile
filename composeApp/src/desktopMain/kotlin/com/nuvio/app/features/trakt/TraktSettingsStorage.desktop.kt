package com.nuvio.app.features.trakt

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object TraktSettingsStorage {
    private val store = DesktopStorage.store("nuvio_trakt_settings_storage")
    actual fun loadPayload(): String? = store.getString(ProfileScopedKey.of("payload"))
    actual fun savePayload(payload: String) = store.putString(ProfileScopedKey.of("payload"), payload)
    actual fun loadPendingWatchProgressSourcePayload(profileId: Int): String? = store.getString("pending_watch_progress_source_payload_" + profileId)
    actual fun savePendingWatchProgressSourcePayload(profileId: Int, payload: String) = store.putString("pending_watch_progress_source_payload_" + profileId, payload)
    actual fun clearPendingWatchProgressSourcePayload(profileId: Int) {}
}
