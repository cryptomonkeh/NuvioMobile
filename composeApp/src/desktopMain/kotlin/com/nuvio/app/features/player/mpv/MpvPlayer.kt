package com.nuvio.app.features.player.mpv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sun.jna.Memory
import com.sun.jna.NativeLong
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import kotlin.concurrent.thread

/**
 * One libmpv instance drawing into memory. Frames come out as Compose images, so the phone app's own
 * player controls sit on top of the video like any other content.
 */
internal class MpvPlayer(
    private val mpv: LibMpv,
    options: Map<String, String>,
    private val onLoaded: () -> Unit,
    private val onFailed: (String) -> Unit,
) {
    var frame: Image? by mutableStateOf(null)
        private set

    /** Held while drawing [frame] and while swapping it, so a frame is never freed mid-draw. */
    val frameLock = Any()

    @Volatile private var closing = false
    @Volatile private var targetWidth = 0
    @Volatile private var targetHeight = 0
    @Volatile private var redraw = false

    private val handle: Pointer = mpv.mpv_create() ?: error("libmpv could not be created")
    private val render: Pointer
    private val renderThread: Thread
    private val eventThread: Thread

    init {
        (BASE_OPTIONS + options).forEach { (name, value) -> mpv.mpv_set_option_string(handle, name, value) }
        check(mpv.mpv_initialize(handle) >= 0) { "libmpv failed to initialize" }
        val apiType = Memory(3).apply { setString(0, "sw") }
        val out = PointerByReference()
        val status = mpv.mpv_render_context_create(out, handle, renderParams(LibMpv.RENDER_PARAM_API_TYPE to apiType))
        check(status >= 0) { "libmpv renderer: ${mpv.mpv_error_string(status)}" }
        render = out.value
        renderThread = thread(name = "mpv-render", isDaemon = true) { renderLoop() }
        eventThread = thread(name = "mpv-events", isDaemon = true) { eventLoop() }
    }

    fun setTargetSize(width: Int, height: Int) {
        if (width == targetWidth && height == targetHeight) return
        targetWidth = width
        targetHeight = height
        redraw = true
    }

    fun command(vararg args: String) {
        if (!closing) mpv.mpv_command(handle, arrayOf<String?>(*args, null))
    }

    fun set(property: String, value: String) {
        if (!closing) mpv.mpv_set_property_string(handle, property, value)
    }

    fun get(property: String): String? {
        if (closing) return null
        val pointer = mpv.mpv_get_property_string(handle, property) ?: return null
        return try {
            pointer.getString(0, "UTF-8")
        } finally {
            mpv.mpv_free(pointer)
        }
    }

    fun redraw() {
        redraw = true
    }

    /** Stops both threads before freeing libmpv. Runs off the UI thread: closing a stalled stream can block. */
    fun close() {
        if (closing) return
        closing = true
        thread(name = "mpv-close", isDaemon = true) {
            renderThread.join()
            swapFrame(null)
            eventThread.join()
            mpv.mpv_render_context_free(render)
            mpv.mpv_terminate_destroy(handle)
        }
    }

    private fun renderLoop() {
        var buffer: Memory? = null
        var pixels = ByteArray(0)
        val size = Memory(8)
        val stride = Memory(NativeLong.SIZE.toLong().coerceAtLeast(8))
        val format = Memory(8).apply { setString(0, "bgr0") }
        while (!closing) {
            val hasFrame = mpv.mpv_render_context_update(render) and LibMpv.RENDER_UPDATE_FRAME != 0L
            var width = targetWidth
            var height = targetHeight
            if ((!hasFrame && !redraw) || width <= 0 || height <= 0) {
                Thread.sleep(4)
                continue
            }
            redraw = false
            // Every pixel here is drawn by the CPU, so never draw bigger than the video itself:
            // the screen stretches the smaller picture on the graphics chip.
            val videoWidth = get("dwidth")?.toIntOrNull() ?: 0
            val videoHeight = get("dheight")?.toIntOrNull() ?: 0
            if (videoWidth > 0 && videoHeight > 0) {
                val scale = minOf(
                    1.0,
                    maxOf(videoWidth.toDouble() / width, videoHeight.toDouble() / height),
                    MAX_RENDER_WIDTH.toDouble() / width,
                )
                width = (width * scale).toInt().coerceAtLeast(2)
                height = (height * scale).toInt().coerceAtLeast(2)
            }
            val rowBytes = width * 4
            val bytes = rowBytes * height
            if (pixels.size != bytes) {
                pixels = ByteArray(bytes)
                buffer = Memory(bytes.toLong())
            }
            val target = buffer ?: continue
            size.setInt(0, width)
            size.setInt(4, height)
            stride.setLong(0, rowBytes.toLong()) // size_t on 64-bit Windows
            val status = mpv.mpv_render_context_render(
                render,
                renderParams(
                    LibMpv.RENDER_PARAM_SW_SIZE to size,
                    LibMpv.RENDER_PARAM_SW_FORMAT to format,
                    LibMpv.RENDER_PARAM_SW_STRIDE to stride,
                    LibMpv.RENDER_PARAM_SW_POINTER to target,
                ),
            )
            if (status < 0) continue
            target.read(0, pixels, 0, bytes)
            // "bgr0" leaves the fourth byte at 0, which Skia would draw as fully transparent.
            for (i in 3 until bytes step 4) pixels[i] = -1
            val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)
            swapFrame(Image.makeRaster(info, pixels, rowBytes))
        }
    }

    /** Frees the old frame at once: each is megabytes of memory the garbage collector can't see. */
    private fun swapFrame(next: Image?) = synchronized(frameLock) {
        val old = frame
        frame = next
        old?.close()
    }

    private fun eventLoop() {
        while (!closing) {
            val event = mpv.mpv_wait_event(handle, 0.2) ?: continue
            when (event.getInt(0)) {
                LibMpv.EVENT_FILE_LOADED -> onLoaded()
                LibMpv.EVENT_END_FILE -> {
                    // mpv_event { int event_id; int error; uint64 reply_userdata; void *data }
                    val data = event.getPointer(16) ?: continue
                    // mpv_event_end_file { int reason; int error; ... }
                    if (data.getInt(0) == LibMpv.END_FILE_REASON_ERROR) onFailed(mpv.mpv_error_string(data.getInt(4)))
                }
            }
        }
    }

    private companion object {
        const val MAX_RENDER_WIDTH = 1920

        val BASE_OPTIONS = mapOf(
            "vo" to "libmpv",
            "hwdec" to "auto-copy-safe",
            "demuxer-max-bytes" to "64MiB",
            "demuxer-max-back-bytes" to "16MiB",
            "keep-open" to "yes",
            "osc" to "no",
            "osd-level" to "0",
            "terminal" to "no",
            "input-default-bindings" to "no",
            "ytdl" to "no",
            "audio-client-name" to "Nuvio + IPTV",
        )
    }
}
