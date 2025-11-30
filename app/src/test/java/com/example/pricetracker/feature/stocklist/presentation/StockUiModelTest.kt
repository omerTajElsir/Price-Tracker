package com.example.pricetracker.feature.stocklist.presentation

import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import org.junit.Assert.assertEquals
import org.junit.Test

class StockUiModelTest {

    @Test
    fun `fromDomain formats price as US currency`() {
        val stock = Stock(
            symbol = "AAPL",
            price = 150.25,
            change = 0.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals("$150.25", uiModel.price)
    }

    @Test
    fun `fromDomain formats large price with comma separator`() {
        val stock = Stock(
            symbol = "BRK.A",
            price = 1234.56,
            change = 0.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals("$1,234.56", uiModel.price)
    }

    @Test
    fun `fromDomain formats positive change with two decimal places`() {
        val stock = Stock(
            symbol = "GOOG",
            price = 100.0,
            change = 5.5,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals("$5.50", uiModel.change)
    }

    @Test
    fun `fromDomain formats negative change with two decimal places`() {
        val stock = Stock(
            symbol = "TSLA",
            price = 200.0,
            change = -3.1,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals("-$3.10", uiModel.change)
    }

    @Test
    fun `fromDomain preserves symbol`() {
        val stock = Stock(
            symbol = "NVDA",
            price = 500.0,
            change = 0.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals("NVDA", uiModel.symbol)
    }

    @Test
    fun `fromDomain propagates priceChange Up`() {
        val stock = Stock(
            symbol = "META",
            price = 100.0,
            change = 10.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals(PriceChange.Up, uiModel.priceChange)
    }

    @Test
    fun `fromDomain propagates priceChange Down`() {
        val stock = Stock(
            symbol = "NFLX",
            price = 100.0,
            change = -10.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals(PriceChange.Down, uiModel.priceChange)
    }

    @Test
    fun `fromDomain propagates priceChange None`() {
        val stock = Stock(
            symbol = "AMZN",
            price = 100.0,
            change = 0.0,
            lastUpdated = 0L
        )

        val uiModel = StockUiModel.fromDomain(stock)

        assertEquals(PriceChange.None, uiModel.priceChange)
    }
}

