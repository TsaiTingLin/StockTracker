package com.tsaiting.stocktracker.core.extensions

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun Date?.toFormattedString(
    pattern: String = "yyyy.MM.dd",
    defaultValue: String = "—",
): String {
    if (this == null) return defaultValue
    return SimpleDateFormat(pattern, Locale.TAIWAN).apply {
        timeZone = TimeZone.getTimeZone("GMT+08:00")
    }.format(this)
}
