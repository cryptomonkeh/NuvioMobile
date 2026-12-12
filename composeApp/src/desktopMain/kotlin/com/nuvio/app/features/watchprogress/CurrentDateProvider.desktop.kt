package com.nuvio.app.features.watchprogress

import java.time.LocalDate
import java.time.ZoneId

actual object CurrentDateProvider {
    actual fun todayIsoDate(): String = LocalDate.now().toString()

    // atStartOfDay(zone) rather than atStartOfDay().atZone(zone): on a spring-forward date the
    // former returns the first instant that actually exists.
    actual fun localStartOfDayEpochMs(isoDate: String): Long? = runCatching {
        LocalDate.parse(isoDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrNull()
}
