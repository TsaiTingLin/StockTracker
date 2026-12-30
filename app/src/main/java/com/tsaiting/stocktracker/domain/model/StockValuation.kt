package com.tsaiting.stocktracker.domain.model

import java.util.Date

data class StockValuation(
    val code: String,
    val name: String,
    val date: Date?,
    val peRatio: Double?,
    val dividendYield: Double?,
    val pbRatio: Double?,
)
