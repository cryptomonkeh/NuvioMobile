package com.nuvio.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.nuvio.app.features.settings.AppIconOption
import com.nuvio.app.features.settings.AppIconPlatform
import com.nuvio.app.features.settings.previewResource
import org.jetbrains.compose.resources.painterResource
import java.awt.Frame
import kotlinx.coroutines.delay

private const val PLACEMENT_SETTLE_MS = 200L

/** Windows entry point: opens the phone app's own App(), so the layout is the phone layout. */
fun main() = application {
    // A saved "full screen" has to be there when the window is created: switching later at start is ignored.
    val windowState = rememberWindowState(
        placement = if (DesktopWindowMode.fullscreen) WindowPlacement.Fullscreen else WindowPlacement.Floating,
        size = DpSize(1280.dp, 800.dp),
    )
    var windowedPlacement by remember { mutableStateOf(WindowPlacement.Floating) }
    // The icon picked in Settings > Appearance: shown in the title bar and on the taskbar.
    val icon = AppIconOption.entries.firstOrNull { it.key == AppIconPlatform.selectedKey } ?: AppIconOption.ORIGINAL
    Window(
        onCloseRequest = ::exitApplication,
        title = "Nuvio + IPTV",
        state = windowState,
        icon = painterResource(icon.previewResource),
        onPreviewKeyEvent = {
            val toggle = it.type == KeyEventType.KeyDown && it.key == Key.F11
            if (toggle) DesktopWindowMode.toggle()
            toggle
        },
        // Escape only leaves full screen when nothing inside the app wanted it first.
        onKeyEvent = {
            val leave = it.type == KeyEventType.KeyDown && it.key == Key.Escape && DesktopWindowMode.fullscreen
            if (leave) DesktopWindowMode.exit()
            leave
        },
    ) {
        LaunchedEffect(DesktopWindowMode.fullscreen) {
            val isFullscreen = windowState.placement == WindowPlacement.Fullscreen
            if (DesktopWindowMode.fullscreen && !isFullscreen) {
                val maximized = window.extendedState and Frame.MAXIMIZED_BOTH != 0
                windowedPlacement = if (maximized) WindowPlacement.Maximized else WindowPlacement.Floating
                if (maximized) {
                    // Windows ignores "full screen" on a maximized window: un-maximize it first.
                    window.extendedState = Frame.NORMAL
                    windowState.placement = WindowPlacement.Floating
                    delay(PLACEMENT_SETTLE_MS)
                }
                windowState.placement = WindowPlacement.Fullscreen
            } else if (!DesktopWindowMode.fullscreen && isFullscreen) {
                windowState.placement = WindowPlacement.Floating
                if (windowedPlacement == WindowPlacement.Maximized) {
                    delay(PLACEMENT_SETTLE_MS)
                    windowState.placement = WindowPlacement.Maximized
                }
            }
        }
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
