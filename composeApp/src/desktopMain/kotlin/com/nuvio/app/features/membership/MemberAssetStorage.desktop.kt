package com.nuvio.app.features.membership

import com.nuvio.app.core.storage.DesktopStorage
import java.io.File

internal actual object MemberAssetStorage {
    private val store = DesktopStorage.store("nuvio_member_assets")
    private val dir: File by lazy {
        val base = System.getenv("APPDATA")?.takeIf { it.isNotBlank() } ?: System.getProperty("user.home").orEmpty()
        File(base, "NuvioPlusIPTV/member_assets").apply { mkdirs() }
    }
    private fun file(prefix: String, key: String) = File(dir, prefix + "_" + key.replace(Regex("[^A-Za-z0-9._-]"), "_"))

    actual fun loadAccessPayload(): String? = store.getString("access_payload")
    actual fun saveAccessPayload(payload: String) = store.putString("access_payload", payload)
    actual fun loadProfileBackgroundCatalogPayload(): String? = store.getString("profile_background_catalog")
    actual fun saveProfileBackgroundCatalogPayload(payload: String) = store.putString("profile_background_catalog", payload)
    actual fun loadProfileBackground(cacheKey: String): ByteArray? =
        runCatching { file("bg", cacheKey).takeIf { it.isFile }?.readBytes() }.getOrNull()
    actual fun saveProfileBackground(cacheKey: String, bytes: ByteArray) {
        runCatching { file("bg", cacheKey).writeBytes(bytes) }
    }
    actual fun loadProfileAvatar(cacheKey: String): String? =
        file("avatar", cacheKey).takeIf { it.isFile }?.toURI()?.toString()
    actual fun saveProfileAvatar(cacheKey: String, bytes: ByteArray): String? = runCatching {
        file("avatar", cacheKey).also { it.writeBytes(bytes) }.toURI().toString()
    }.getOrNull()
    actual fun clearAccess() {
        store.putString("access_payload", null)
    }
}
