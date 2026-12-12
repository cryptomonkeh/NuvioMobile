package com.nuvio.app.features.plugins

import com.nuvio.app.core.storage.DesktopStorage
import java.io.File

internal object PluginStorage {
    private val store get() = DesktopStorage.store("nuvio_plugins")
    private val scraperCodeStore: PluginScraperCodeFileStore by lazy {
        val base = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
            ?: System.getProperty("user.home").orEmpty()
        PluginScraperCodeFileStore(File(base, "NuvioPlusIPTV/nuvio_plugin_scrapers"))
    }

    fun loadState(profileId: Int): String? = store.getString("plugins_state_$profileId")

    fun saveState(profileId: Int, payload: String) {
        store.putString("plugins_state_$profileId", payload)
    }

    fun hasScraperCode(profileId: Int, scraperId: String): Boolean =
        scraperCodeStore.contains(profileId, scraperId)

    fun loadScraperCode(profileId: Int, scraperId: String): String? =
        scraperCodeStore.load(profileId, scraperId)

    fun saveScraperCode(profileId: Int, scraperId: String, code: String, overwrite: Boolean): Boolean =
        scraperCodeStore.save(profileId, scraperId, code, overwrite)

    fun loadScraperSettings(scraperId: String): String? = store.getString("settings_$scraperId")

    fun saveScraperSettings(scraperId: String, payload: String) {
        store.putString("settings_$scraperId", payload)
    }
}

internal fun currentPluginPlatform(): String = "desktop"

internal fun currentEpochMillis(): Long = System.currentTimeMillis()
