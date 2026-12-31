package com.tsaiting.stocktracker.core.extensions

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun String?.toTradingDate(): Date? {
    if (this == null || length != 7 || any { it !in '0'..'9' }) return null
    val year = take(3).toIntOrNull()?.takeIf { it > 0 } ?: return null
    val value = "${year + 1911}${drop(3)}"
    val formatter = SimpleDateFormat("yyyyMMdd", Locale.TAIWAN).apply {
        timeZone = TimeZone.getTimeZone("GMT+08:00")
        isLenient = false
    }
    return try {
        formatter.parse(value)
    } catch (_: ParseException) {
        null
    }
}
