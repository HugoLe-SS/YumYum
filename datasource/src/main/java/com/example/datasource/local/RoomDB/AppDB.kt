package com.example.datasource.local.RoomDB

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.datasource.dao.BasketDao
import com.example.datasource.dao.MenuItemDao
import com.example.datasource.dao.OrdersDetailsDao
import com.example.datasource.dao.RestaurantDetailsDao
import com.example.datasource.local.converter.Converters
import com.example.datasource.local.entity.BasketItem
import com.example.datasource.local.entity.MenuItem
import com.example.datasource.local.entity.OrdersDetails
import com.example.datasource.local.entity.RestaurantDetails


@Database(entities =
    [
        RestaurantDetails::class, OrdersDetails::class, MenuItem::class, BasketItem::class
    ],
    version = 2,
    exportSchema = false)

@TypeConverters(Converters::class)
abstract class AppDB : RoomDatabase() {

    abstract fun getRestaurantDetailsDao(): RestaurantDetailsDao
    abstract fun getOrderDetailsDao(): OrdersDetailsDao
    abstract fun getMenuItemDao(): MenuItemDao
    abstract fun getBasketDao(): BasketDao

    companion object{

        @Volatile
        private var instance: AppDB? = null

        fun getDatabase(context: Context): AppDB {
            return instance ?: synchronized(this){
                instance ?: buildDatabase(context).also {
                    instance = it
                }
            }
        }

        private fun buildDatabase(context: Context): AppDB {
            return Room.databaseBuilder(context, AppDB::class.java, TableConstants.APP_DB_NAME)
                .fallbackToDestructiveMigrationFrom(true)
                .allowMainThreadQueries()
                .build()
        }

        fun destroyDataBase(){
            instance = null
        }

    }

}

object TableConstants {
    const val APP_DB_NAME = "YumYum_Database"

    const val MENU_ITEM = "menu_item"
    const val ORDER_DETAILS = "order_details"
    const val RESTAURANT_DETAILS = "restaurant_details"
    const val BASKET_ITEMS = "basket_items"
}