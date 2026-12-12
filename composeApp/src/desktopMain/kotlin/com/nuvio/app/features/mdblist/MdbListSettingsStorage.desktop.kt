package com.nuvio.app.features.mdblist

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.serialization.json.JsonObject

internal actual object MdbListSettingsStorage {
    private val store = DesktopStorage.store("nuvio_mdb_list_settings_storage")
    actual fun loadEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("enabled"))
    actual fun saveEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enabled"), enabled)
    actual fun loadApiKey(): String? = store.getString(ProfileScopedKey.of("api_key"))
    actual fun saveApiKey(apiKey: String) = store.putString(ProfileScopedKey.of("api_key"), apiKey)
    actual fun loadUseImdb(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_imdb"))
    actual fun saveUseImdb(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_imdb"), enabled)
    actual fun loadUseTmdb(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_tmdb"))
    actual fun saveUseTmdb(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_tmdb"), enabled)
    actual fun loadUseTomatoes(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_tomatoes"))
    actual fun saveUseTomatoes(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_tomatoes"), enabled)
    actual fun loadUseMetacritic(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_metacritic"))
    actual fun saveUseMetacritic(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_metacritic"), enabled)
    actual fun loadUseTrakt(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_trakt"))
    actual fun saveUseTrakt(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_trakt"), enabled)
    actual fun loadUseLetterboxd(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_letterboxd"))
    actual fun saveUseLetterboxd(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_letterboxd"), enabled)
    actual fun loadUseAudience(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_audience"))
    actual fun saveUseAudience(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_audience"), enabled)
    actual fun loadUseMal(): Boolean? = store.getBoolean(ProfileScopedKey.of("use_mal"))
    actual fun saveUseMal(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("use_mal"), enabled)
    actual fun loadShowOnHero(): Boolean? = store.getBoolean(ProfileScopedKey.of("show_on_hero"))
    actual fun saveShowOnHero(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("show_on_hero"), enabled)
    actual fun exportToSyncPayload(): JsonObject = JsonObject(emptyMap())
    actual fun replaceFromSyncPayload(payload: JsonObject) {}
}
