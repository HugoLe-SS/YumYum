package com.example.datasource.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.datasource.local.RoomDB.TableConstants
import com.example.datasource.local.entity.BasketItem
import kotlinx.coroutines.flow.Flow

@Dao
interface BasketDao : BaseDao<BasketItem> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBasketItem(item: BasketItem)

    @Update
    suspend fun updateBasketItem(item: BasketItem)

    @Delete
    suspend fun deleteBasketItem(item: BasketItem)

    @Query("SELECT * FROM ${TableConstants.BASKET_ITEMS} ORDER BY addedAt DESC")
    fun getAllBasketItems(): Flow<List<BasketItem>>

    @Query("SELECT * FROM ${TableConstants.BASKET_ITEMS} WHERE itemId = :itemId")
    suspend fun getBasketItemById(itemId: String): BasketItem?

    @Query("SELECT * FROM ${TableConstants.BASKET_ITEMS} WHERE restaurantId = :restaurantId")
    fun getBasketItemsByRestaurant(restaurantId: String): Flow<List<BasketItem>>

    @Query("DELETE FROM ${TableConstants.BASKET_ITEMS}")
    suspend fun clearBasket()

    @Query("DELETE FROM ${TableConstants.BASKET_ITEMS} WHERE restaurantId != :restaurantId")
    suspend fun clearBasketExceptRestaurant(restaurantId: String)

    @Query("SELECT COUNT(*) FROM ${TableConstants.BASKET_ITEMS}")
    fun getBasketItemCount(): Flow<Int>

    @Query("SELECT SUM(price * quantity) FROM ${TableConstants.BASKET_ITEMS}")
    fun getBasketTotal(): Flow<Double?>
}
