package com.example.pricetracker.feature.stocklist.data.util

import com.example.pricetracker.feature.stocklist.data.model.StockPriceDto
import kotlin.math.roundToInt
import kotlin.random.Random

class PriceGenerator(
    private val symbols: List<String> = STOCK_SYMBOLS,
    private val initialPriceRange: ClosedRange<Double> = 100.0..500.0,
    private val deltaRange: ClosedRange<Double> = -5.0..5.0,
    private val random: Random = Random(System.currentTimeMillis())
) {

    private val prices = symbols
        .associateWith { initialPriceRange.random(random).rounded() }
        .toMutableMap()

    fun next(): StockPriceDto {
        val symbol = symbols[random.nextInt(symbols.size)]
        val current = prices.getValue(symbol)
        val delta = deltaRange.random(random).rounded()
        val nextPrice = (current + delta).coerceAtLeast(MIN_PRICE).rounded()
        prices[symbol] = nextPrice
        return StockPriceDto(
            symbol = symbol,
            price = nextPrice,
            change = delta,
            timestamp = System.currentTimeMillis()
        )
    }

    private fun ClosedRange<Double>.random(random: Random): Double {
        return random.nextDouble(start, endInclusive)
    }

    private fun Double.rounded(): Double {
        return (this * 100).roundToInt() / 100.0
    }

    companion object {
        private const val MIN_PRICE = 1.0
        val STOCK_SYMBOLS = listOf(
            "AAPL", "GOOG", "TSLA", "AMZN", "MSFT",
            "NVDA", "META", "NFLX", "ORCL", "CSCO",
            "INTC", "AMD", "QCOM", "TXN", "AVGO",
            "ADBE", "CRM", "NOW", "SNOW", "SQ",
            "PYPL", "SHOP", "COIN", "UBER", "ABNB"
        )
    }
}

