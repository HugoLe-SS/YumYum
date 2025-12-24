package com.example.datasource.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.datasource.local.RoomDB.TableConstants
import com.example.datasource.local.entity.RestaurantDetails

@Dao
interface RestaurantDetailsDao: BaseDao<RestaurantDetails> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRestaurantDetailsInDB(restaurantDetails: RestaurantDetails)

    @Query("SELECT * FROM restaurant_details")
    fun getAllRestaurants(): Flow<List<RestaurantDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurants(restaurants: List<RestaurantDetails>)

    @Query("SELECT * FROM ${TableConstants.RESTAURANT_DETAILS} WHERE restaurantId = :restaurantId")
    fun getRestaurantDetailsFromDB(restaurantId: String): RestaurantDetails?


    @Query("DELETE FROM ${TableConstants.RESTAURANT_DETAILS}")
    fun deleteAllRestaurantDetailsFromDB()
}

