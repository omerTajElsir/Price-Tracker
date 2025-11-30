package com.example.pricetracker.core.util

import android.util.Log

/**
 * Simple logging utility that can be easily replaced with Timber or other logging libraries.
 * For production, consider using a proper logging library like Timber.
 */
object Logger {
    private const val TAG = "PriceTracker"
    private const val MAX_LOG_LENGTH = 4000
    
    fun d(message: String, throwable: Throwable? = null) {
        log(Log.DEBUG, message, throwable)
    }
    
    fun i(message: String, throwable: Throwable? = null) {
        log(Log.INFO, message, throwable)
    }
    
    fun w(message: String, throwable: Throwable? = null) {
        log(Log.WARN, message, throwable)
    }
    
    fun e(message: String, throwable: Throwable? = null) {
        log(Log.ERROR, message, throwable)
    }
    
    private fun log(priority: Int, message: String, throwable: Throwable?) {
        if (throwable != null) {
            // Use Log methods that support Throwable
            when (priority) {
                Log.DEBUG -> Log.d(TAG, message, throwable)
                Log.INFO -> Log.i(TAG, message, throwable)
                Log.WARN -> Log.w(TAG, message, throwable)
                Log.ERROR -> Log.e(TAG, message, throwable)
                else -> Log.println(priority, TAG, message)
            }
        } else {
            if (message.length > MAX_LOG_LENGTH) {
                // Split long messages
                var start = 0
                while (start < message.length) {
                    val end = (start + MAX_LOG_LENGTH).coerceAtMost(message.length)
                    Log.println(priority, TAG, message.substring(start, end))
                    start = end
                }
            } else {
                Log.println(priority, TAG, message)
            }
        }
    }
}

