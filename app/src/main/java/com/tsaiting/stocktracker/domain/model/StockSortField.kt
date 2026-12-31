package com.tsaiting.stocktracker.domain.model

enum class StockSortField(val selector: (Stock) -> Comparable<*>?) {
    CODE({ it.code });
}
