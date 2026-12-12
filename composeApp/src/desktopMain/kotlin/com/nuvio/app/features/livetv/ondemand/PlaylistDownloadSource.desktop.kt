// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.ondemand

// Provider downloads need the folder picker, which desktop doesn't offer yet.
internal actual fun playlistPortalDownloadsSupported(): Boolean = false
