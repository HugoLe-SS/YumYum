package com.example.datasource.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.datasource.local.RoomDB.TableConstants
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = TableConstants.BASKET_ITEMS)
data class BasketItem(
    @PrimaryKey(autoGenerate = false)
    val itemId: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)
