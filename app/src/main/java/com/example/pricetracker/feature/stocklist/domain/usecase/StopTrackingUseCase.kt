package com.example.pricetracker.feature.stocklist.domain.usecase

import com.example.pricetracker.feature.stocklist.domain.repository.StockRepository

class StopTrackingUseCase(
    private val repository: StockRepository
) {
    suspend operator fun invoke() = repository.stopTracking()
}

