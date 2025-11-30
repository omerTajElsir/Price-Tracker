package com.example.pricetracker.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.pricetracker.core.designsystem.theme.ConnectionGreen
import com.example.pricetracker.core.designsystem.theme.ConnectionRed
import com.example.pricetracker.core.designsystem.theme.GoldPrimary

enum class ConnectionIndicatorState {
    Connected,
    Connecting,
    Disconnected
}

@Composable
fun ConnectionIndicator(
    state: ConnectionIndicatorState,
    modifier: Modifier = Modifier,
    statusText: String = state.name.lowercase().replaceFirstChar { it.uppercase() }
) {
    val indicatorColor by animateColorAsState(
        targetValue = when (state) {
            ConnectionIndicatorState.Connected -> ConnectionGreen
            ConnectionIndicatorState.Connecting -> GoldPrimary
            ConnectionIndicatorState.Disconnected -> ConnectionRed
        },
        label = "connection-indicator"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(indicatorColor)
        )
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

