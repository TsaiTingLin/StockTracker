package com.tsaiting.stocktracker.data.remote

import com.tsaiting.stocktracker.data.remote.dto.DailyTradingDto
import com.tsaiting.stocktracker.data.remote.dto.MonthlyAverageDto
import com.tsaiting.stocktracker.data.remote.dto.ValuationDto
import retrofit2.http.GET

interface TwseApi {
    @GET("exchangeReport/STOCK_DAY_ALL")
    suspend fun getDailyTrading(): List<DailyTradingDto>

    @GET("exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getMonthlyAverages(): List<MonthlyAverageDto>

    @GET("exchangeReport/BWIBBU_ALL")
    suspend fun getValuations(): List<ValuationDto>
}
