package com.example.yumyum.data.repository

import com.example.datasource.local.RoomDB.datasource.Basket.BasketLocalDataSource
import com.example.datasource.local.entity.BasketItem
import com.example.utilities.AppLogger
import com.example.yumyum.domain.repository.IBasketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BasketRepositoryImpl @Inject constructor(
    private val basketLocalDataSource: BasketLocalDataSource
) : IBasketRepository {

    override suspend fun addToBasket(item: BasketItem): Result<Unit> {
        return try {
            // Check if item already exists
            val existingItem = basketLocalDataSource.getBasketItemById(item.itemId)

            if (existingItem != null) {
                // Update quantity
                val updatedItem = existingItem.copy(
                    quantity = existingItem.quantity + item.quantity
                )
                basketLocalDataSource.updateBasketItem(updatedItem)
            } else {
                basketLocalDataSource.addToBasket(item)
            }

            AppLogger.d(message = "Item added to basket: ${item.name}")
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.e(message = "Error adding to basket: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun updateQuantity(itemId: String, quantity: Int): Result<Unit> {
        return try {
            val item = basketLocalDataSource.getBasketItemById(itemId)

            if (item != null) {
                if (quantity <= 0) {
                    basketLocalDataSource.removeFromBasket(item)
                } else {
                    basketLocalDataSource.updateBasketItem(item.copy(quantity = quantity))
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Item not found in basket"))
            }
        } catch (e: Exception) {
            AppLogger.e(message = "Error updating quantity: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun removeFromBasket(itemId: String): Result<Unit> {
        return try {
            val item = basketLocalDataSource.getBasketItemById(itemId)

            if (item != null) {
                basketLocalDataSource.removeFromBasket(item)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Item not found"))
            }
        } catch (e: Exception) {
            AppLogger.e(message = "Error removing from basket: ${e.message}")
            Result.failure(e)
        }
    }

    override fun getAllBasketItems(): Flow<List<BasketItem>> {
        return basketLocalDataSource.getAllBasketItems()
    }

    override fun getBasketItemsByRestaurant(restaurantId: String): Flow<List<BasketItem>> {
        return basketLocalDataSource.getBasketItemsByRestaurant(restaurantId)
    }

    override suspend fun clearBasket(): Result<Unit> {
        return try {
            basketLocalDataSource.clearBasket()
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.e(message = "Error clearing basket: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun clearBasketExceptRestaurant(restaurantId: String): Result<Unit> {
        return try {
            basketLocalDataSource.clearBasketExceptRestaurant(restaurantId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getBasketItemCount(): Flow<Int> {
        return basketLocalDataSource.getBasketItemCount()
    }

    override fun getBasketTotal(): Flow<Double> {
        return basketLocalDataSource.getBasketTotal().map { it ?: 0.0 }
    }

    override suspend fun isItemInBasket(itemId: String): Boolean {
        return try {
            basketLocalDataSource.getBasketItemById(itemId) != null
        } catch (e: Exception) {
            false
        }
    }
}
