package com.example.pricetracker.feature.stocklist.presentation

sealed class StockListIntent {
    data object StartTracking : StockListIntent()
    data object StopTracking : StockListIntent()
    data object RetryConnection : StockListIntent()
}

