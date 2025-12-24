package com.example.datasource.local.RoomDB.datasource.Basket

import com.example.datasource.local.entity.BasketItem
import kotlinx.coroutines.flow.Flow

interface BasketLocalDataSource {
    suspend fun addToBasket(item: BasketItem)
    suspend fun updateBasketItem(item: BasketItem)
    suspend fun removeFromBasket(item: BasketItem)
    fun getAllBasketItems(): Flow<List<BasketItem>>
    suspend fun getBasketItemById(itemId: String): BasketItem?
    fun getBasketItemsByRestaurant(restaurantId: String): Flow<List<BasketItem>>
    suspend fun clearBasket()
    suspend fun clearBasketExceptRestaurant(restaurantId: String)
    fun getBasketItemCount(): Flow<Int>
    fun getBasketTotal(): Flow<Double?>
}
