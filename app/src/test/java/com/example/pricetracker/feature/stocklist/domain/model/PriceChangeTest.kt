package com.example.pricetracker.feature.stocklist.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceChangeTest {

    @Test
    fun `fromDelta returns Up for positive delta`() {
        assertEquals(PriceChange.Up, PriceChange.fromDelta(0.01))
        assertEquals(PriceChange.Up, PriceChange.fromDelta(1.0))
        assertEquals(PriceChange.Up, PriceChange.fromDelta(100.0))
        assertEquals(PriceChange.Up, PriceChange.fromDelta(Double.MIN_VALUE))
    }

    @Test
    fun `fromDelta returns Down for negative delta`() {
        assertEquals(PriceChange.Down, PriceChange.fromDelta(-0.01))
        assertEquals(PriceChange.Down, PriceChange.fromDelta(-1.0))
        assertEquals(PriceChange.Down, PriceChange.fromDelta(-100.0))
        assertEquals(PriceChange.Down, PriceChange.fromDelta(-Double.MIN_VALUE))
    }

    @Test
    fun `fromDelta returns None for zero delta`() {
        assertEquals(PriceChange.None, PriceChange.fromDelta(0.0))
        assertEquals(PriceChange.None, PriceChange.fromDelta(-0.0))
    }
}

