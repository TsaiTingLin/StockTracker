package com.tsaiting.stocktracker.data.repository

import com.tsaiting.stocktracker.data.remote.StockRemoteDataSource
import com.tsaiting.stocktracker.data.remote.dto.DailyTradingDto
import com.tsaiting.stocktracker.data.remote.dto.MonthlyAverageDto
import com.tsaiting.stocktracker.data.remote.dto.ValuationDto
import io.mockk.MockKAnnotations
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class StockRepositoryImplTest {
    @MockK
    private lateinit var remoteDataSource: StockRemoteDataSource

    private lateinit var repository: StockRepositoryImpl
    private val ioDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        repository = StockRepositoryImpl(remoteDataSource, ioDispatcher)
    }

    @After
    fun tearDown() {
        clearMocks(remoteDataSource)
    }

    @Test
    fun getStocks_success() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getDailyTrading() } returns listOf(
            DailyTradingDto(code = "0050", name = "ETF", date = "1151229", closingPrice = "90.80", tradeVolume = "1000"),
            DailyTradingDto(code = "2330", name = "TSMC", date = "1151229", change = "-2.50"),
            DailyTradingDto(code = "1101", date = "1151229"),
        )
        coEvery { remoteDataSource.getMonthlyAverages() } returns listOf(
            MonthlyAverageDto(code = "2330", date = "1151229", monthlyAveragePrice = "900.50"),
            MonthlyAverageDto(code = "0050", date = "1151229", closingPrice = "999", monthlyAveragePrice = "91.20"),
        )

        val result = repository.getStocks().getOrThrow()

        assertEquals(listOf("0050", "2330", "1101"), result.map { it.code })
        assertEquals(90.8, result[0].closingPrice)
        assertEquals(91.2, result[0].monthlyAveragePrice)
        assertEquals(1000L, result[0].tradeVolume)
        assertEquals(900.5, result[1].monthlyAveragePrice)
        assertEquals(-2.5, result[1].change)
        assertNull(result[2].monthlyAveragePrice)
        coVerify(exactly = 1) { remoteDataSource.getDailyTrading() }
        coVerify(exactly = 1) { remoteDataSource.getMonthlyAverages() }
        confirmVerified(remoteDataSource)
    }

    @Test
    fun getStocks_blankValues() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getDailyTrading() } returns listOf(
            DailyTradingDto(code = null),
            DailyTradingDto(code = " "),
            DailyTradingDto(
                code = "0050", date = "1151229", closingPrice = "", change = "0", tradeVolume = "",
            ),
        )
        coEvery { remoteDataSource.getMonthlyAverages() } returns emptyList()

        val result = repository.getStocks().getOrThrow().single()

        assertEquals("0050", result.code)
        assertNull(result.closingPrice)
        assertEquals(0.0, result.change)
        assertNull(result.tradeVolume)
    }

    @Test
    fun getStocks_differentDates() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getDailyTrading() } returns listOf(
            DailyTradingDto(code = "0050", date = "1151229"),
            DailyTradingDto(code = "2330", date = "1151229"),
        )
        coEvery { remoteDataSource.getMonthlyAverages() } returns listOf(
            MonthlyAverageDto(code = "0050", date = "1151228", monthlyAveragePrice = "90"),
            MonthlyAverageDto(code = "2330", date = "1151228", monthlyAveragePrice = "900"),
        )

        val result = repository.getStocks().getOrThrow()

        assertEquals(2, result.size)
        assertTrue(result.all { it.monthlyAveragePrice == null })
    }

    @Test
    fun getStocks_empty() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getDailyTrading() } returns emptyList()
        coEvery { remoteDataSource.getMonthlyAverages() } returns emptyList()

        val result = repository.getStocks().getOrThrow()

        assertTrue(result.isEmpty())
    }

    @Test
    fun getStocks_failure() = runTest(ioDispatcher) {
        val expected = IOException("No connection")
        coEvery { remoteDataSource.getDailyTrading() } throws expected
        coEvery { remoteDataSource.getMonthlyAverages() } returns emptyList()

        val result = repository.getStocks()

        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(expected.message, result.exceptionOrNull()?.message)
    }

    @Test
    fun getStocks_monthlyAveragesFailure() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getDailyTrading() } returns listOf(
            DailyTradingDto(code = "0050", date = "1151229", closingPrice = "90.80"),
        )
        coEvery { remoteDataSource.getMonthlyAverages() } throws IOException("Read timeout")

        val result = repository.getStocks().getOrThrow().single()

        assertEquals("0050", result.code)
        assertEquals(90.8, result.closingPrice)
        assertNull(result.monthlyAveragePrice)
        coVerify(exactly = 1) { remoteDataSource.getDailyTrading() }
        coVerify(exactly = 1) { remoteDataSource.getMonthlyAverages() }
        confirmVerified(remoteDataSource)
    }

    @Test
    fun getValuation_success() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getValuations() } returns listOf(
            ValuationDto(code = "1101", date = "1151229", peRatio = "10"),
            ValuationDto(code = "2330", date = "1151229", peRatio = "25.00", dividendYield = "2.50", pbRatio = "--"),
        )

        val result = repository.getValuation("2330").getOrThrow()!!

        assertEquals("2330", result.code)
        assertEquals(25.0, result.peRatio)
        assertEquals(2.5, result.dividendYield)
        assertNull(result.pbRatio)
        coVerify(exactly = 1) { remoteDataSource.getValuations() }
        confirmVerified(remoteDataSource)
    }

    @Test
    fun getValuation_missing() = runTest(ioDispatcher) {
        coEvery { remoteDataSource.getValuations() } returns listOf(ValuationDto(code = "1101"))

        val result = repository.getValuation("0050")

        assertTrue(result.isSuccess)
        assertNull(result.getOrThrow())
    }

    @Test
    fun getValuation_failure() = runTest(ioDispatcher) {
        val expected = IOException("No connection")
        coEvery { remoteDataSource.getValuations() } throws expected

        val result = repository.getValuation("2330")

        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(expected.message, result.exceptionOrNull()?.message)
    }
}
