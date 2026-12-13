package com.nuvio.app.features.player

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.nativeCanvas
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import com.nuvio.app.features.player.mpv.LibMpv
import com.nuvio.app.features.player.mpv.MpvPlayer
import kotlinx.coroutines.delay

private class DesktopPlayerController(
    private val player: MpvPlayer,
    private val onRetry: () -> Unit,
) : PlayerEngineController {
    override fun play() {
        // keep-open parks a finished file paused at its end; Play starts it again.
        if (player.get("eof-reached") == "yes") player.command("seek", "0", "absolute")
        player.set("pause", "no")
    }

    override fun pause() = player.set("pause", "yes")
    override fun seekTo(positionMs: Long) = player.command("seek", (positionMs / 1000.0).toString(), "absolute")
    override fun seekBy(offsetMs: Long) = player.command("seek", (offsetMs / 1000.0).toString(), "relative")
    override fun retry() = onRetry()
    override fun setPlaybackSpeed(speed: Float) = player.set("speed", speed.toString())
    override fun setMuted(muted: Boolean) = player.set("mute", if (muted) "yes" else "no")
    override fun setSubtitleDelayMs(delayMs: Int) = player.set("sub-delay", (delayMs / 1000.0).toString())
    override val supportsAudioDelay: Boolean get() = true
    override fun setAudioDelayMs(delayMs: Int) = player.set("audio-delay", (delayMs / 1000.0).toString())

    private class MpvTrack(
        val id: String,
        val title: String?,
        val language: String?,
        val selected: Boolean,
        val forced: Boolean,
    )

    private fun tracks(type: String): List<MpvTrack> {
        val count = player.get("track-list/count")?.toIntOrNull() ?: return emptyList()
        return (0 until count).mapNotNull { i ->
            fun value(name: String) = player.get("track-list/$i/$name")
            if (value("type") != type) return@mapNotNull null
            MpvTrack(
                id = value("id") ?: return@mapNotNull null,
                title = value("title"),
                language = value("lang"),
                selected = value("selected") == "yes",
                forced = value("forced") == "yes",
            )
        }
    }

    private fun label(track: MpvTrack, position: Int) =
        track.title ?: track.language?.uppercase() ?: "Track ${position + 1}"

    override fun getAudioTracks(): List<AudioTrack> = tracks("audio").mapIndexed { i, t ->
        AudioTrack(index = i, id = t.id, label = label(t, i), language = t.language, isSelected = t.selected)
    }

    override fun getSubtitleTracks(): List<SubtitleTrack> = tracks("sub").mapIndexed { i, t ->
        SubtitleTrack(index = i, id = t.id, label = label(t, i), language = t.language, isSelected = t.selected, isForced = t.forced)
    }

    override fun applyAudioLanguagePreferences(languages: List<String>) {
        if (languages.isNotEmpty()) player.set("alang", languages.joinToString(","))
    }

    override fun selectAudioTrack(index: Int) {
        tracks("audio").getOrNull(index)?.let { player.set("aid", it.id) }
    }

    override fun selectSubtitleTrack(index: Int) {
        if (index < 0) player.set("sid", "no")
        else tracks("sub").getOrNull(index)?.let { player.set("sid", it.id) }
    }

    override fun setSubtitleUri(url: String) = player.command("sub-add", url, "select")

    override fun clearExternalSubtitle() {
        val count = player.get("track-list/count")?.toIntOrNull() ?: return
        (0 until count)
            .filter { player.get("track-list/$it/type") == "sub" && player.get("track-list/$it/external") == "yes" }
            .mapNotNull { player.get("track-list/$it/id") }
            .forEach { player.command("sub-remove", it) }
    }

    override fun clearExternalSubtitleAndSelect(trackIndex: Int) {
        clearExternalSubtitle()
        selectSubtitleTrack(trackIndex)
    }
}

