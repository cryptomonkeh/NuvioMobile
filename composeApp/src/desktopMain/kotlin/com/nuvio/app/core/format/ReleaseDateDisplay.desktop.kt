package com.nuvio.app.core.format

internal actual fun formatCalendarDate(
    isoDate: String,
    localeTag: String,
    includeYear: Boolean,
    abbreviatedMonth: Boolean,
): String = formatDateSkeleton(isoDate, localeTag, calendarDateSkeleton(includeYear, abbreviatedMonth))
