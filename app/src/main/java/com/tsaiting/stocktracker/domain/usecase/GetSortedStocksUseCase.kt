package com.tsaiting.stocktracker.domain.usecase

import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.comparator.StockComparator
import com.tsaiting.stocktracker.domain.model.StockSort
import com.tsaiting.stocktracker.domain.model.StockSortField
import com.tsaiting.stocktracker.domain.repository.StockRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update

class GetSortedStocksUseCase(
    private val repository: StockRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val sort = MutableStateFlow(StockSort())

    operator fun invoke(): Flow<List<Stock>> {
        val stockFlow = flow { emit(repository.getStocks().getOrThrow()) }

        return combine(stockFlow, sort) { stocks, currentSort ->
            stocks.sortedWith(StockComparator(currentSort))
        }.flowOn(dispatcher)
    }

    fun changeSort(field: StockSortField) {
        sort.update { current ->
            if (current.field == field) {
                current.copy(direction = current.direction.next())
            } else {
                StockSort(field = field)
            }
        }
    }

    fun changeSort(sort: StockSort) {
        this.sort.value = sort
    }
}
