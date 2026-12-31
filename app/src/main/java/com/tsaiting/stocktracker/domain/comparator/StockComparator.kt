package com.tsaiting.stocktracker.domain.comparator

import com.tsaiting.stocktracker.domain.model.SortDirection
import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockSort

class StockComparator(sort: StockSort) : Comparator<Stock> {
    private val comparator = when (sort.direction) {
        SortDirection.ASCENDING -> compareBy(sort.field.selector)
        SortDirection.DESCENDING -> compareByDescending(sort.field.selector)
    }

    override fun compare(first: Stock, second: Stock): Int = comparator.compare(first, second)
}
