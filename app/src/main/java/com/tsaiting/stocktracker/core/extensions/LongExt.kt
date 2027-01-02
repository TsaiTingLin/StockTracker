package com.tsaiting.stocktracker.core.extensions

import java.text.NumberFormat
import java.util.Locale

fun Long?.toFormattedString(defaultValue: String = "—"): String {
    if (this == null) return defaultValue
    return NumberFormat.getIntegerInstance(Locale.TAIWAN).format(this)
}
