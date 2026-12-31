package com.tsaiting.stocktracker.ui.stock

import com.tsaiting.stocktracker.domain.model.Stock

data class StockUiState(
    val stocks: List<Stock> = emptyList(),
    val dataState: DataState = DataState.Idle,
)
