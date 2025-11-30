package com.example.pricetracker.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pricetracker.feature.stocklist.presentation.StockViewModel

/**
 * Factory for creating ViewModels with proper dependency injection.
 * This allows for better testability by enabling mock dependencies in tests.
 */
class StockViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StockViewModel::class.java)) {
            return StockViewModel(
                observeStocksUseCase = AppModule.observeStocksUseCase,
                observeConnectionUseCase = AppModule.observeConnectionUseCase,
                startTrackingUseCase = AppModule.startTrackingUseCase,
                stopTrackingUseCase = AppModule.stopTrackingUseCase,
                dispatchers = AppModule.dispatchers
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

