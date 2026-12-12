package com.nuvio.app.features.player.mpv

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import java.io.File

/** The slice of libmpv's client and render APIs (client.h, render.h) the desktop player uses. */
internal interface LibMpv : Library {
    fun mpv_create(): Pointer?
    fun mpv_initialize(ctx: Pointer): Int
    fun mpv_terminate_destroy(ctx: Pointer)
    fun mpv_set_option_string(ctx: Pointer, name: String, data: String): Int
    fun mpv_set_property_string(ctx: Pointer, name: String, data: String): Int
    fun mpv_get_property_string(ctx: Pointer, name: String): Pointer?
    fun mpv_free(data: Pointer)
    fun mpv_command(ctx: Pointer, args: Array<String?>): Int
    fun mpv_wait_event(ctx: Pointer, timeout: Double): Pointer?
    fun mpv_error_string(error: Int): String

    fun mpv_render_context_create(res: com.sun.jna.ptr.PointerByReference, mpv: Pointer, params: Pointer): Int
    fun mpv_render_context_update(ctx: Pointer): Long
    fun mpv_render_context_render(ctx: Pointer, params: Pointer): Int
    fun mpv_render_context_free(ctx: Pointer)

    companion object {
        const val EVENT_END_FILE = 7
        const val EVENT_FILE_LOADED = 8
        const val END_FILE_REASON_ERROR = 4

        const val RENDER_PARAM_API_TYPE = 1
        const val RENDER_PARAM_SW_SIZE = 17
        const val RENDER_PARAM_SW_FORMAT = 18
        const val RENDER_PARAM_SW_STRIDE = 19
        const val RENDER_PARAM_SW_POINTER = 20
        const val RENDER_UPDATE_FRAME = 1L

        /** The installed app carries libmpv in its resources folder; NUVIO_LIBMPV_DIR overrides it. */
        private fun libraryFile(): File? = listOfNotNull(
            System.getenv("NUVIO_LIBMPV_DIR"),
            System.getProperty("compose.application.resources.dir"),
        ).map { File(it, "libmpv-2.dll") }.firstOrNull { it.isFile }

        val instance: LibMpv? by lazy {
            runCatching {
                val file = libraryFile() ?: return@runCatching null
                Native.load(file.absolutePath, LibMpv::class.java, mapOf(Library.OPTION_STRING_ENCODING to "UTF-8"))
            }.getOrNull()
        }
    }
}

/** `mpv_render_param` { int type; void *data; } */
@Structure.FieldOrder("type", "data")
internal open class MpvRenderParam : Structure() {
    @JvmField var type: Int = 0
    @JvmField var data: Pointer? = null
}

/** A contiguous, zero-terminated `mpv_render_param` array. */
internal fun renderParams(vararg params: Pair<Int, Pointer>): Pointer {
    @Suppress("UNCHECKED_CAST")
    val array = MpvRenderParam().toArray(params.size + 1) as Array<MpvRenderParam>
    params.forEachIndexed { i, (type, data) ->
        array[i].type = type
        array[i].data = data
    }
    array.forEach { it.write() }
    return array[0].pointer
}
