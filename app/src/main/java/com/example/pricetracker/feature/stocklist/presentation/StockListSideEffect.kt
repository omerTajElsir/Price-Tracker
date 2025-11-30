package com.example.pricetracker.feature.stocklist.presentation

sealed interface StockListSideEffect {
    data class ShowMessage(val message: String) : StockListSideEffect
}

