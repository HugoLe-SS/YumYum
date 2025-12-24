package com.example.yumyum.presentation.Home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.yumyum.domain.repository.IBasketRepository
import com.example.yumyum.domain.usecase.GetRestaurantUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRestaurantUseCase: GetRestaurantUseCase,
    private val basketRepository: IBasketRepository
) : ViewModel() {

    companion object {
        private const val TAG = "HomeViewModel"
    }

    // State that is NOT paging related
    private val _state = MutableStateFlow(
        HomeUiState(
            currentType = DiningType.Delivery
        )
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    // Paging flow (always active)
    val restaurantsPagingFlow = getRestaurantUseCase()
        .cachedIn(viewModelScope)

    // Basket item count
    val basketItemCount: StateFlow<Int> = basketRepository
        .getBasketItemCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun onSearchQueryChange(query: String) {
        Log.d(TAG, "Search query changed: $query")
        _state.update { it.copy(searchQuery = query) }

        // Perform search as user types (debounced search can be added here)
        if (query.isNotBlank()) {
            performSearch(query)
        } else {
            _state.update { it.copy(searchResults = emptyList()) }
        }
    }

    fun onSearch(query: String) {
        Log.d(TAG, "Search submitted: $query")
        if (query.isNotBlank()) {
            performSearch(query)
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            // TODO: Implement actual search logic with repository/use case
            // For now, using mock search results
            val allItems = listOf(
                "Pizza",
                "Burger",
                "Sushi",
                "Pasta",
                "Tacos",
                "Mexican Food",
                "Italian Restaurant",
                "Chinese Cuisine",
                "Thai Food",
                "Indian Restaurant"
            )

            val results = allItems.filter { it.contains(query, ignoreCase = true) }
            Log.d(TAG, "Search results for '$query': $results (${results.size} items)")

            _state.update { it.copy(searchResults = results) }
        }
    }

    fun onSearchResultClick(result: String) {
        Log.d(TAG, "Search result clicked: $result")
        _state.update {
            it.copy(
                searchQuery = result,
                searchResults = emptyList()
            )
        }
        // TODO: Navigate to search results or filter restaurants
    }

//    fun onEvent(event: RestaurantHomeEvent) {
//        when (event) {
//
//            is RestaurantHomeEvent.SetDiningType -> {
//                _state.update {
//                    it.copy(currentType = event.type)
//                }
//                // If dining type changes and requires a different query,
//                // re-fetch here (call a different usecase)
//            }
//
//            RestaurantHomeEvent.Refresh -> {
//                // UI will trigger pagingItems.refresh()
//                // ViewModel DOES NOT need to do anything
//            }
//
//            RestaurantHomeEvent.RetryFetch -> {
//                // Same — UI calls pagingItems.retry()
//            }
//
//            RestaurantHomeEvent.ToggleDiningType -> {
//                _state.update {
//                    val newType = if (it.currentType == DiningType.Delivery)
//                        DiningType.Pickup else DiningType.Delivery
//
//                    it.copy(currentType = newType)
//                }
//            }
//        }
//    }
}