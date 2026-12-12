package com.nuvio.app.features.streams

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.serialization.json.JsonObject

internal actual object StreamBadgeSettingsStorage {
    private val store = DesktopStorage.store("nuvio_stream_badge_settings_storage")
    actual fun loadStreamBadgeRules(): String? = store.getString(ProfileScopedKey.of("stream_badge_rules"))
    actual fun saveStreamBadgeRules(rules: String) = store.putString(ProfileScopedKey.of("stream_badge_rules"), rules)
    actual fun loadShowFileSizeBadges(): Boolean? = store.getBoolean(ProfileScopedKey.of("show_file_size_badges"))
    actual fun saveShowFileSizeBadges(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("show_file_size_badges"), enabled)
    actual fun loadShowAddonLogo(): Boolean? = store.getBoolean(ProfileScopedKey.of("show_addon_logo"))
    actual fun saveShowAddonLogo(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("show_addon_logo"), enabled)
    actual fun loadShowInPlayer(): Boolean? = store.getBoolean(ProfileScopedKey.of("show_in_player"))
    actual fun saveShowInPlayer(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("show_in_player"), enabled)
    actual fun loadPlayerBadgeSource(): String? = store.getString(ProfileScopedKey.of("player_badge_source"))
    actual fun savePlayerBadgeSource(source: String) = store.putString(ProfileScopedKey.of("player_badge_source"), source)
    actual fun loadStreamBackgroundMode(): String? = store.getString(ProfileScopedKey.of("stream_background_mode"))
    actual fun saveStreamBackgroundMode(mode: String) = store.putString(ProfileScopedKey.of("stream_background_mode"), mode)
    actual fun loadStreamBadgePlacement(): String? = store.getString(ProfileScopedKey.of("stream_badge_placement"))
    actual fun saveStreamBadgePlacement(placement: String) = store.putString(ProfileScopedKey.of("stream_badge_placement"), placement)
    actual fun loadLegacyDebridStreamBadgeRules(): String? = store.getString(ProfileScopedKey.of("legacy_debrid_stream_badge_rules"))
    actual fun clearLegacyDebridStreamBadgeRules() {}
    actual fun exportToSyncPayload(): JsonObject = JsonObject(emptyMap())
    actual fun replaceFromSyncPayload(payload: JsonObject) {}
}
