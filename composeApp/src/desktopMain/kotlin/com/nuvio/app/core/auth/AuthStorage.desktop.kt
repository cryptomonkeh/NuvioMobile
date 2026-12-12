package com.nuvio.app.core.auth

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object AuthStorage {
    private val store = DesktopStorage.store("nuvio_auth_storage")
    actual fun loadAnonymousUserId(): String? = store.getString(ProfileScopedKey.of("anonymous_user_id"))
    actual fun saveAnonymousUserId(userId: String) = store.putString(ProfileScopedKey.of("anonymous_user_id"), userId)
    actual fun clearAnonymousUserId() {}
    actual fun loadFlag(key: String): Boolean = store.getBoolean("flag_" + key) ?: false
    actual fun saveFlag(key: String, value: Boolean) = store.putBoolean("flag_" + key, value)
}
