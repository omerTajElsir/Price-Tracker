package com.example.pricetracker.feature.stocklist.domain.usecase

import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.repository.StockRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveConnectionUseCase(
    private val repository: StockRepository
) {
    operator fun invoke(): StateFlow<ConnectionStatus> = repository.observeConnectionStatus()
}

