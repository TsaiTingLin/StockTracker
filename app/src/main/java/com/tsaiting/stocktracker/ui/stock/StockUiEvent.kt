package com.tsaiting.stocktracker.ui.stock

import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockValuation

sealed interface StockUiEvent {
    data object SortBottomSheetVisible : StockUiEvent

    data class ValuationDialogVisible(val stock: Stock, val valuation: StockValuation?) : StockUiEvent
}
