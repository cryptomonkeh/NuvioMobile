package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private const val DESKTOP_PLAYER_UNAVAILABLE = "Playback is not available in the desktop build yet."

/** Stage 1: the engine surface reports "not on desktop" instead of playing. The libmpv bridge replaces this. */
private object NoOpDesktopPlayerController : PlayerEngineController {
    override fun play() {}
    override fun pause() {}
    override fun seekTo(positionMs: Long) {}
    override fun seekBy(offsetMs: Long) {}
    override fun retry() {}
    override fun setPlaybackSpeed(speed: Float) {}
    override fun getAudioTracks(): List<AudioTrack> = emptyList()
    override fun getSubtitleTracks(): List<SubtitleTrack> = emptyList()
    override fun applyAudioLanguagePreferences(languages: List<String>) {}
    override fun selectAudioTrack(index: Int) {}
    override fun selectSubtitleTrack(index: Int) {}
    override fun setSubtitleUri(url: String) {}
    override fun clearExternalSubtitle() {}
    override fun clearExternalSubtitleAndSelect(trackIndex: Int) {}
}

@Composable
actual fun PlatformPlayerSurface(
    sourceUrl: String,
    sourceAudioUrl: String?,
    sourceHeaders: Map<String, String>,
    sourceResponseHeaders: Map<String, String>,
    stalkerMediaPolicy: com.nuvio.app.features.livetv.stalker.StalkerMediaPolicy?,
    clearKeys: String?,
    externalSubtitles: List<com.nuvio.app.features.streams.StreamSubtitle>,
    streamType: String?,
    continuousLive: Boolean,
    movieOrEpisode: Boolean,
    correctIptvPixelAspect: Boolean,
    useYoutubeChunkedPlayback: Boolean,
    modifier: Modifier,
    playWhenReady: Boolean,
    initialPositionMs: Long?,
    initialPositionRequestKey: String?,
    resizeMode: PlayerResizeMode,
    playbackEngine: AndroidPlaybackEngine?,
    useNativeController: Boolean,
    onInitialPositionHandled: (key: String, handled: Boolean) -> Unit,
    onControllerReady: (PlayerEngineController) -> Unit,
    onSnapshot: (PlayerPlaybackSnapshot) -> Unit,
    onError: (String?) -> Unit,
) {
    LaunchedEffect(sourceUrl) {
        onControllerReady(NoOpDesktopPlayerController)
        onError(DESKTOP_PLAYER_UNAVAILABLE)
    }
    Box(modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Text(DESKTOP_PLAYER_UNAVAILABLE, color = Color.White)
    }
}
