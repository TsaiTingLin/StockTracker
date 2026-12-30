package com.tsaiting.stocktracker.domain.model

import java.util.Date

data class Stock(
    val code: String,
    val name: String,
    val date: Date?,
    val openingPrice: Double?,
    val highestPrice: Double?,
    val lowestPrice: Double?,
    val closingPrice: Double?,
    val change: Double?,
    val monthlyAveragePrice: Double?,
    val tradeVolume: Long?,
    val tradeValue: Long?,
    val transaction: Long?,
)
