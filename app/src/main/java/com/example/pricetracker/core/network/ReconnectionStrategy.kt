package com.example.pricetracker.core.network

import com.example.pricetracker.core.util.Constants
import kotlin.math.min

class ReconnectionStrategy(
    private val baseDelayMs: Long = Constants.Reconnection.BASE_DELAY_MS,
    private val maxDelayMs: Long = Constants.Reconnection.MAX_DELAY_MS
) {

    private var attempt = 0

    fun next(): Schedule {
        val exponent = min(attempt, Constants.Reconnection.MAX_EXPONENT)
        val multiplier = 1L shl exponent
        val delay = min(baseDelayMs * multiplier, maxDelayMs)
        attempt += 1
        return Schedule(attempt = attempt, delayMs = delay)
    }

    fun reset() {
        attempt = 0
    }

    data class Schedule(val attempt: Int, val delayMs: Long)
}

