package com.nuvio.app.core.sync

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Fed by the window's focus listener in Main.kt: "the user came back to the app". */
internal actual object AppForegroundMonitor {
    private val _events = MutableSharedFlow<AppVisibility>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    actual fun events(): Flow<AppVisibility> = _events.asSharedFlow()

    fun onWindowGainedFocus() {
        _events.tryEmit(AppVisibility.Foreground)
    }

    fun onWindowLostFocus() {
        _events.tryEmit(AppVisibility.Background)
    }
}
