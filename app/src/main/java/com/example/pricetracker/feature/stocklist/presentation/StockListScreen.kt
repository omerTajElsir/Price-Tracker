package com.example.pricetracker.feature.stocklist.presentation

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pricetracker.di.StockViewModelFactory
import com.example.pricetracker.feature.stocklist.presentation.component.StockListContent
import com.example.pricetracker.feature.stocklist.presentation.component.StockListTopBar
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StockListRoute(
    viewModelFactory: ViewModelProvider.Factory = StockViewModelFactory(),
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val viewModel: StockViewModel = viewModel(factory = viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(StockListIntent.StartTracking)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is StockListSideEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    StockListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onToggleTracking = {
            if (state.isTracking) {
                viewModel.handleIntent(StockListIntent.StopTracking)
            } else {
                viewModel.handleIntent(StockListIntent.StartTracking)
            }
        },
        onRetry = { viewModel.handleIntent(StockListIntent.RetryConnection) },
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme
    )
}

@Composable
fun StockListScreen(
    state: StockListState,
    snackbarHostState: SnackbarHostState,
    onToggleTracking: () -> Unit,
    onRetry: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            StockListTopBar(
                connectionStatus = state.connectionStatus,
                lastUpdated = state.lastUpdated,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                isTracking = state.isTracking,
                onToggleTracking = onToggleTracking
            )
        }
    ) { padding ->
        StockListContent(
            state = state,
            onRetry = onRetry,
            contentPadding = padding
        )
    }
}

