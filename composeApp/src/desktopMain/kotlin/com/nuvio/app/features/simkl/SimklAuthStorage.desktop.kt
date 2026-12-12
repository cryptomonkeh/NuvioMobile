package com.nuvio.app.features.simkl

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object SimklAuthStorage {
    private val store = DesktopStorage.store("nuvio_simkl_auth_storage")
    actual fun loadMetadataPayload(): String? = store.getString(ProfileScopedKey.of("metadata_payload"))
    actual fun saveMetadataPayload(payload: String) = store.putString(ProfileScopedKey.of("metadata_payload"), payload)
    actual fun loadAccessToken(): String? = store.getString(ProfileScopedKey.of("access_token"))
    actual fun saveAccessToken(value: String?) = store.putString(ProfileScopedKey.of("access_token"), value)
    actual fun loadRefreshToken(): String? = store.getString(ProfileScopedKey.of("refresh_token"))
    actual fun saveRefreshToken(value: String?) = store.putString(ProfileScopedKey.of("refresh_token"), value)
    actual fun loadCodeVerifier(): String? = store.getString(ProfileScopedKey.of("code_verifier"))
    actual fun saveCodeVerifier(value: String?) = store.putString(ProfileScopedKey.of("code_verifier"), value)
    actual fun removeProfile(profileId: Int) {}
}
