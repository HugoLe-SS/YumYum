package com.example.datasource.local.RoomDB.datasource.Order

import com.example.datasource.local.entity.OrdersDetails
import com.example.yumyum.data.dto.OrderDetailsDto
import kotlinx.coroutines.flow.Flow

interface OrderDetailsRemoteDataSource {
    suspend fun createOrder(order: OrdersDetails): Result<String>
    suspend fun getOrdersByUserId(userId: String): Result<List<OrdersDetails>>
    suspend fun getOrderById(orderId: String): Result<OrdersDetails?>
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit>
    suspend fun deleteOrder(orderId: String): Result<Unit>
    fun observeOrdersByUserId(userId: String): Flow<List<OrdersDetails>>
}