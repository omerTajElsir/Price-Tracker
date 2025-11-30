package com.example.pricetracker.core.network

sealed interface WebSocketState {
    data object Disconnected : WebSocketState
    data object Connecting : WebSocketState
    data class Connected(val url: String) : WebSocketState
    data class Reconnecting(val attempt: Int, val delayMs: Long) : WebSocketState
    data class Failed(val throwable: Throwable?) : WebSocketState
}

