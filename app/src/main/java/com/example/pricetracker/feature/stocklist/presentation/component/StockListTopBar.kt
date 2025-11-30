package com.example.pricetracker.feature.stocklist.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.pricetracker.core.designsystem.component.ConnectionIndicator
import com.example.pricetracker.core.designsystem.component.ConnectionIndicatorState
import com.example.pricetracker.feature.stocklist.domain.model.ConnectionStatus
import java.text.DateFormat
import java.util.Date

@Composable
fun StockListTopBar(
    connectionStatus: ConnectionStatus,
    lastUpdated: Long?,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    isTracking: Boolean,
    onToggleTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
            MaterialTheme.colorScheme.surface
        )
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Price Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                ThemeToggleChip(
                    isDarkTheme = isDarkTheme,
                    onToggle = onToggleTheme
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConnectionIndicator(
                    state = connectionStatus.toIndicatorState(),
                    statusText = connectionStatus.displayText()
                )
                IconButton(
                    onClick = onToggleTracking,
                    modifier = Modifier.size(48.dp)
                ) {
                    val icon = if (isTracking) Icons.Default.Pause else Icons.Default.PlayArrow
                    val tint = if (isTracking) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = if (isTracking) "Stop tracking" else "Start tracking",
                        tint = tint
                    )
                }
            }
            val updatedText = lastUpdated?.let {
                DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(it))
            } ?: "No updates yet"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusPill(
                    label = "Connection",
                    value = connectionStatus.displayText(),
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    label = "Last update",
                    value = updatedText,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ThemeToggleChip(
    isDarkTheme: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode
            Icon(
                imageVector = icon,
                contentDescription = if (isDarkTheme) "Switch to light" else "Switch to dark",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isDarkTheme) "Dark" else "Light",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun ConnectionStatus.toIndicatorState(): ConnectionIndicatorState = when (this) {
    ConnectionStatus.Connected -> ConnectionIndicatorState.Connected
    ConnectionStatus.Connecting -> ConnectionIndicatorState.Connecting
    ConnectionStatus.Disconnected -> ConnectionIndicatorState.Disconnected
    is ConnectionStatus.Reconnecting -> ConnectionIndicatorState.Connecting
    is ConnectionStatus.Failed -> ConnectionIndicatorState.Disconnected
}

private fun ConnectionStatus.displayText(): String = when (this) {
    ConnectionStatus.Connected -> "Connected"
    ConnectionStatus.Connecting -> "Connecting..."
    ConnectionStatus.Disconnected -> "Disconnected"
    is ConnectionStatus.Reconnecting -> "Reconnecting (attempt $attempt)"
    is ConnectionStatus.Failed -> "Failed (${throwable?.message ?: "unknown"})"
}
