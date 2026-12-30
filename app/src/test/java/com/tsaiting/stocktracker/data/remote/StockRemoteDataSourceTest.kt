package com.tsaiting.stocktracker.data.remote

import com.tsaiting.stocktracker.data.remote.dto.DailyTradingDto
import com.tsaiting.stocktracker.data.remote.dto.MonthlyAverageDto
import com.tsaiting.stocktracker.data.remote.dto.ValuationDto
import io.mockk.MockKAnnotations
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.impl.annotations.MockK
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class StockRemoteDataSourceTest {
    @MockK
    private lateinit var api: TwseApi

    private lateinit var remoteDataSource: StockRemoteDataSource

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        remoteDataSource = StockRemoteDataSource(api)
    }

    @After
    fun tearDown() {
        clearMocks(api)
    }

    @Test
    fun getDailyTrading_success() = runTest {
        // Given
        val expected = listOf(
            DailyTradingDto(code = "0050", closingPrice = "90.80"),
        )
        coEvery { api.getDailyTrading() } returns expected

        // When
        val result = remoteDataSource.getDailyTrading()

        // Then
        assertEquals(expected, result)
        coVerify(exactly = 1) { api.getDailyTrading() }
        confirmVerified(api)
    }

    @Test
    fun getDailyTrading_failure() = runTest {
        // Given
        val expected = IOException("No connection")
        coEvery { api.getDailyTrading() } throws expected

        // When
        val result = runCatching { remoteDataSource.getDailyTrading() }

        // Then
        assertSame(expected, result.exceptionOrNull())
        coVerify(exactly = 1) { api.getDailyTrading() }
        confirmVerified(api)
    }

    @Test
    fun getMonthlyAverages_success() = runTest {
        // Given
        val expected = listOf(
            MonthlyAverageDto(code = "0050", monthlyAveragePrice = "91.20"),
        )
        coEvery { api.getMonthlyAverages() } returns expected

        // When
        val result = remoteDataSource.getMonthlyAverages()

        // Then
        assertEquals(expected, result)
        coVerify(exactly = 1) { api.getMonthlyAverages() }
        confirmVerified(api)
    }

    @Test
    fun getMonthlyAverages_failure() = runTest {
        // Given
        val expected = IOException("Read timeout")
        coEvery { api.getMonthlyAverages() } throws expected

        // When
        val result = runCatching { remoteDataSource.getMonthlyAverages() }

        // Then
        assertSame(expected, result.exceptionOrNull())
        coVerify(exactly = 1) { api.getMonthlyAverages() }
        confirmVerified(api)
    }

    @Test
    fun getValuations_success() = runTest {
        // Given
        val expected = listOf(
            ValuationDto(code = "2330", peRatio = "25.00", dividendYield = "2.00", pbRatio = "6.00"),
        )
        coEvery { api.getValuations() } returns expected

        // When
        val result = remoteDataSource.getValuations()

        // Then
        assertEquals(expected, result)
        coVerify(exactly = 1) { api.getValuations() }
        confirmVerified(api)
    }

    @Test
    fun getValuations_failure() = runTest {
        // Given
        val expected = HttpException(Response.error<Any>(503, "Service unavailable".toResponseBody()))
        coEvery { api.getValuations() } throws expected

        // When
        val result = runCatching { remoteDataSource.getValuations() }

        // Then
        assertSame(expected, result.exceptionOrNull())
        assertEquals(503, (result.exceptionOrNull() as HttpException).code())
        coVerify(exactly = 1) { api.getValuations() }
        confirmVerified(api)
    }
}
