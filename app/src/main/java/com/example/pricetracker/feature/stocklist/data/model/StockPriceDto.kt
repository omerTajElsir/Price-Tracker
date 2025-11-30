package com.example.pricetracker.feature.stocklist.data.model

data class StockPriceDto(
    val symbol: String,
    val price: Double,
    val change: Double,
    val timestamp: Long
)

