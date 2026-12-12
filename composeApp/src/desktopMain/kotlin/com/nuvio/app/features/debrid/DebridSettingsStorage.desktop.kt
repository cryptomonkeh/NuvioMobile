package com.nuvio.app.features.debrid

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.serialization.json.JsonObject

internal actual object DebridSettingsStorage {
    private val store = DesktopStorage.store("nuvio_debrid_settings_storage")
    actual fun loadEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("enabled"))
    actual fun saveEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enabled"), enabled)
    actual fun loadCloudLibraryEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("cloud_library_enabled"))
    actual fun saveCloudLibraryEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("cloud_library_enabled"), enabled)
    actual fun loadPreferredResolverProviderId(): String? = store.getString(ProfileScopedKey.of("preferred_resolver_provider_id"))
    actual fun savePreferredResolverProviderId(providerId: String) = store.putString(ProfileScopedKey.of("preferred_resolver_provider_id"), providerId)
    actual fun loadProviderApiKey(providerId: String): String? = store.getString("provider_api_key_" + providerId)
    actual fun saveProviderApiKey(providerId: String, apiKey: String) = store.putString("provider_api_key_" + providerId, apiKey)
    actual fun loadTorboxApiKey(): String? = store.getString(ProfileScopedKey.of("torbox_api_key"))
    actual fun saveTorboxApiKey(apiKey: String) = store.putString(ProfileScopedKey.of("torbox_api_key"), apiKey)
    actual fun loadRealDebridApiKey(): String? = store.getString(ProfileScopedKey.of("real_debrid_api_key"))
    actual fun saveRealDebridApiKey(apiKey: String) = store.putString(ProfileScopedKey.of("real_debrid_api_key"), apiKey)
    actual fun loadInstantPlaybackPreparationLimit(): Int? = store.getInt(ProfileScopedKey.of("instant_playback_preparation_limit"))
    actual fun saveInstantPlaybackPreparationLimit(limit: Int) = store.putInt(ProfileScopedKey.of("instant_playback_preparation_limit"), limit)
    actual fun loadStreamMaxResults(): Int? = store.getInt(ProfileScopedKey.of("stream_max_results"))
    actual fun saveStreamMaxResults(maxResults: Int) = store.putInt(ProfileScopedKey.of("stream_max_results"), maxResults)
    actual fun loadStreamSortMode(): String? = store.getString(ProfileScopedKey.of("stream_sort_mode"))
    actual fun saveStreamSortMode(mode: String) = store.putString(ProfileScopedKey.of("stream_sort_mode"), mode)
    actual fun loadStreamMinimumQuality(): String? = store.getString(ProfileScopedKey.of("stream_minimum_quality"))
    actual fun saveStreamMinimumQuality(quality: String) = store.putString(ProfileScopedKey.of("stream_minimum_quality"), quality)
    actual fun loadStreamDolbyVisionFilter(): String? = store.getString(ProfileScopedKey.of("stream_dolby_vision_filter"))
    actual fun saveStreamDolbyVisionFilter(filter: String) = store.putString(ProfileScopedKey.of("stream_dolby_vision_filter"), filter)
    actual fun loadStreamHdrFilter(): String? = store.getString(ProfileScopedKey.of("stream_hdr_filter"))
    actual fun saveStreamHdrFilter(filter: String) = store.putString(ProfileScopedKey.of("stream_hdr_filter"), filter)
    actual fun loadStreamCodecFilter(): String? = store.getString(ProfileScopedKey.of("stream_codec_filter"))
    actual fun saveStreamCodecFilter(filter: String) = store.putString(ProfileScopedKey.of("stream_codec_filter"), filter)
    actual fun loadStreamPreferences(): String? = store.getString(ProfileScopedKey.of("stream_preferences"))
    actual fun saveStreamPreferences(preferences: String) = store.putString(ProfileScopedKey.of("stream_preferences"), preferences)
    actual fun loadStreamNameTemplate(): String? = store.getString(ProfileScopedKey.of("stream_name_template"))
    actual fun saveStreamNameTemplate(template: String) = store.putString(ProfileScopedKey.of("stream_name_template"), template)
    actual fun loadStreamDescriptionTemplate(): String? = store.getString(ProfileScopedKey.of("stream_description_template"))
    actual fun saveStreamDescriptionTemplate(template: String) = store.putString(ProfileScopedKey.of("stream_description_template"), template)
    actual fun loadPendingDeviceAuthorization(providerId: String): String? = store.getString("pending_device_authorization_" + providerId)
    actual fun savePendingDeviceAuthorization(providerId: String, payload: String) = store.putString("pending_device_authorization_" + providerId, payload)
    actual fun clearPendingDeviceAuthorization(providerId: String) {}
    actual fun exportToSyncPayload(): JsonObject = JsonObject(emptyMap())
    actual fun replaceFromSyncPayload(payload: JsonObject) {}
}
