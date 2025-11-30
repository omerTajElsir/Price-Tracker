package com.example.pricetracker.feature.stocklist.domain.model

sealed interface ConnectionStatus {
    data object Disconnected : ConnectionStatus
    data object Connecting : ConnectionStatus
    data object Connected : ConnectionStatus
    data class Reconnecting(val attempt: Int) : ConnectionStatus
    data class Failed(val throwable: Throwable?) : ConnectionStatus
}

