package com.example.pricetracker.feature.stocklist.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun StockTrackingFab(
    isTracking: Boolean,
    onToggle: () -> Unit
) {
    val label = if (isTracking) "Stop" else "Start"
    val icon = if (isTracking) Icons.Default.Pause else Icons.Default.PlayArrow
    val containerColor = if (isTracking) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    ExtendedFloatingActionButton(
        onClick = onToggle,
        containerColor = containerColor,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        icon = { Icon(icon, contentDescription = label) },
        text = { Text(label) }
    )
}

