package com.tsaiting.stocktracker.ui.stock

sealed interface DataState {
    data object Idle : DataState

    data object Loading : DataState

    data object Success : DataState

    data class Error(val cause: Throwable) : DataState
}
