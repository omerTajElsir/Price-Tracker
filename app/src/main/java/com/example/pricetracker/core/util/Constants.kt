package com.example.pricetracker.core.util

/**
 * Centralized constants for the application.
 */
object Constants {
    // Network Configuration
    object Network {
        const val CONNECT_TIMEOUT_SECONDS = 10L
        const val READ_TIMEOUT_SECONDS = 30L
        const val WRITE_TIMEOUT_SECONDS = 30L
        const val MAX_IDLE_CONNECTIONS = 5
        const val KEEP_ALIVE_DURATION_MINUTES = 5L
    }
    
    // WebSocket Configuration
    object WebSocket {
        const val DEFAULT_ENDPOINT = "wss://ws.postman-echo.com/raw"
        const val CLOSE_CODE_NORMAL = 1000
        const val MESSAGE_BUFFER_CAPACITY = 64
    }
    
    // Stock Price Updates
    object StockPrice {
        const val UPDATE_INTERVAL_MS = 2_000L
        const val PRICE_UPDATE_TYPE = "price_update"
        const val PRICE_CHANGE_THRESHOLD = 0.01
    }
    
    // UI Animation
    object Animation {
        const val FLASH_DURATION_MS = 1_000L
        const val FLASH_ANIMATION_DURATION_MS = 350
    }
    
    // Reconnection Strategy
    object Reconnection {
        const val BASE_DELAY_MS = 1_000L
        const val MAX_DELAY_MS = 30_000L
        const val MAX_EXPONENT = 5
    }
}

