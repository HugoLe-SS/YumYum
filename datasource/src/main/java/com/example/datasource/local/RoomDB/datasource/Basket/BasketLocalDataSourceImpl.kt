package com.example.datasource.local.RoomDB.datasource.Basket

import com.example.datasource.dao.BasketDao
import com.example.datasource.local.entity.BasketItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BasketLocalDataSourceImpl @Inject constructor(
    private val basketDao: BasketDao
) : BasketLocalDataSource {

    override suspend fun addToBasket(item: BasketItem) {
        basketDao.insertBasketItem(item)
    }

    override suspend fun updateBasketItem(item: BasketItem) {
        basketDao.updateBasketItem(item)
    }

    override suspend fun removeFromBasket(item: BasketItem) {
        basketDao.deleteBasketItem(item)
    }

    override fun getAllBasketItems(): Flow<List<BasketItem>> {
        return basketDao.getAllBasketItems()
    }

    override suspend fun getBasketItemById(itemId: String): BasketItem? {
        return basketDao.getBasketItemById(itemId)
    }

    override fun getBasketItemsByRestaurant(restaurantId: String): Flow<List<BasketItem>> {
        return basketDao.getBasketItemsByRestaurant(restaurantId)
    }

    override suspend fun clearBasket() {
        basketDao.clearBasket()
    }

    override suspend fun clearBasketExceptRestaurant(restaurantId: String) {
        basketDao.clearBasketExceptRestaurant(restaurantId)
    }

    override fun getBasketItemCount(): Flow<Int> {
        return basketDao.getBasketItemCount()
    }

    override fun getBasketTotal(): Flow<Double?> {
        return basketDao.getBasketTotal()
    }
}
