package com.example.pricetracker.feature.stocklist.data.datasource

import com.example.pricetracker.core.network.WebSocketClient
import com.example.pricetracker.core.network.WebSocketState
import com.example.pricetracker.core.util.Constants
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.core.util.Logger
import com.example.pricetracker.feature.stocklist.data.model.StockMessageDto
import com.example.pricetracker.feature.stocklist.data.model.StockPriceDto
import com.example.pricetracker.feature.stocklist.data.util.PriceGenerator
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

class StockWebSocketDataSource(
    private val webSocketClient: WebSocketClient,
    private val gson: Gson,
    private val dispatchers: CoroutineDispatchers = CoroutineDispatchers.Default,
    private val priceGenerator: PriceGenerator = PriceGenerator()
) {

    val connectionState: StateFlow<WebSocketState> = webSocketClient.connectionState

    val stockPrices: Flow<StockPriceDto> = webSocketClient.messages
        .mapNotNull { decodeMessage(it)?.data }

    private var scopeJob = SupervisorJob()
    private var scope = CoroutineScope(scopeJob + dispatchers.default)
    private var generatorJob: Job? = null

    suspend fun start() = withContext(dispatchers.io) {
        Logger.i("Starting stock price tracking")
        // Recreate scope if it was cancelled
        if (scopeJob.isActive.not()) {
            scopeJob = SupervisorJob()
            scope = CoroutineScope(scopeJob + dispatchers.default)
        }
        webSocketClient.start()
        startGenerator()
    }

    suspend fun stop() = withContext(dispatchers.io) {
        Logger.i("Stopping stock price tracking")
        stopGenerator()
        webSocketClient.stop()
        // Cancel the scope job for cleanup - it will be recreated in start() if needed
        scopeJob.cancel()
    }

    private fun startGenerator() {
        if (generatorJob?.isActive == true) return
        generatorJob = scope.launch {
            while (isActive) {
                val priceDto = priceGenerator.next()
                val message = StockMessageDto(type = Constants.StockPrice.PRICE_UPDATE_TYPE, data = priceDto)
                val payload = gson.toJson(message)
                webSocketClient.send(payload)
                delay(Constants.StockPrice.UPDATE_INTERVAL_MS)
            }
        }
    }

    private fun stopGenerator() {
        generatorJob?.cancel()
        generatorJob = null
    }

    private fun decodeMessage(message: String): StockMessageDto? {
        return runCatching { 
            gson.fromJson(message, StockMessageDto::class.java) 
        }.onFailure { e ->
            Logger.w("Failed to decode WebSocket message: $message", e)
        }.getOrNull()
    }
}

