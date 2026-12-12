package com.nuvio.app.features.p2p

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object P2pSettingsStorage {
    private val store = DesktopStorage.store("nuvio_p2p_settings_storage")
    actual fun loadP2pEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("p2p_enabled"))
    actual fun saveP2pEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("p2p_enabled"), enabled)
    actual fun loadEnableUpload(): Boolean? = store.getBoolean(ProfileScopedKey.of("enable_upload"))
    actual fun saveEnableUpload(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("enable_upload"), enabled)
    actual fun loadHideTorrentStats(): Boolean? = store.getBoolean(ProfileScopedKey.of("hide_torrent_stats"))
    actual fun saveHideTorrentStats(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("hide_torrent_stats"), enabled)
    actual fun loadTorrentProfile(): String? = store.getString(ProfileScopedKey.of("torrent_profile"))
    actual fun saveTorrentProfile(profile: String) = store.putString(ProfileScopedKey.of("torrent_profile"), profile)
    actual fun loadCacheSize(): String? = store.getString(ProfileScopedKey.of("cache_size"))
    actual fun saveCacheSize(size: String) = store.putString(ProfileScopedKey.of("cache_size"), size)
}
