package com.example.pricetracker.feature.stocklist.data.mapper

import com.example.pricetracker.feature.stocklist.data.model.StockPriceDto
import com.example.pricetracker.feature.stocklist.domain.model.Stock

fun StockPriceDto.toDomain(): Stock = Stock(
    symbol = symbol,
    price = price,
    change = change,
    lastUpdated = timestamp
)

