package com.example.yumyum.presentation.Basket

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yumyum.domain.usecase.basket.GetBasketItemsUseCase
import com.example.yumyum.domain.usecase.basket.GetBasketTotalUseCase
import com.example.yumyum.domain.usecase.basket.RemoveFromBasketUseCase
import com.example.yumyum.domain.usecase.basket.UpdateBasketQuantityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BasketViewModel @Inject constructor(
    private val getBasketItemsUseCase: GetBasketItemsUseCase,
    private val updateBasketQuantityUseCase: UpdateBasketQuantityUseCase,
    private val removeFromBasketUseCase: RemoveFromBasketUseCase,
    private val getBasketTotalUseCase: GetBasketTotalUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "BasketViewModel"
    }

    private val _state = MutableStateFlow(BasketUiState())
    val state: StateFlow<BasketUiState> = _state.asStateFlow()

    init {
        observeBasket()
    }

    private fun observeBasket() {
        viewModelScope.launch {
            combine(
                getBasketItemsUseCase(),
                getBasketTotalUseCase()
            ) { items, total ->
                BasketUiState(
                    items = items,
                    totalAmount = total,
                    itemCount = items.sumOf { item -> item.quantity }
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun updateQuantity(itemId: String, newQuantity: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val result = updateBasketQuantityUseCase(itemId, newQuantity)

            result.onSuccess {
                Log.d(TAG, "Quantity updated successfully")
            }.onFailure { error ->
                Log.e(TAG, "Error updating quantity: ${error.message}")
                _state.update { it.copy(error = error.message) }
            }

            _state.update { it.copy(isLoading = false) }
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val result = removeFromBasketUseCase(itemId)

            result.onSuccess {
                Log.d(TAG, "Item removed successfully")
            }.onFailure { error ->
                Log.e(TAG, "Error removing item: ${error.message}")
                _state.update { it.copy(error = error.message) }
            }

            _state.update { it.copy(isLoading = false) }
        }
    }

    fun incrementQuantity(itemId: String) {
        val currentItem = _state.value.items.find { it.itemId == itemId }
        currentItem?.let {
            updateQuantity(itemId, it.quantity + 1)
        }
    }

    fun decrementQuantity(itemId: String) {
        val currentItem = _state.value.items.find { it.itemId == itemId }
        currentItem?.let {
            if (it.quantity > 1) {
                updateQuantity(itemId, it.quantity - 1)
            } else {
                removeItem(itemId)
            }
        }
    }
}
