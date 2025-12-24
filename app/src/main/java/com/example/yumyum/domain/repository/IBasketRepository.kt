package com.example.yumyum.domain.repository

import com.example.datasource.local.entity.BasketItem
import kotlinx.coroutines.flow.Flow

//---------------Note-----------------
//Keep using Result<Unit> for your basket operations.
//They're local database operations that complete instantly,
//so there's no need for loading states or the complexity of Resource.
//Save Resource for operations that involve network calls where you need to show loading indicators
//and handle different states over time.
interface IBasketRepository {
    suspend fun addToBasket(item: BasketItem): Result<Unit>
    suspend fun updateQuantity(itemId: String, quantity: Int): Result<Unit>
    suspend fun removeFromBasket(itemId: String): Result<Unit>
    fun getAllBasketItems(): Flow<List<BasketItem>>
    fun getBasketItemsByRestaurant(restaurantId: String): Flow<List<BasketItem>>
    suspend fun clearBasket(): Result<Unit>
    suspend fun clearBasketExceptRestaurant(restaurantId: String): Result<Unit>
    fun getBasketItemCount(): Flow<Int>
    fun getBasketTotal(): Flow<Double>
    suspend fun isItemInBasket(itemId: String): Boolean
}
