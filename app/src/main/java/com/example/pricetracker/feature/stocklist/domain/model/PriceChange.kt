package com.example.pricetracker.feature.stocklist.domain.model

enum class PriceChange {
    Up,
    Down,
    None;

    companion object {
        fun fromDelta(delta: Double): PriceChange = when {
            delta > 0.0 -> Up
            delta < 0.0 -> Down
            else -> None
        }
    }
}

