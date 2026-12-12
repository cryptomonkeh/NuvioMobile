package com.nuvio.app.features.tmdb

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.serialization.json.JsonObject

internal actual object TmdbSettingsStorage {
    private val store = DesktopStorage.store("nuvio_tmdb_settings_storage")
    actual fun loadEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("enabled"))
    actual fun saveEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enabled"), enabled)
    actual fun loadApiKey(): String? = store.getString(ProfileScopedKey.of("api_key"))
    actual fun saveApiKey(apiKey: String) = store.putString(ProfileScopedKey.of("api_key"), apiKey)
    actual fun loadLanguage(): String? = store.getString(ProfileScopedKey.of("language"))
    actual fun saveLanguage(language: String) = store.putString(ProfileScopedKey.of("language"), language)
    actual fun loadUseTrailers(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_trailers"))
    actual fun saveUseTrailers(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_trailers"), enabled)
    actual fun loadUseArtwork(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_artwork"))
    actual fun saveUseArtwork(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_artwork"), enabled)
    actual fun loadUseBasicInfo(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_basic_info"))
    actual fun saveUseBasicInfo(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_basic_info"), enabled)
    actual fun loadUseDetails(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_details"))
    actual fun saveUseDetails(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_details"), enabled)
    actual fun loadUseCredits(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_credits"))
    actual fun saveUseCredits(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_credits"), enabled)
    actual fun loadUseProductions(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_productions"))
    actual fun saveUseProductions(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_productions"), enabled)
    actual fun loadUseNetworks(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_networks"))
    actual fun saveUseNetworks(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_networks"), enabled)
    actual fun loadUseEpisodes(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_episodes"))
    actual fun saveUseEpisodes(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_episodes"), enabled)
    actual fun loadUseSeasonPosters(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_season_posters"))
    actual fun saveUseSeasonPosters(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_season_posters"), enabled)
    actual fun loadUseMoreLikeThis(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_more_like_this"))
    actual fun saveUseMoreLikeThis(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_more_like_this"), enabled)
    actual fun loadUseCollections(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_collections"))
    actual fun saveUseCollections(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_collections"), enabled)
    actual fun exportToSyncPayload(): JsonObject = JsonObject(emptyMap())
    actual fun replaceFromSyncPayload(payload: JsonObject) {}
}
