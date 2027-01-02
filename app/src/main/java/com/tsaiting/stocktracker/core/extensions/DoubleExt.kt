package com.tsaiting.stocktracker.core.extensions

import java.text.NumberFormat
import java.util.Locale

fun Double?.toFormattedString(
    decimalPlaces: Int = 2,
    defaultValue: String = "—",
    showPositiveSign: Boolean = false,
): String {
    if (this == null) return defaultValue
    val formatted = NumberFormat.getNumberInstance(Locale.TAIWAN).apply {
        minimumFractionDigits = decimalPlaces
        maximumFractionDigits = decimalPlaces
    }.format(this)
    return if (showPositiveSign && this > 0) "+$formatted" else formatted
}
