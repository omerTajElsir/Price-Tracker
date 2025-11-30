package com.example.pricetracker.feature.stocklist.presentation

import app.cash.turbine.test
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveConnectionUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveStocksUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StartTrackingUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StopTrackingUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StockViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testDispatchers = CoroutineDispatchers(
        io = testDispatcher,
        default = testDispatcher,
        main = testDispatcher,
        unconfined = testDispatcher
    )

    private lateinit var observeStocksUseCase: ObserveStocksUseCase
    private lateinit var observeConnectionUseCase: ObserveConnectionUseCase
    private lateinit var startTrackingUseCase: StartTrackingUseCase
    private lateinit var stopTrackingUseCase: StopTrackingUseCase

    private lateinit var stocksFlow: MutableStateFlow<List<Stock>>
    private lateinit var connectionFlow: MutableStateFlow<ConnectionStatus>

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        stocksFlow = MutableStateFlow(emptyList())
        connectionFlow = MutableStateFlow(ConnectionStatus.Disconnected)

        observeStocksUseCase = mockk {
            every { this@mockk.invoke() } returns stocksFlow
        }
        observeConnectionUseCase = mockk {
            every { this@mockk.invoke() } returns connectionFlow
        }
        startTrackingUseCase = mockk(relaxed = true)
        stopTrackingUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = StockViewModel(
        observeStocksUseCase = observeStocksUseCase,
        observeConnectionUseCase = observeConnectionUseCase,
        startTrackingUseCase = startTrackingUseCase,
        stopTrackingUseCase = stopTrackingUseCase,
        dispatchers = testDispatchers
    )

    @Test
    fun `initial state has empty stocks and not tracking`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value

        assertTrue(state.stocks.isEmpty())
        assertFalse(state.isTracking)
        assertEquals(ConnectionStatus.Disconnected, state.connectionStatus)
    }

    @Test
    fun `StartTracking intent sets isTracking to true`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isTracking)
    }

    @Test
    fun `StartTracking intent calls startTrackingUseCase`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        coVerify { startTrackingUseCase() }
    }

    @Test
    fun `StartTracking intent does nothing when already tracking`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()
        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        coVerify(exactly = 1) { startTrackingUseCase() }
    }

    @Test
    fun `StopTracking intent clears stocks and resets state`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // First start tracking
        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        // Then stop
        viewModel.handleIntent(StockListIntent.StopTracking)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isTracking)
        assertTrue(state.stocks.isEmpty())
    }

    @Test
    fun `StopTracking intent does nothing when not tracking`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.StopTracking)
        advanceUntilIdle()

        coVerify(exactly = 0) { stopTrackingUseCase() }
    }

    @Test
    fun `stock updates propagate to state`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val stocks = listOf(
            Stock(symbol = "AAPL", price = 150.0, change = 1.0, lastUpdated = 1000L),
            Stock(symbol = "GOOG", price = 200.0, change = -2.0, lastUpdated = 2000L)
        )
        stocksFlow.value = stocks
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(2, state.stocks.size)
        assertEquals("AAPL", state.stocks[0].symbol)
        assertEquals("GOOG", state.stocks[1].symbol)
    }

    @Test
    fun `connection status updates propagate to state`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        connectionFlow.value = ConnectionStatus.Connecting
        advanceUntilIdle()

        assertEquals(ConnectionStatus.Connecting, viewModel.state.value.connectionStatus)

        connectionFlow.value = ConnectionStatus.Connected
        advanceUntilIdle()

        assertEquals(ConnectionStatus.Connected, viewModel.state.value.connectionStatus)
    }

    @Test
    fun `lastUpdated is set to max timestamp from stocks`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val stocks = listOf(
            Stock(symbol = "AAPL", price = 150.0, change = 1.0, lastUpdated = 1000L),
            Stock(symbol = "GOOG", price = 200.0, change = -2.0, lastUpdated = 3000L),
            Stock(symbol = "TSLA", price = 250.0, change = 0.0, lastUpdated = 2000L)
        )
        stocksFlow.value = stocks
        advanceUntilIdle()

        assertEquals(3000L, viewModel.state.value.lastUpdated)
    }

    @Test
    fun `StartTracking error emits ShowMessage side effect`() = runTest {
        coEvery { startTrackingUseCase() } throws RuntimeException("Connection failed")
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.handleIntent(StockListIntent.StartTracking)
            advanceUntilIdle()

            val effect = awaitItem()
            assertTrue(effect is StockListSideEffect.ShowMessage)
            assertEquals("Connection failed", (effect as StockListSideEffect.ShowMessage).message)
        }
    }

    @Test
    fun `StartTracking error resets isTracking to false`() = runTest {
        coEvery { startTrackingUseCase() } throws RuntimeException("Connection failed")
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isTracking)
    }

    @Test
    fun `StopTracking error emits ShowMessage side effect`() = runTest {
        coEvery { stopTrackingUseCase() } throws RuntimeException("Stop failed")
        val viewModel = createViewModel()
        advanceUntilIdle()

        // First start tracking
        viewModel.handleIntent(StockListIntent.StartTracking)
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.handleIntent(StockListIntent.StopTracking)
            advanceUntilIdle()

            val effect = awaitItem()
            assertTrue(effect is StockListSideEffect.ShowMessage)
            assertEquals("Stop failed", (effect as StockListSideEffect.ShowMessage).message)
        }
    }

    @Test
    fun `RetryConnection stops and restarts tracking`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.RetryConnection)
        advanceUntilIdle()

        coVerify { stopTrackingUseCase() }
        coVerify { startTrackingUseCase() }
    }

    @Test
    fun `RetryConnection continues to start even if stop fails`() = runTest {
        coEvery { stopTrackingUseCase() } throws RuntimeException("Stop failed")
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(StockListIntent.RetryConnection)
        advanceUntilIdle()

        coVerify { startTrackingUseCase() }
    }

    @Test
    fun `reconnecting status is reflected in state`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        connectionFlow.value = ConnectionStatus.Reconnecting(attempt = 3)
        advanceUntilIdle()

        val status = viewModel.state.value.connectionStatus
        assertTrue(status is ConnectionStatus.Reconnecting)
        assertEquals(3, (status as ConnectionStatus.Reconnecting).attempt)
    }

    @Test
    fun `failed status with exception is reflected in state`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val exception = RuntimeException("Network error")
        connectionFlow.value = ConnectionStatus.Failed(exception)
        advanceUntilIdle()

        val status = viewModel.state.value.connectionStatus
        assertTrue(status is ConnectionStatus.Failed)
        assertEquals(exception, (status as ConnectionStatus.Failed).throwable)
    }
}

