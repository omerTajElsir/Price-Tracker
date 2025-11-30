package com.example.pricetracker.core.network

import com.example.pricetracker.core.util.Constants
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ReconnectionStrategyTest {

    private lateinit var strategy: ReconnectionStrategy

    @Before
    fun setup() {
        strategy = ReconnectionStrategy()
    }

    @Test
    fun `first attempt returns base delay`() {
        val schedule = strategy.next()

        assertEquals(1, schedule.attempt)
        assertEquals(Constants.Reconnection.BASE_DELAY_MS, schedule.delayMs)
    }

    @Test
    fun `delays grow exponentially`() {
        val expectedDelays = listOf(
            1_000L,  // 1s - attempt 1
            2_000L,  // 2s - attempt 2
            4_000L,  // 4s - attempt 3
            8_000L,  // 8s - attempt 4
            16_000L, // 16s - attempt 5
            30_000L, // 30s (capped) - attempt 6
            30_000L  // 30s (capped) - attempt 7
        )

        expectedDelays.forEachIndexed { index, expectedDelay ->
            val schedule = strategy.next()
            assertEquals("Attempt ${index + 1}", index + 1, schedule.attempt)
            assertEquals("Delay for attempt ${index + 1}", expectedDelay, schedule.delayMs)
        }
    }

    @Test
    fun `delay is capped at max delay`() {
        // Exhaust the exponential growth
        repeat(10) { strategy.next() }

        val schedule = strategy.next()

        assertEquals(Constants.Reconnection.MAX_DELAY_MS, schedule.delayMs)
    }

    @Test
    fun `reset resets attempt counter`() {
        // Advance several attempts
        repeat(5) { strategy.next() }

        strategy.reset()
        val schedule = strategy.next()

        assertEquals(1, schedule.attempt)
        assertEquals(Constants.Reconnection.BASE_DELAY_MS, schedule.delayMs)
    }

    @Test
    fun `custom base and max delays are respected`() {
        val customStrategy = ReconnectionStrategy(
            baseDelayMs = 500L,
            maxDelayMs = 2_000L
        )

        val first = customStrategy.next()
        assertEquals(500L, first.delayMs)

        val second = customStrategy.next()
        assertEquals(1_000L, second.delayMs)

        val third = customStrategy.next()
        assertEquals(2_000L, third.delayMs)

        val fourth = customStrategy.next()
        assertEquals(2_000L, fourth.delayMs) // capped at max
    }
}

