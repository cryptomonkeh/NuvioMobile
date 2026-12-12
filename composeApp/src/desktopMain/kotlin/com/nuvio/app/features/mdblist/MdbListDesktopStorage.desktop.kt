package com.nuvio.app.features.mdblist

import com.nuvio.app.core.storage.DesktopStorage

internal actual object PlatformMdbListAuthPersistence : MdbListAuthPersistence {
    private val store = DesktopStorage.store("nuvio_mdblist_auth")
    actual override fun read(profileId: Int): String? = store.getString("auth_$profileId")
    actual override fun write(profileId: Int, value: String?) = store.putString("auth_$profileId", value)
    actual override fun clear() {
        store.keys().forEach { store.putString(it, null) }
    }
}

internal actual object PlatformMdbListSyncStorage : MdbListSyncStorage {
    private val store = DesktopStorage.store("nuvio_mdblist_sync")
    actual override suspend fun load(profileId: Int): String? = store.getString("sync_$profileId")
    actual override suspend fun save(profileId: Int, payload: String, checkScope: () -> Unit) {
        checkScope()
        store.putString("sync_$profileId", payload)
    }
    actual override suspend fun remove(profileId: Int, checkScope: () -> Unit) {
        checkScope()
        store.putString("sync_$profileId", null)
    }
    actual fun clearAll() {
        store.keys().forEach { store.putString(it, null) }
    }
}
