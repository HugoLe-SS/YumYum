package com.example.datasource.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.datasource.local.RoomDB.TableConstants
import com.example.datasource.local.entity.MenuItem
import com.example.datasource.local.entity.OrdersDetails

@Dao
interface OrderDetailsDao: BaseDao<OrdersDetails> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItemsInDB(menuItems: MenuItem)

    @Query("SELECT * FROM ${TableConstants.MENU_ITEM} WHERE itemId = :itemId")
    fun getMenuItemsFromDB(itemId: String): MenuItem?


    @Query("DELETE FROM ${TableConstants.MENU_ITEM}")
    suspend fun deleteAllMenuItemsFromDB()

    @Query("DELETE FROM ${TableConstants.MENU_ITEM} WHERE itemId = :itemId")
    suspend fun deleteMenuItemsByIdFromDB(itemId: String)
}