private fun mpvOptions(
    sourceHeaders: Map<String, String>,
    startMs: Long?,
    playWhenReady: Boolean,
): Map<String, String> = buildMap {
    val headers = sanitizePlaybackHeaders(sourceHeaders)
    headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.let { put("user-agent", it.value) }
    val others = headers.filterKeys { !it.equals("User-Agent", true) }
    if (others.isNotEmpty()) {
        // A list option: commas inside a value have to be escaped.
        put("http-header-fields", others.entries.joinToString(",") { "${it.key}: ${it.value}".replace(",", "\\,") })
    }
    if (startMs != null && startMs > 0) put("start", (startMs / 1000.0).toString())
    put("pause", if (playWhenReady) "no" else "yes")
}

private fun MpvPlayer.snapshot(loaded: Boolean): PlayerPlaybackSnapshot {
    fun seconds(name: String) = get(name)?.toDoubleOrNull()?.let { (it * 1000).toLong() }
    val paused = get("pause") == "yes"
    val ended = get("eof-reached") == "yes"
    val buffering = get("paused-for-cache") == "yes" || get("seeking") == "yes"
    val position = seconds("time-pos") ?: 0L
    return PlayerPlaybackSnapshot(
        isLoading = !loaded || buffering,
        isOpening = !loaded,
        isPlaying = loaded && !paused && !ended && !buffering,
        isEnded = ended,
        durationMs = seconds("duration") ?: 0L,
        positionMs = position,
        bufferedPositionMs = seconds("demuxer-cache-time") ?: position,
        playbackSpeed = get("speed")?.toFloatOrNull() ?: 1f,
        videoWidth = get("dwidth")?.toIntOrNull() ?: 0,
        videoHeight = get("dheight")?.toIntOrNull() ?: 0,
        isSeekable = get("seekable") == "yes",
    )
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
    val error by rememberUpdatedState(onError)
    val snapshotListener by rememberUpdatedState(onSnapshot)
    var attempt by remember { mutableIntStateOf(0) }
    var loaded by remember(sourceUrl, attempt) { mutableStateOf(false) }

    val player = remember(sourceUrl, sourceAudioUrl, sourceHeaders, attempt) {
        val mpv = LibMpv.instance ?: return@remember null
        runCatching {
            MpvPlayer(
                mpv = mpv,
                options = mpvOptions(sourceHeaders, initialPositionMs, playWhenReady),
                onLoaded = { loaded = true },
                onFailed = { error("Playback failed: $it") },
            )
        }.getOrNull()
    }

    DisposableEffect(player) {
        onDispose { player?.close() }
    }

    LaunchedEffect(player) {
        if (player == null) {
            error("The video engine (libmpv-2.dll) could not be started.")
            return@LaunchedEffect
        }
        error(null)
        player.command("loadfile", sourceUrl)
        onControllerReady(DesktopPlayerController(player) { attempt++ })
        initialPositionRequestKey?.let { onInitialPositionHandled(it, true) }
        while (true) {
            snapshotListener(player.snapshot(loaded))
            delay(250)
        }
    }

    // Side tracks can only be added once the main file is open.
    LaunchedEffect(player, loaded) {
        if (player == null || !loaded) return@LaunchedEffect
        sourceAudioUrl?.takeIf { it.isNotBlank() }?.let { player.command("audio-add", it, "select") }
        externalSubtitles.forEach { sub ->
            player.command("sub-add", sub.url, "auto", sub.name ?: sub.language, sub.language)
        }
    }

    LaunchedEffect(player, playWhenReady) { player?.set("pause", if (playWhenReady) "no" else "yes") }

    LaunchedEffect(player, resizeMode) {
        player?.set("keepaspect", if (resizeMode == PlayerResizeMode.Fill) "no" else "yes")
        player?.set("panscan", if (resizeMode == PlayerResizeMode.Zoom) "1.0" else "0.0")
        player?.redraw()
    }

    Box(
        modifier.fillMaxSize().background(Color.Black)
            .onSizeChanged { player?.setTargetSize(it.width, it.height) },
    ) {
        player?.let { current ->
            Canvas(Modifier.fillMaxSize()) {
                synchronized(current.frameLock) {
                    val image = current.frame ?: return@synchronized
                    drawContext.canvas.nativeCanvas.drawImageRect(
                        image,
                        Rect.makeWH(image.width.toFloat(), image.height.toFloat()),
                        Rect.makeWH(size.width, size.height),
                        SamplingMode.LINEAR,
                        null,
                        true,
                    )
                }
            }
        }
    }
}
