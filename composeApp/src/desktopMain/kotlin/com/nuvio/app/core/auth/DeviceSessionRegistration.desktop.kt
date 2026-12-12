// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.core.auth

import java.net.InetAddress

internal actual fun currentDeviceClientMetadata(): DeviceClientMetadata {
    val host = System.getenv("COMPUTERNAME")?.trim().orEmpty()
        .ifBlank { System.getenv("HOSTNAME")?.trim().orEmpty() }
        .ifBlank { runCatching { InetAddress.getLocalHost().hostName.trim() }.getOrDefault("") }
    val osName = System.getProperty("os.name").orEmpty().trim()
    val osVersion = System.getProperty("os.version").orEmpty().trim()
    return DeviceClientMetadata(
        deviceName = host.ifBlank { osName.ifBlank { "Desktop computer" } },
        platform = "$osName $osVersion".trim().ifBlank { "Desktop" },
    )
}
