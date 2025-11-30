package com.example.pricetracker.feature.stocklist.domain.usecase

import com.example.pricetracker.feature.stocklist.domain.repository.StockRepository
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import kotlinx.coroutines.flow.Flow

class ObserveStocksUseCase(
    private val repository: StockRepository
) {
    operator fun invoke(): Flow<List<Stock>> = repository.observeStocks()
}

