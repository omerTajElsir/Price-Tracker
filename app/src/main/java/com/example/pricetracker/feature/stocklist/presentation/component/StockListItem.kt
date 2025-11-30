package com.example.pricetracker.feature.stocklist.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pricetracker.core.designsystem.component.FlashState
import com.example.pricetracker.core.designsystem.component.FlashingCard
import com.example.pricetracker.core.designsystem.component.PriceText
import com.example.pricetracker.core.designsystem.theme.PriceDownFlash
import com.example.pricetracker.core.designsystem.theme.PriceUpFlash
import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import com.example.pricetracker.feature.stocklist.presentation.StockUiModel

@Composable
fun StockListItem(
    stock: StockUiModel,
    modifier: Modifier = Modifier
) {
    FlashingCard(
        flashState = stock.priceChange.toFlashState(),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stock.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                PriceText(value = stock.price)
            }
            Column(horizontalAlignment = Alignment.End) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
                ) {
                    when (stock.priceChange) {
                        PriceChange.Up -> {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = PriceUpFlash
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        PriceChange.Down -> {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = PriceDownFlash
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        PriceChange.None -> {}
                    }
                    Text(
                        text = stock.change,
                        style = MaterialTheme.typography.bodyLarge,
                        color = when (stock.priceChange) {
                            PriceChange.Up -> PriceUpFlash
                            PriceChange.Down -> PriceDownFlash
                            PriceChange.None -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }
    }
}

private fun PriceChange.toFlashState(): FlashState = when (this) {
    PriceChange.Up -> FlashState.Up
    PriceChange.Down -> FlashState.Down
    PriceChange.None -> FlashState.None
}
