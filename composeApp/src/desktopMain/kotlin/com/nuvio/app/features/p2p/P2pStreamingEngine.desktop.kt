package com.nuvio.app.features.p2p

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The built-in torrent engine isn't part of the desktop build; P2P streaming reports itself unavailable. */
actual object P2pStreamingEngine {
    private val _state = MutableStateFlow<P2pStreamingState>(P2pStreamingState.Idle)
    actual val state: StateFlow<P2pStreamingState> = _state.asStateFlow()
    private val _cacheState = MutableStateFlow(P2pCacheUiState())
    actual val cacheState: StateFlow<P2pCacheUiState> = _cacheState.asStateFlow()

    actual suspend fun startStream(request: P2pStreamRequest): String =
        throw UnsupportedOperationException("Built-in P2P streaming is not available in the desktop build.")

    actual suspend fun clearCache(): P2pCacheClearResult = P2pCacheClearResult(0L, 0L, 0L)
    actual fun stopStream() {}
    actual fun shutdown() {}
}
