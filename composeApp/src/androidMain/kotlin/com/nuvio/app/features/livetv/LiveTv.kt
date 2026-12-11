package com.nuvio.app.features.livetv

import com.nuvio.app.port.PortKeyValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/** The phone app's Live TV singletons (the TV app gets these from Hilt). */
object LiveTv {
    val repository: LiveTvRepository by lazy { LiveTvRepository() }
    val sports: LiveTvSports by lazy { LiveTvSports(repository) }
    val settings: LiveTvSettingsStore by lazy { LiveTvSettingsStore() }
}

data class LiveTvScreenSettings(val lastGroup: String? = null)

/** Remembers the last channel group picked in the guide. Sources live in the Live TV engine's own store. */
class LiveTvSettingsStore {
    private val state = MutableStateFlow(
        LiveTvScreenSettings(lastGroup = runCatching { PortKeyValue.get(STORE, KEY_GROUP) }.getOrNull()?.ifBlank { null })
    )
    val settings: StateFlow<LiveTvScreenSettings> = state.asStateFlow()

    suspend fun setLastGroup(group: String?) {
        state.value = state.value.copy(lastGroup = group)
        withContext(Dispatchers.IO) { runCatching { PortKeyValue.put(STORE, KEY_GROUP, group.orEmpty()) } }
    }

    private companion object {
        const val STORE = "livetv_screen"
        const val KEY_GROUP = "last_group"
    }
}
