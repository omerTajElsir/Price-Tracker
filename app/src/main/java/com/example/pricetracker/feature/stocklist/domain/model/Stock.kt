package com.example.pricetracker.feature.stocklist.domain.model

data class Stock(
    val symbol: String,
    val price: Double,
    val change: Double,
    val lastUpdated: Long
) {
    val priceChange: PriceChange = PriceChange.fromDelta(change)
}

