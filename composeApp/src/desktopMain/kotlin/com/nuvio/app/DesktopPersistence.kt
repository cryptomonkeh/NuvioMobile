package com.nuvio.app

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.DesktopTypedPrefs
import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.features.autosync.AutoSyncPreferencesRepository
import com.nuvio.app.features.livetv.data.LiveTvPreferences
import com.nuvio.app.features.livetv.data.PrefValue

/** Connects the shared settings that each platform has to save itself. Call once, before App(). */
internal object DesktopPersistence {
    fun install() {
        val folder = DesktopStorage.rootDir.resolve("settings")

        val liveTv = DesktopTypedPrefs(folder.resolve("livetv.bin"))
        val liveTvDevice = DesktopTypedPrefs(folder.resolve("livetv-device.bin"))
        LiveTvPreferences.installPersistence(
            load = liveTv::read,
            save = liveTv::write,
            loadDevice = liveTvDevice::read,
            saveDevice = liveTvDevice::write,
            saveAcknowledged = liveTv::writeAcknowledged,
        )

        val autoSync = DesktopTypedPrefs(folder.resolve("autosync.bin"))
        fun get(name: String) = autoSync.read()[ProfileScopedKey.of(name)]
        fun put(name: String, value: PrefValue) = autoSync.write(autoSync.read() + (ProfileScopedKey.of(name) to value))
        AutoSyncPreferencesRepository.installPersistence(
            load = { (get("preferred_subtitle_auto_sync_on_start") as? PrefValue.Bool)?.value },
            save = { put("preferred_subtitle_auto_sync_on_start", PrefValue.Bool(it)) },
            loadAggressiveMode = { (get("auto_sync_aggressive_mode") as? PrefValue.Bool)?.value },
            saveAggressiveMode = { put("auto_sync_aggressive_mode", PrefValue.Bool(it)) },
            loadSyncToleranceMs = { (get("auto_sync_tolerance_ms") as? PrefValue.Int)?.value },
            saveSyncToleranceMs = { put("auto_sync_tolerance_ms", PrefValue.Int(it)) },
        )
    }
}
