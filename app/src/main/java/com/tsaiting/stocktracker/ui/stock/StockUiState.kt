package com.tsaiting.stocktracker.ui.stock

import com.tsaiting.stocktracker.domain.model.StockSort

data class StockUiState(
    val stocks: List<StockItemUiModel> = emptyList(),
    val dataState: DataState = DataState.Idle,
    val sort: StockSort = StockSort(),
    val scrollToTop: Boolean = false,
)
