package com.nuvio.app.core.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

internal actual fun formatDateSkeleton(isoDate: String, localeTag: String, skeleton: String): String =
    runCatching {
        val locale = Locale.forLanguageTag(localeTag.ifBlank { Locale.getDefault().toLanguageTag() })
        DateTimeFormatter.ofLocalizedPattern(skeleton).withLocale(locale).format(LocalDate.parse(isoDate.take(10)))
    }.getOrDefault(isoDate)

/** ISO numbering: Monday = 1 ... Sunday = 7. */
internal actual fun firstDayOfWeek(): Int = WeekFields.of(Locale.getDefault()).firstDayOfWeek.value
