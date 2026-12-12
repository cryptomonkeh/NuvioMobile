package com.nuvio.app

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/** Windows entry point: opens the phone app's own App(), so the layout is the phone layout. */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Nuvio + IPTV",
        state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
    ) {
        App()
    }
}

/** Ends the process shortly after the caller returns (used when switching accounts or storage mode). */
internal fun exitSoon() {
    Thread {
        Thread.sleep(250)
        kotlin.system.exitProcess(0)
    }.apply { isDaemon = false }.start()
}

/** Relaunching through a helper script isn't wired in this build: callers fall back to exitSoon(). */
internal fun relaunchAfterExit(scriptName: String): Boolean = false
