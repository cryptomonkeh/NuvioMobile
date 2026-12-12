// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.downloads

import androidx.compose.runtime.Composable

// Provider downloads into a chosen folder use Android's document tree; not offered on desktop yet.
@Composable
internal actual fun rememberPlaylistDownloadFolderPicker(
    profileId: Int,
    onResult: (DownloadFolder?) -> Unit,
): PlaylistDownloadFolderPicker? = null
