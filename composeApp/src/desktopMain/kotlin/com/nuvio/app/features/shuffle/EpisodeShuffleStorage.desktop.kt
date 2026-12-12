package com.nuvio.app.features.shuffle

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object EpisodeShuffleStorage {
    private val store = DesktopStorage.store("nuvio_episode_shuffle_storage")
    actual fun load(profileId: Int): String? = store.getString("_" + profileId)
    actual fun save(profileId: Int, payload: String) = store.putString("_" + profileId, payload)
}
