package com.tsaiting.stocktracker.ui.stock

import com.tsaiting.stocktracker.domain.model.Stock
import kotlin.math.round

data class StockItemUiModel(
    val stock: Stock,
    val openingPriceTrend: PriceTrend,
    val closingPriceTrend: PriceTrend,
    val changeTrend: PriceTrend,
)

enum class PriceTrend {
    UP,
    DOWN,
    FLAT,
    UNKNOWN,
}

fun Stock.toStockItemUiModel(): StockItemUiModel {
    val previousClosingPrice = if (closingPrice != null && change != null) {
        round((closingPrice - change) * 100) / 100
    } else {
        null
    }
    return StockItemUiModel(
        stock = this,
        openingPriceTrend = openingPrice.trendComparedTo(previousClosingPrice),
        closingPriceTrend = closingPrice.trendComparedTo(monthlyAveragePrice),
        changeTrend = change.trendComparedTo(0.0),
    )
}

private fun Double?.trendComparedTo(reference: Double?): PriceTrend = when {
    this == null || reference == null -> PriceTrend.UNKNOWN
    this > reference -> PriceTrend.UP
    this < reference -> PriceTrend.DOWN
    else -> PriceTrend.FLAT
}
