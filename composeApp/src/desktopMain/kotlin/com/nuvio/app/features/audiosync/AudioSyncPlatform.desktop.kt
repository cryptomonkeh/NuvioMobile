package com.nuvio.app.features.audiosync

import com.nuvio.app.core.storage.DesktopStorage
import java.util.concurrent.atomic.AtomicBoolean

private val initialized = AtomicBoolean(false)

internal actual fun ensureAudioSyncInitialized() {
    if (!initialized.compareAndSet(false, true)) return
    val store = DesktopStorage.store("nuvio_audio_sync")
    AudioSyncSettings.installPersistence(
        load = { key -> store.getBoolean(key) },
        save = { key, value -> store.putBoolean(key, value) },
        loadString = { key -> store.getString(key) },
        saveString = { key, value -> store.putString(key, value) },
    )
}
