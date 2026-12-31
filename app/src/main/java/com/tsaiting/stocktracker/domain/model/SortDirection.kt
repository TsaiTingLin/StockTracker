package com.tsaiting.stocktracker.domain.model

enum class SortDirection {
    ASCENDING,
    DESCENDING;

    fun next(): SortDirection = when (this) {
        ASCENDING -> DESCENDING
        DESCENDING -> ASCENDING
    }
}
