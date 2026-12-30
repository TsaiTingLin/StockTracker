package com.tsaiting.stocktracker.domain.repository

import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockValuation

interface StockRepository {
    suspend fun getStocks(): Result<List<Stock>>

    suspend fun getValuation(code: String): Result<StockValuation?>
}
