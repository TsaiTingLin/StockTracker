package com.tsaiting.stocktracker.ui.stock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockSortField
import com.tsaiting.stocktracker.domain.repository.StockRepository
import com.tsaiting.stocktracker.domain.usecase.GetSortedStocksUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StockViewModel(
    private val getSortedStocksUseCase: GetSortedStocksUseCase,
    private val stockRepository: StockRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(StockUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<StockUiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    private var loadJob: Job? = null
    private var valuationJob: Job? = null

    init {
        loadStocks()
    }

    fun loadStocks() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(dataState = DataState.Loading) }
            getSortedStocksUseCase()
                .catch { error ->
                    _uiState.update { it.copy(dataState = DataState.Error(error)) }
                }
                .collect { stocks ->
                    _uiState.update { it.copy(stocks = stocks, dataState = DataState.Success) }
                }
        }
    }

    fun changeSort(field: StockSortField) {
        getSortedStocksUseCase.changeSort(field)
    }

    fun loadValuation(stock: Stock) {
        valuationJob?.cancel()
        valuationJob = viewModelScope.launch {
            stockRepository.getValuation(stock.code).fold(
                onSuccess = { valuation ->
                    _uiEvents.emit(StockUiEvent.ValuationDialogVisible(stock, valuation))
                },
                onFailure = { _ ->
                    _uiEvents.emit(StockUiEvent.ValuationDialogVisible(stock, null))
                }
            )
        }
    }
}
