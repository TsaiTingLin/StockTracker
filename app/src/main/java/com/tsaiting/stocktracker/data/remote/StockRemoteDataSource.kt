package com.tsaiting.stocktracker.data.remote

import com.tsaiting.stocktracker.data.remote.dto.DailyTradingDto
import com.tsaiting.stocktracker.data.remote.dto.MonthlyAverageDto
import com.tsaiting.stocktracker.data.remote.dto.ValuationDto

class StockRemoteDataSource(private val api: TwseApi) {
    // Stock card: Code, Name, OpeningPrice, HighestPrice, LowestPrice,
    // ClosingPrice, Change, TradeVolume, TradeValue and Transaction.
    suspend fun getDailyTrading(): List<DailyTradingDto> = api.getDailyTrading()

    // Get MonthlyAveragePrice and match stocks by Code. Check Date before merging.
    suspend fun getMonthlyAverages(): List<MonthlyAverageDto> = api.getMonthlyAverages()

    // Stock dialog: PEratio, DividendYield (%) and PBratio.
    suspend fun getValuations(): List<ValuationDto> = api.getValuations()
}
