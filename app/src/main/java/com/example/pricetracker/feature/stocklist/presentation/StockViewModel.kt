package com.example.pricetracker.feature.stocklist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveConnectionUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.ObserveStocksUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StartTrackingUseCase
import com.example.pricetracker.feature.stocklist.domain.usecase.StopTrackingUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StockViewModel(
    private val observeStocksUseCase: ObserveStocksUseCase,
    private val observeConnectionUseCase: ObserveConnectionUseCase,
    private val startTrackingUseCase: StartTrackingUseCase,
    private val stopTrackingUseCase: StopTrackingUseCase,
    private val dispatchers: CoroutineDispatchers = CoroutineDispatchers.Default
) : ViewModel() {

    private val _state = MutableStateFlow(StockListState())
    val state: StateFlow<StockListState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<StockListSideEffect>()
    val effect: SharedFlow<StockListSideEffect> = _effect.asSharedFlow()

    init {
        observeState()
    }

    fun handleIntent(intent: StockListIntent) {
        when (intent) {
            StockListIntent.StartTracking -> startTracking()
            StockListIntent.StopTracking -> stopTracking()
            StockListIntent.RetryConnection -> retryConnection()
        }
    }

    private fun observeState() {
        viewModelScope.launch(dispatchers.io) {
            combine(
                observeStocksUseCase(),
                observeConnectionUseCase()
            ) { stocks, connectionStatus ->
                val uiModels = stocks.map(StockUiModel.Companion::fromDomain)
                val lastUpdated = stocks.maxOfOrNull { it.lastUpdated }
                _state.update {
                    it.copy(
                        stocks = uiModels,
                        connectionStatus = connectionStatus,
                        lastUpdated = lastUpdated
                    )
                }
            }.collect { }
        }
    }

    private fun startTracking() {
        if (_state.value.isTracking) return
        viewModelScope.launch(dispatchers.io) {
            _state.update { it.copy(isTracking = true) }
            try {
                startTrackingUseCase()
            } catch (throwable: Throwable) {
                _state.update { it.copy(isTracking = false) }
                _effect.emit(
                    StockListSideEffect.ShowMessage(
                        throwable.message ?: "Unable to start tracking"
                    )
                )
            }
        }
    }

    private fun stopTracking() {
        if (!_state.value.isTracking) return
        viewModelScope.launch(dispatchers.io) {
            try {
                stopTrackingUseCase()
                _state.update { it.copy(isTracking = false, stocks = emptyList(), lastUpdated = null) }
            } catch (throwable: Throwable) {
                _effect.emit(
                    StockListSideEffect.ShowMessage(
                        throwable.message ?: "Unable to stop tracking"
                    )
                )
            }
        }
    }

    private fun retryConnection() {
        viewModelScope.launch(dispatchers.io) {
            try {
                stopTrackingUseCase()
            } catch (_: Throwable) {
                // ignore failure; we'll attempt to restart anyway
            }
            _state.update { it.copy(isTracking = false) }
            startTracking()
        }
    }
}

