package com.nuvio.app

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary

/**
 * Full screen the way browsers do it: take the title bar and border off the window and stretch it over its
 * monitor. The toolkit's own full-screen mode stretches the window but leaves the title bar on Windows.
 * Call on the UI thread.
 */
internal class BorderlessFullscreen(windowHandle: Long) {
    @Suppress("FunctionName")
    private interface User32 : StdCallLibrary {
        fun GetWindowLongPtrW(window: Pointer, index: Int): Long
        fun SetWindowLongPtrW(window: Pointer, index: Int, value: Long): Long
        fun GetWindowPlacement(window: Pointer, placement: Pointer): Boolean
        fun SetWindowPlacement(window: Pointer, placement: Pointer): Boolean
        fun SetWindowPos(window: Pointer, after: Pointer?, x: Int, y: Int, width: Int, height: Int, flags: Int): Boolean
        fun MonitorFromWindow(window: Pointer, flags: Int): Pointer
        fun GetMonitorInfoW(monitor: Pointer, info: Pointer): Boolean
    }

    private val user32 = Native.load("user32", User32::class.java)
    private val window = Pointer(windowHandle)
    private var savedStyle = 0L
    // WINDOWPLACEMENT (44 bytes) keeps the old position and whether the window was maximized.
    private val savedPlacement = Memory(PLACEMENT_BYTES).apply { setInt(0, PLACEMENT_BYTES.toInt()) }
    private var active = false

    fun set(fullscreen: Boolean) {
        if (fullscreen == active) return
        if (fullscreen) enter() else leave()
    }

    private fun enter() {
        // MONITORINFO: size, monitor rectangle, work rectangle, flags.
        val monitor = Memory(MONITOR_INFO_BYTES).apply { setInt(0, MONITOR_INFO_BYTES.toInt()) }
        if (!user32.GetMonitorInfoW(user32.MonitorFromWindow(window, NEAREST_MONITOR), monitor)) return
        if (!user32.GetWindowPlacement(window, savedPlacement)) return
        savedStyle = user32.GetWindowLongPtrW(window, STYLE_INDEX)
        user32.SetWindowLongPtrW(window, STYLE_INDEX, savedStyle and (CAPTION or THICK_FRAME or MAXIMIZED).inv())
        val left = monitor.getInt(4)
        val top = monitor.getInt(8)
        user32.SetWindowPos(
            window, null, left, top, monitor.getInt(12) - left, monitor.getInt(16) - top,
            FRAME_CHANGED or NO_OWNER_Z_ORDER,
        )
        active = true
    }

    private fun leave() {
        user32.SetWindowLongPtrW(window, STYLE_INDEX, savedStyle)
        user32.SetWindowPlacement(window, savedPlacement)
        user32.SetWindowPos(window, null, 0, 0, 0, 0, FRAME_CHANGED or NO_MOVE or NO_SIZE or NO_Z_ORDER)
        active = false
    }

    private companion object {
        const val PLACEMENT_BYTES = 44L
        const val MONITOR_INFO_BYTES = 40L
        const val NEAREST_MONITOR = 2
        const val STYLE_INDEX = -16
        const val CAPTION = 0x00C00000L
        const val THICK_FRAME = 0x00040000L
        const val MAXIMIZED = 0x01000000L
        const val NO_SIZE = 0x0001
        const val NO_MOVE = 0x0002
        const val NO_Z_ORDER = 0x0004
        const val FRAME_CHANGED = 0x0020
        const val NO_OWNER_Z_ORDER = 0x0200
    }
}
