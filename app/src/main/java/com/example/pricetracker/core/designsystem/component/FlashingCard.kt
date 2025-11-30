package com.example.pricetracker.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pricetracker.core.designsystem.theme.PriceDownFlash
import com.example.pricetracker.core.designsystem.theme.PriceUpFlash
import com.example.pricetracker.core.util.Constants
import kotlinx.coroutines.delay

enum class FlashState {
    None,
    Up,
    Down
}

@Composable
fun FlashingCard(
    modifier: Modifier = Modifier,
    flashState: FlashState = FlashState.None,
    content: @Composable ColumnScope.() -> Unit
) {
    var effectiveFlashState by remember { mutableStateOf(FlashState.None) }

    LaunchedEffect(flashState) {
        if (flashState == FlashState.Up || flashState == FlashState.Down) {
            effectiveFlashState = flashState
            delay(Constants.Animation.FLASH_DURATION_MS)
            effectiveFlashState = FlashState.None
        } else {
            effectiveFlashState = FlashState.None
        }
    }

    val flashColor by animateColorAsState(
        targetValue = when (effectiveFlashState) {
            FlashState.Up -> PriceUpFlash.copy(alpha = 0.25f)
            FlashState.Down -> PriceDownFlash.copy(alpha = 0.25f)
            FlashState.None -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(durationMillis = Constants.Animation.FLASH_ANIMATION_DURATION_MS),
        label = "price-flash"
    )

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = flashColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

