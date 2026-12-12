package com.nuvio.app.features.watchstats

import com.nuvio.app.core.storage.DesktopStorage
import java.time.Instant
import java.time.ZoneId

internal actual object WatchStatsStorage : WatchStatsStore {
    private val store = DesktopStorage.store("nuvio_watch_stats")
    override fun keys(): Set<String> = store.keys()
    override fun load(key: String): String? = store.getString(key)
    override fun save(key: String, value: String) = store.putString(key, value)
    override fun remove(key: String) = store.putString(key, null)
}

internal actual fun watchStatsLocalDay(epochMs: Long): WatchStatsDay {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
    return WatchStatsDay(
        key = date.toString(),
        weekday = date.dayOfWeek.value,
        startMs = date.atStartOfDay(zone).toInstant().toEpochMilli(),
        nextStartMs = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(),
    )
}
