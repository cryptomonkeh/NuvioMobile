package com.nuvio.app.core.perf

/** The phone app has no performance telemetry; these are no-ops so the shared HTPC storage code compiles unchanged. */
internal object PerfTelemetry {
    const val enabled: Boolean = false
    fun recordStoreWrite(store: String, key: String, changed: Boolean) = Unit
    fun recordStoreFlush(store: String, bytes: Long, durationMs: Long) = Unit
    inline fun <T> timedHttp(tag: String, method: String, url: String, statusOf: (T) -> Int, block: () -> T): T = block()
}
