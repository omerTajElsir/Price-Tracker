package com.example.pricetracker.feature.stocklist.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.model.Stock

interface StockRepository {
    fun observeStocks(): Flow<List<Stock>>
    fun observeConnectionStatus(): StateFlow<ConnectionStatus>
    suspend fun startTracking()
    suspend fun stopTracking()
}

