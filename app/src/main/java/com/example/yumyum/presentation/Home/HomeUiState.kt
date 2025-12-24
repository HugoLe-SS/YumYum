package com.example.yumyum.presentation.Home

import androidx.paging.PagingData
import com.example.datasource.local.entity.RestaurantDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class HomeUiState(
//    val isLoading: Boolean = false,
//    val isRefreshing: Boolean = false,
//    val error: AppError?= null,
    val restaurantsDetails: Flow<PagingData<RestaurantDetails>> = emptyFlow(),
    val currentType: DiningType = DiningType.Delivery,
    val searchQuery: String = "",
    val searchResults: List<String> = emptyList()
)

enum class DiningType() {
    Delivery,
    Pickup
}