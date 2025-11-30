package com.example.pricetracker.feature.stocklist.presentation

import androidx.compose.runtime.Stable
import com.example.pricetracker.feature.stocklist.domain.model.PriceChange
import com.example.pricetracker.feature.stocklist.domain.model.Stock
import java.text.NumberFormat
import java.util.Locale

@Stable
data class StockUiModel(
    val symbol: String,
    val price: String,
    val change: String,
    val priceChange: PriceChange
) {
    companion object {
        private val currencyFormatter: NumberFormat by lazy {
            NumberFormat.getCurrencyInstance(Locale.US)
        }
        
        private val changeFormatter: NumberFormat by lazy {
            NumberFormat.getCurrencyInstance(Locale.US).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
            }
        }
        
        fun fromDomain(stock: Stock): StockUiModel {
            val formattedPrice = currencyFormatter.format(stock.price)
            val formattedChange = changeFormatter.format(stock.change)
            return StockUiModel(
                symbol = stock.symbol,
                price = formattedPrice,
                change = formattedChange,
                priceChange = stock.priceChange
            )
        }
    }
}

