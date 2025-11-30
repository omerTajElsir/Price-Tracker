package com.example.pricetracker.feature.stocklist.data.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PriceGeneratorTest {

    @Test
    fun `generated symbol is from the symbols list`() {
        val symbols = listOf("AAPL", "GOOG", "TSLA")
        val generator = PriceGenerator(
            symbols = symbols,
            random = Random(42)
        )

        repeat(100) {
            val dto = generator.next()
            assertTrue(
                "Symbol ${dto.symbol} should be in $symbols",
                dto.symbol in symbols
            )
        }
    }

    @Test
    fun `generated price stays within expected bounds`() {
        val priceRange = 100.0..200.0
        val deltaRange = -5.0..5.0
        val generator = PriceGenerator(
            symbols = listOf("TEST"),
            initialPriceRange = priceRange,
            deltaRange = deltaRange,
            random = Random(42)
        )

        // Generate multiple prices and verify they stay reasonable
        repeat(100) {
            val dto = generator.next()
            assertTrue(
                "Price ${dto.price} should be at least 1.0 (minimum)",
                dto.price >= 1.0
            )
        }
    }

    @Test
    fun `price never goes below minimum`() {
        val generator = PriceGenerator(
            symbols = listOf("TEST"),
            initialPriceRange = 1.0..2.0,
            deltaRange = -10.0..-9.0, // Large negative delta
            random = Random(42)
        )

        repeat(10) {
            val dto = generator.next()
            assertTrue(
                "Price ${dto.price} should be at least 1.0",
                dto.price >= 1.0
            )
        }
    }

    @Test
    fun `change is within delta range`() {
        val deltaRange = 4.0..6.0
        val generator = PriceGenerator(
            symbols = listOf("TEST"),
            initialPriceRange = 100.0..101.0,
            deltaRange = deltaRange,
            random = Random(42)
        )

        repeat(50) {
            val dto = generator.next()
            assertTrue(
                "Change ${dto.change} should be in range [4.0, 6.0]",
                dto.change >= 4.0 && dto.change <= 6.0
            )
        }
    }

    @Test
    fun `timestamp is set`() {
        val generator = PriceGenerator(
            symbols = listOf("TEST"),
            random = Random(42)
        )

        val before = System.currentTimeMillis()
        val dto = generator.next()
        val after = System.currentTimeMillis()

        assertTrue(
            "Timestamp ${dto.timestamp} should be between $before and $after",
            dto.timestamp in before..after
        )
    }

    @Test
    fun `seeded random produces deterministic results`() {
        val generator1 = PriceGenerator(
            symbols = listOf("A", "B", "C"),
            initialPriceRange = 100.0..200.0,
            deltaRange = -5.0..5.0,
            random = Random(12345)
        )
        val generator2 = PriceGenerator(
            symbols = listOf("A", "B", "C"),
            initialPriceRange = 100.0..200.0,
            deltaRange = -5.0..5.0,
            random = Random(12345)
        )

        repeat(10) {
            val dto1 = generator1.next()
            val dto2 = generator2.next()
            assertEquals(dto1.symbol, dto2.symbol)
            assertEquals(dto1.price, dto2.price, 0.001)
            assertEquals(dto1.change, dto2.change, 0.001)
        }
    }

    @Test
    fun `prices are rounded to 2 decimal places`() {
        val generator = PriceGenerator(
            symbols = listOf("TEST"),
            initialPriceRange = 100.0..200.0,
            deltaRange = -1.0..1.0,
            random = Random(42)
        )

        repeat(50) {
            val dto = generator.next()
            // Verify price is properly rounded by checking it equals its rounded form
            val rounded = kotlin.math.round(dto.price * 100) / 100.0
            assertEquals(
                "Price ${dto.price} should be rounded to 2 decimal places",
                rounded,
                dto.price,
                0.0001
            )
        }
    }

    @Test
    fun `uses default stock symbols when not provided`() {
        val generator = PriceGenerator(random = Random(42))

        val dto = generator.next()

        assertTrue(
            "Symbol ${dto.symbol} should be in default list",
            dto.symbol in PriceGenerator.STOCK_SYMBOLS
        )
    }
}

