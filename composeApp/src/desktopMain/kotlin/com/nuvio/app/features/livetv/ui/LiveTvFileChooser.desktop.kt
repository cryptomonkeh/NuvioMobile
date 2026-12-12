// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.ui

import java.io.File
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

/**
 * The system-styled Swing file chooser the other desktop pickers use (see
 * DiscoverCatalogFilePicker). Blocks until the user answers; call it off the UI thread.
 * Null when they cancelled.
 */
internal fun chooseLiveTvFile(
    save: Boolean,
    title: String,
    filterName: String,
    extensions: List<String>,
    suggestedName: String? = null,
): File? {
    val holder = arrayOfNulls<File>(1)
    val run = Runnable {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.FILES_ONLY
            isMultiSelectionEnabled = false
            dialogTitle = title
            if (extensions.isNotEmpty()) {
                fileFilter = FileNameExtensionFilter(filterName, *extensions.toTypedArray())
            }
            suggestedName?.let { selectedFile = File(it) }
        }
        val result = if (save) chooser.showSaveDialog(null) else chooser.showOpenDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) holder[0] = chooser.selectedFile
    }
    if (SwingUtilities.isEventDispatchThread()) run.run() else SwingUtilities.invokeAndWait(run)
    return holder[0]
}
