package com.tsaiting.stocktracker.data.repository

import com.tsaiting.stocktracker.core.extensions.toTradingDate
import com.tsaiting.stocktracker.data.remote.StockRemoteDataSource
import com.tsaiting.stocktracker.data.remote.dto.DailyTradingDto
import com.tsaiting.stocktracker.data.remote.dto.MonthlyAverageDto
import com.tsaiting.stocktracker.data.remote.dto.ValuationDto
import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockValuation
import com.tsaiting.stocktracker.domain.repository.StockRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class StockRepositoryImpl(
    private val remoteDataSource: StockRemoteDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : StockRepository {
    override suspend fun getStocks(): Result<List<Stock>> = runCatching {
        withContext(ioDispatcher) {
            val dailyTrading = async { remoteDataSource.getDailyTrading() }
            val monthlyAverages = async {
                try {
                    remoteDataSource.getMonthlyAverages()
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    emptyList()
                }
            }
            val tradingData = dailyTrading.await()
            val averageData = monthlyAverages.await()

            toStocks(tradingData, averageData)
        }
    }.onFailure {
        if (it is CancellationException) throw it
    }

    override suspend fun getValuation(code: String): Result<StockValuation?> = runCatching {
        withContext(ioDispatcher) {
            val valuations = remoteDataSource.getValuations()
            valuations.firstOrNull { it.code == code }?.let { toValuation(it) }
        }
    }.onFailure {
        if (it is CancellationException) throw it
    }

    private fun toStocks(
        dailyTrading: List<DailyTradingDto>,
        monthlyAverages: List<MonthlyAverageDto>,
    ): List<Stock> {
        val tradingDate = dailyTrading.firstOrNull()?.date
        val datesMatch = tradingDate.toTradingDate() != null &&
            tradingDate == monthlyAverages.firstOrNull()?.date
        val averagesByCode = if (datesMatch) {
            monthlyAverages.associateBy { it.code }
        } else {
            emptyMap()
        }

        return dailyTrading.mapNotNull { daily ->
            val code = daily.code?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val date = daily.date.toTradingDate()
            val average = averagesByCode[code]

            Stock(
                code = code,
                name = daily.name?.takeIf { it.isNotBlank() } ?: code,
                date = date,
                openingPrice = daily.openingPrice?.toDoubleOrNull(),
                highestPrice = daily.highestPrice?.toDoubleOrNull(),
                lowestPrice = daily.lowestPrice?.toDoubleOrNull(),
                closingPrice = daily.closingPrice?.toDoubleOrNull(),
                change = daily.change?.toDoubleOrNull(),
                monthlyAveragePrice = average?.monthlyAveragePrice?.toDoubleOrNull(),
                tradeVolume = daily.tradeVolume?.toLongOrNull(),
                tradeValue = daily.tradeValue?.toLongOrNull(),
                transaction = daily.transaction?.toLongOrNull(),
            )
        }
    }

    private fun toValuation(dto: ValuationDto): StockValuation? {
        val code = dto.code?.takeIf { it.isNotBlank() } ?: return null
        return StockValuation(
            code = code,
            name = dto.name?.takeIf { it.isNotBlank() } ?: code,
            date = dto.date.toTradingDate(),
            peRatio = dto.peRatio?.toDoubleOrNull(),
            dividendYield = dto.dividendYield?.toDoubleOrNull(),
            pbRatio = dto.pbRatio?.toDoubleOrNull(),
        )
    }
}
