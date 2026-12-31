package com.tsaiting.stocktracker.domain.model

data class StockSort(
    val field: StockSortField = StockSortField.CODE,
    val direction: SortDirection = SortDirection.DESCENDING,
)
