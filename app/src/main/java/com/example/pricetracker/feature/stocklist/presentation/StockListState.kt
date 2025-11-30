package com.example.pricetracker.feature.stocklist.presentation

import androidx.compose.runtime.Stable
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus

@Stable
data class StockListState(
    val stocks: List<StockUiModel> = emptyList(),
    val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
    val isTracking: Boolean = false,
    val lastUpdated: Long? = null
)

