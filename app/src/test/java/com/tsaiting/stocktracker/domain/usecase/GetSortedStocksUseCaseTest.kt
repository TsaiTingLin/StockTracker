package com.tsaiting.stocktracker.domain.usecase

import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockSortField
import com.tsaiting.stocktracker.domain.repository.StockRepository
import io.mockk.MockKAnnotations
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetSortedStocksUseCaseTest {
    @MockK
    private lateinit var repository: StockRepository

    private lateinit var useCase: GetSortedStocksUseCase
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetSortedStocksUseCase(repository, dispatcher)
    }

    @After
    fun tearDown() {
        clearMocks(repository)
    }

    @Test
    fun invoke_descending() = runTest(dispatcher) {
        coEvery { repository.getStocks() } returns Result.success(
            listOf(stock("0050"), stock("2330"), stock("00400A")),
        )

        val result = useCase().first()

        assertEquals(listOf("2330", "0050", "00400A"), result.map { it.code })
        coVerify(exactly = 1) { repository.getStocks() }
    }

    @Test
    fun invoke_ascending() = runTest(dispatcher) {
        coEvery { repository.getStocks() } returns Result.success(
            listOf(stock("0050"), stock("2330"), stock("00400A")),
        )

        useCase.changeSort(StockSortField.CODE)
        val result = useCase().first()

        assertEquals(listOf("00400A", "0050", "2330"), result.map { it.code })
        coVerify(exactly = 1) { repository.getStocks() }
    }

    private fun stock(code: String) = Stock(
        code = code,
        name = code,
        date = null,
        openingPrice = null,
        highestPrice = null,
        lowestPrice = null,
        closingPrice = null,
        change = null,
        monthlyAveragePrice = null,
        tradeVolume = null,
        tradeValue = null,
        transaction = null,
    )
}
