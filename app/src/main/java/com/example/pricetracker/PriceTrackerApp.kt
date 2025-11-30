package com.example.pricetracker

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.pricetracker.core.designsystem.theme.PriceTrackerTheme
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import com.example.pricetracker.feature.stocklist.presentation.StockListScreen
import com.example.pricetracker.feature.stocklist.presentation.StockListState
import com.example.pricetracker.feature.stocklist.presentation.StockUiModel
import com.example.pricetracker.feature.stocklist.presentation.StockListRoute
import androidx.compose.material3.SnackbarHostState

@Composable
fun PriceTrackerApp() {
    val systemDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by rememberSaveable { mutableStateOf(systemDarkTheme) }

    PriceTrackerTheme(darkTheme = isDarkTheme) {
        StockListRoute(
            isDarkTheme = isDarkTheme,
            onToggleTheme = { isDarkTheme = !isDarkTheme }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PriceTrackerAppPreview() {
    PriceTrackerTheme {
        StockListScreen(
            state = StockListState(
                stocks = listOf(
                    StockUiModel(
                        symbol = "AAPL",
                        price = "$178.52",
                        change = "+$2.35",
                        priceChange = PriceChange.Up
                    )
                ),
                connectionStatus = ConnectionStatus.Connected,
                isTracking = true,
                lastUpdated = System.currentTimeMillis()
            ),
            snackbarHostState = SnackbarHostState(),
            onToggleTracking = {},
            onRetry = {},
            onToggleTheme = {},
            isDarkTheme = false
        )
    }
}
