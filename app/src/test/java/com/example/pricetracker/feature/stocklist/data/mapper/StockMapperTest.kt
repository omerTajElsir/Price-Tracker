package com.example.pricetracker.feature.stocklist.data.mapper

import com.example.pricetracker.feature.stocklist.data.model.StockPriceDto
import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import org.junit.Assert.assertEquals
import org.junit.Test

class StockMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = StockPriceDto(
            symbol = "AAPL",
            price = 150.25,
            change = 2.50,
            timestamp = 1234567890L
        )

        val stock = dto.toDomain()

        assertEquals("AAPL", stock.symbol)
        assertEquals(150.25, stock.price, 0.001)
        assertEquals(2.50, stock.change, 0.001)
        assertEquals(1234567890L, stock.lastUpdated)
    }

    @Test
    fun `toDomain computes priceChange as Up for positive change`() {
        val dto = StockPriceDto(
            symbol = "GOOG",
            price = 100.0,
            change = 5.0,
            timestamp = 0L
        )

        val stock = dto.toDomain()

        assertEquals(PriceChange.Up, stock.priceChange)
    }

    @Test
    fun `toDomain computes priceChange as Down for negative change`() {
        val dto = StockPriceDto(
            symbol = "TSLA",
            price = 200.0,
            change = -3.50,
            timestamp = 0L
        )

        val stock = dto.toDomain()

        assertEquals(PriceChange.Down, stock.priceChange)
    }

    @Test
    fun `toDomain computes priceChange as None for zero change`() {
        val dto = StockPriceDto(
            symbol = "MSFT",
            price = 300.0,
            change = 0.0,
            timestamp = 0L
        )

        val stock = dto.toDomain()

        assertEquals(PriceChange.None, stock.priceChange)
    }
}

