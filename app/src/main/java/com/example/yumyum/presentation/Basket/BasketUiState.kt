package com.example.yumyum.presentation.Basket

import com.example.datasource.local.entity.BasketItem

data class BasketUiState(
    val items: List<BasketItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val itemCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)
