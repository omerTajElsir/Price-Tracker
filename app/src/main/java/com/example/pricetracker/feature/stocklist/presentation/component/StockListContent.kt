package com.example.pricetracker.feature.stocklist.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pricetracker.core.designsystem.theme.PriceDownFlash
import com.example.pricetracker.core.designsystem.theme.PriceUpFlash
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import com.example.pricetracker.feature.stocklist.presentation.StockListState

@Composable
fun StockListContent(
    state: StockListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onRetry: () -> Unit
) {
    if (state.stocks.isEmpty()) {
        EmptyState(
            connectionStatus = state.connectionStatus,
            isTracking = state.isTracking,
            onRetry = onRetry,
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MarketPulseCard(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
        item {
            Text(
                text = "Your watchlist",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
            )
        }
        items(
            items = state.stocks,
            key = { it.symbol }
        ) { stock ->
            StockListItem(
                stock = stock,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun MarketPulseCard(
    state: StockListState,
    modifier: Modifier = Modifier
) {
    val gainers = state.stocks.count { it.priceChange == PriceChange.Up }
    val losers = state.stocks.count { it.priceChange == PriceChange.Down }
    val total = state.stocks.size.coerceAtLeast(1)
    val gainRatio = gainers / total.toFloat()
    val statusLabel = when {
        state.connectionStatus is ConnectionStatus.Failed -> "Connection issue"
        gainers > losers -> "Momentum positive"
        losers > gainers -> "Momentum negative"
        else -> "Sideways market"
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today’s pulse",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                PulseStat(title = "Tracked", value = state.stocks.size.toString())
            }
            GainersLosersBar(
                gainRatio = gainRatio,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${gainers} gainers",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${losers} losers",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GainersLosersBar(
    gainRatio: Float,
    modifier: Modifier = Modifier
) {
    val clamped = gainRatio.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PriceDownFlash)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .background(PriceUpFlash)
        )
    }
}

@Composable
private fun PulseStat(
    title: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyState(
    connectionStatus: ConnectionStatus,
    isTracking: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val title = if (isTracking) "Waiting for prices..." else "Tracking paused"
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = when (connectionStatus) {
                    ConnectionStatus.Connected -> "Generating first prices"
                    ConnectionStatus.Connecting -> "Connecting to stream..."
                    ConnectionStatus.Disconnected -> "Disconnected"
                    is ConnectionStatus.Reconnecting -> "Reconnecting (attempt ${connectionStatus.attempt})"
                    is ConnectionStatus.Failed -> "Failed: ${connectionStatus.throwable?.message ?: "Unknown error"}"
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (connectionStatus is ConnectionStatus.Failed) {
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }
}

