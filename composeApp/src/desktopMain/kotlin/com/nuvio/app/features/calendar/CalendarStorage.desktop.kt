package com.nuvio.app.features.calendar

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object CalendarStorage {
    private val store = DesktopStorage.store("nuvio_calendar_storage")
    actual fun loadPayload(profileId: Int): String? = store.getString("payload_" + profileId)
    actual fun savePayload(profileId: Int, payload: String) = store.putString("payload_" + profileId, payload)
    actual fun loadViewMode(): String? = store.getString(ProfileScopedKey.of("view_mode"))
    actual fun saveViewMode(value: String) = store.putString(ProfileScopedKey.of("view_mode"), value)
}
