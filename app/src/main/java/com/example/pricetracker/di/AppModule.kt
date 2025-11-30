package com.example.pricetracker.di

import com.example.pricetracker.core.network.WebSocketClient
import com.example.pricetracker.core.util.Constants
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.feature.stocklist.data.datasource.StockWebSocketDataSource
import com.example.pricetracker.feature.stocklist.data.repository.StockRepositoryImpl
import com.example.pricetracker.feature.stocklist.domain.repository.StockRepository
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveConnectionUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveStocksUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StartTrackingUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StopTrackingUseCase
import com.google.gson.Gson
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object AppModule {
    val dispatchers: CoroutineDispatchers by lazy { CoroutineDispatchers.Default }
    
    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(Constants.Network.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.Network.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.Network.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .connectionPool(
                ConnectionPool(
                    maxIdleConnections = Constants.Network.MAX_IDLE_CONNECTIONS,
                    keepAliveDuration = Constants.Network.KEEP_ALIVE_DURATION_MINUTES,
                    timeUnit = TimeUnit.MINUTES
                )
            )
            .retryOnConnectionFailure(true)
            .build()
    }
    
    val gson: Gson by lazy { Gson() }

    val webSocketClient: WebSocketClient by lazy {
        WebSocketClient(
            okHttpClient = okHttpClient,
            dispatchers = dispatchers
        )
    }

    val stockWebSocketDataSource: StockWebSocketDataSource by lazy {
        StockWebSocketDataSource(
            webSocketClient = webSocketClient,
            gson = gson,
            dispatchers = dispatchers
        )
    }

    val stockRepository: StockRepository by lazy {
        StockRepositoryImpl(
            dataSource = stockWebSocketDataSource,
            dispatchers = dispatchers
        )
    }

    val observeStocksUseCase: ObserveStocksUseCase by lazy {
        ObserveStocksUseCase(stockRepository)
    }

    val observeConnectionUseCase: ObserveConnectionUseCase by lazy {
        ObserveConnectionUseCase(stockRepository)
    }

    val startTrackingUseCase: StartTrackingUseCase by lazy {
        StartTrackingUseCase(stockRepository)
    }

    val stopTrackingUseCase: StopTrackingUseCase by lazy {
        StopTrackingUseCase(stockRepository)
    }
}

