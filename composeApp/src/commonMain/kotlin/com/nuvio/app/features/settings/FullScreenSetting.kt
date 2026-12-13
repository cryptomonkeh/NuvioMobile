package com.nuvio.app.features.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The "Full screen" switch. Only a platform with a resizable window turns it on (desktop does, in Main). */
internal object FullScreenSetting {
    var supported = false
        private set
    var enabled by mutableStateOf(false)
        private set
    private var save: (Boolean) -> Unit = {}

    fun attach(initial: Boolean, save: (Boolean) -> Unit) {
        supported = true
        enabled = initial
        this.save = save
    }

    /** Changes the window without changing what it does next time it opens. */
    fun setForNow(value: Boolean) {
        enabled = value
    }

    fun set(value: Boolean) {
        enabled = value
        save(value)
    }
}
