package com.example.pricetracker.feature.stocklist.data.repository

import com.example.pricetracker.core.network.WebSocketState
import com.example.pricetracker.core.util.Constants
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.core.util.Logger
import com.example.pricetracker.feature.stocklist.data.datasource.StockWebSocketDataSource
import com.example.pricetracker.feature.stocklist.data.mapper.toDomain
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import com.example.pricetracker.feature.stocklist.domain.repository.StockRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class StockRepositoryImpl(
    private val dataSource: StockWebSocketDataSource,
    private val dispatchers: CoroutineDispatchers = CoroutineDispatchers.Default
) : StockRepository {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)
    private val stocks = MutableStateFlow<List<Stock>>(emptyList())
    private val connection = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    private val cache = linkedMapOf<String, Stock>()
    private var connectionJob: Job? = null
    private var stockPricesJob: Job? = null
    private var lastSortedList: List<Stock> = emptyList()

    init {
        connectionJob = scope.launch {
            dataSource.connectionState
                .catch { e ->
                    Logger.e("Error in connection state flow", e)
                    connection.value = ConnectionStatus.Failed(e)
                }
                .collect { state ->
                    Logger.d("Connection state changed: $state")
                    connection.value = state.toConnectionStatus()
                }
        }
        stockPricesJob = scope.launch {
            dataSource.stockPrices
                .catch { e ->
                    Logger.e("Error in stock prices flow", e)
                }
                .collect { dto ->
                    val stock = dto.toDomain()
                    val previousStock = cache[stock.symbol]
                    cache[stock.symbol] = stock
                    
                    // Only sort if price changed significantly or if it's a new stock
                    val needsResort = previousStock == null || 
                        kotlin.math.abs(previousStock.price - stock.price) > Constants.StockPrice.PRICE_CHANGE_THRESHOLD
                    
                    if (needsResort || lastSortedList.size != cache.size) {
                        val sorted = cache.values.sortedByDescending { it.price }
                        lastSortedList = sorted
                        stocks.value = sorted
                        Logger.d("Updated stock list: ${sorted.size} stocks")
                    }
                }
        }
    }

    override fun observeStocks(): Flow<List<Stock>> = stocks.asStateFlow()

    override fun observeConnectionStatus(): StateFlow<ConnectionStatus> = connection.asStateFlow()

    override suspend fun startTracking() {
        // Restart observation jobs if they were cancelled
        if (connectionJob?.isActive != true) {
            connectionJob = scope.launch {
                dataSource.connectionState
                    .catch { e ->
                        Logger.e("Error in connection state flow", e)
                        connection.value = ConnectionStatus.Failed(e)
                    }
                    .collect { state ->
                        Logger.d("Connection state changed: $state")
                        connection.value = state.toConnectionStatus()
                    }
            }
        }
        if (stockPricesJob?.isActive != true) {
            stockPricesJob = scope.launch {
                dataSource.stockPrices
                    .catch { e ->
                        Logger.e("Error in stock prices flow", e)
                    }
                    .collect { dto ->
                        val stock = dto.toDomain()
                        val previousStock = cache[stock.symbol]
                        cache[stock.symbol] = stock
                        
                        // Only sort if price changed significantly or if it's a new stock
                        val needsResort = previousStock == null || 
                            kotlin.math.abs(previousStock.price - stock.price) > Constants.StockPrice.PRICE_CHANGE_THRESHOLD
                        
                        if (needsResort || lastSortedList.size != cache.size) {
                            val sorted = cache.values.sortedByDescending { it.price }
                            lastSortedList = sorted
                            stocks.value = sorted
                            Logger.d("Updated stock list: ${sorted.size} stocks")
                        }
                    }
            }
        }
        dataSource.start()
    }

    override suspend fun stopTracking() {
        connection.value = ConnectionStatus.Disconnected
        dataSource.stop()
        cache.clear()
        stocks.value = emptyList()
        connectionJob?.cancel()
        stockPricesJob?.cancel()
        // Don't cancel the scope so we can restart observations later
    }

    private fun WebSocketState.toConnectionStatus(): ConnectionStatus = when (this) {
        WebSocketState.Connecting -> ConnectionStatus.Connecting
        is WebSocketState.Connected -> ConnectionStatus.Connected
        is WebSocketState.Reconnecting -> ConnectionStatus.Reconnecting(attempt = attempt)
        is WebSocketState.Failed -> ConnectionStatus.Failed(throwable)
        WebSocketState.Disconnected -> ConnectionStatus.Disconnected
    }
}

