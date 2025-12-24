# Basket to Firestore Checkout Implementation Guide

## Overview
This guide provides a focused implementation plan for extending the existing Basket functionality to support checkout and OrderDetails persistence to Firestore. The implementation leverages the existing Basket architecture and integrates seamlessly with the current data flow patterns.

## Current State Analysis

### Existing Basket Implementation
- **BasketScreen**: Displays basket items with checkout button
- **BasketViewModel**: Manages basket state and item operations
- **BasketUiState**: Contains basket items, total, and basic loading/error states
- **BasketRepository**: Handles local basket operations
- **BasketLocalDataSource**: Room database operations for basket items

### Missing Components for Checkout
1. **Checkout Use Case**: Business logic for order creation
2. **OrderDetails Remote DataSource**: Firestore operations
3. **BasketViewModel Checkout Methods**: Checkout flow management
4. **Checkout UI Components**: Delivery address, payment, confirmation
5. **OrderDetails Mapping**: Convert basket items to order format

## Implementation Flow

```mermaid
graph TD
    A[BasketScreen] --> B[Checkout Button Click]
    B --> C[Checkout Flow UI]
    C --> D[Delivery Address Input]
    D --> E[Order Confirmation]
    E --> F[BasketViewModel.checkout]
    F --> G[CreateOrderUseCase]
    G --> H[OrderRepository]
    H --> I[OrderDetailsLocalDataSource]
    H --> J[OrderDetailsRemoteDataSource]
    J --> K[Firestore]
    I --> L[Room Database]
    M --> N[Order Success Screen]
    F --> M[Clear Basket]
    N --> O[Orders Screen]
```

## Phase 1: Core Checkout Components

### 1.1 Create OrderDetails Mapper

**File**: `app/src/main/java/com/example/yumyum/data/mapper/OrderDetailsMapper.kt`

```kotlin
package com.example.yumyum.data.mapper

import com.example.datasource.local.entity.MyGeoPoint
import com.example.datasource.local.entity.OrderItem
import com.example.datasource.local.entity.OrdersDetails
import com.example.yumyum.data.dto.OrderDetailsDto
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderDetailsMapper @Inject constructor() {
    
    fun toOrderDetailsDto(
        entity: OrdersDetails,
        createdAt: Timestamp = Timestamp.now(),
        updatedAt: Timestamp = Timestamp.now()
    ): OrderDetailsDto {
        return OrderDetailsDto(
            id = entity.orderId,
            userId = entity.userId,
            restaurantId = entity.restaurantId,
            status = entity.status,
            deliveryFee = entity.deliveryFee,
            totalAmount = entity.totalAmount,
            deliveryLocation = entity.deliveryLocation?.let { 
                GeoPoint(it.latitude, it.longitude) 
            },
            items = entity.items,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
    
    fun toOrdersDetailsEntity(dto: OrderDetailsDto): OrdersDetails {
        return OrdersDetails(
            orderId = dto.id,
            userId = dto.userId,
            restaurantId = dto.restaurantId,
            status = dto.status,
            deliveryFee = dto.deliveryFee,
            totalAmount = dto.totalAmount,
            deliveryLocation = dto.deliveryLocation?.let { 
                MyGeoPoint(it.latitude, it.longitude) 
            },
            items = dto.items
        )
    }
    
    fun basketItemsToOrderItems(basketItems: List<com.example.datasource.local.entity.BasketItem>): List<OrderItem> {
        return basketItems.map { basketItem ->
            OrderItem(
                itemId = basketItem.itemId,
                name = basketItem.name,
                price = basketItem.price,
                quantity = basketItem.quantity
            )
        }
    }
}
```

### 1.2 Create OrderDetails Remote DataSource

**File**: `datasource/src/main/java/com/example/datasource/local/RoomDB/datasource/Order/OrderDetailsRemoteDataSource.kt`

```kotlin
package com.example.datasource.local.RoomDB.datasource.Order

import com.example.yumyum.data.dto.OrderDetailsDto
import kotlinx.coroutines.flow.Flow

interface OrderDetailsRemoteDataSource {
    suspend fun createOrder(order: OrderDetailsDto): Result<String>
    suspend fun getOrdersByUserId(userId: String): Result<List<OrderDetailsDto>>
    suspend fun getOrderById(orderId: String): Result<OrderDetailsDto?>
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit>
    suspend fun deleteOrder(orderId: String): Result<Unit>
    fun observeOrdersByUserId(userId: String): Flow<List<OrderDetailsDto>>
}
```

**File**: `datasource/src/main/java/com/example/datasource/local/RoomDB/datasource/Order/OrderDetailsRemoteDataSourceImpl.kt`

```kotlin
package com.example.datasource.local.RoomDB.datasource.Order

import com.example.utilities.AppLogger
import com.example.yumyum.data.dto.OrderDetailsDto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderDetailsRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderDetailsRemoteDataSource {
    
    companion object {
        private const val ORDERS_COLLECTION = "orders"
        private const val TAG = "OrderDetailsRemoteDS"
    }
    
    override suspend fun createOrder(order: OrderDetailsDto): Result<String> {
        return try {
            val documentReference = firestore.collection(ORDERS_COLLECTION)
                .add(order)
                .await()
            
            AppLogger.d(TAG, "Order created with ID: ${documentReference.id}")
            Result.success(documentReference.id)
        } catch (e: Exception) {
            AppLogger.e(TAG, "Error creating order: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun getOrdersByUserId(userId: String): Result<List<OrderDetailsDto>> {
        return try {
            val snapshot = firestore.collection(ORDERS_COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val orders = snapshot.documents.mapNotNull { document ->
                document.toObject(OrderDetailsDto::class.java)?.copy(id = document.id)
            }
            
            Result.success(orders)
        } catch (e: Exception) {
            AppLogger.e(TAG, "Error getting orders for user $userId: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun getOrderById(orderId: String): Result<OrderDetailsDto?> {
        return try {
            val document = firestore.collection(ORDERS_COLLECTION)
                .document(orderId)
                .get()
                .await()
            
            val order = if (document.exists()) {
                document.toObject(OrderDetailsDto::class.java)?.copy(id = document.id)
            } else null
            
            Result.success(order)
        } catch (e: Exception) {
            AppLogger.e(TAG, "Error getting order $orderId: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> {
        return try {
            firestore.collection(ORDERS_COLLECTION)
                .document(orderId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to com.google.firebase.Timestamp.now()
                    )
                )
                .await()
            
            AppLogger.d(TAG, "Order $orderId status updated to: $status")
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.e(TAG, "Error updating order status: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun deleteOrder(orderId: String): Result<Unit> {
        return try {
            firestore.collection(ORDERS_COLLECTION)
                .document(orderId)
                .delete()
                .await()
            
            AppLogger.d(TAG, "Order $orderId deleted")
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.e(TAG, "Error deleting order $orderId: ${e.message}")
            Result.failure(e)
        }
    }
    
    override fun observeOrdersByUserId(userId: String): Flow<List<OrderDetailsDto>> = callbackFlow {
        val listener = firestore.collection(ORDERS_COLLECTION)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    AppLogger.e(TAG, "Error listening to orders: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                val orders = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(OrderDetailsDto::class.java)?.copy(id = document.id)
                } ?: emptyList()
                
                trySend(orders)
            }
        
        awaitClose { listener.remove() }
    }
}
```

### 1.3 Create OrderDetails Remote DataSource Module

**File**: `datasource/src/main/java/com/example/datasource/di/datasource/OrderDetailsRemoteDataSourceModule.kt`

```kotlin
package com.example.datasource.di.datasource

import com.example.datasource.local.RoomDB.datasource.Order.OrderDetailsRemoteDataSource
import com.example.datasource.local.RoomDB.datasource.Order.OrderDetailsRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OrderDetailsRemoteDataSourceModule {
    @Binds
    @Singleton
    abstract fun bindOrderDetailsRemoteDataSource(
        orderDetailsRemoteDataSourceImpl: OrderDetailsRemoteDataSourceImpl
    ): OrderDetailsRemoteDataSource
}
```

## Phase 2: Business Logic Layer

### 2.1 Complete Order Repository Implementation

**File**: `app/src/main/java/com/example/yumyum/data/repository/OrderRepositoryImpl.kt`

```kotlin
package com.example.yumyum.data.repository

import com.example.datasource.local.RoomDB.datasource.Order.OrderDetailsLocalDataSource
import com.example.datasource.local.RoomDB.datasource.Order.OrderDetailsRemoteDataSource
import com.example.datasource.local.entity.OrdersDetails
import com.example.yumyum.data.dto.OrderDetailsDto
import com.example.yumyum.data.mapper.OrderDetailsMapper
import com.example.yumyum.domain.repository.IOrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val localDataSource: OrderDetailsLocalDataSource,
    private val remoteDataSource: OrderDetailsRemoteDataSource,
    private val mapper: OrderDetailsMapper
) : IOrderRepository {
    
    override fun getOrdersDetails(): Flow<List<OrdersDetails>> {
        // For now, return local data. In a full implementation, 
        // this would sync with remote data
        return localDataSource.getOrdersDetailsFromDB()
    }
    
    override fun getOrderDetailsById(orderId: String): Flow<OrdersDetails?> {
        // For now, return local data. In a full implementation, 
        // this would sync with remote data
        return kotlinx.coroutines.flow.flow {
            emit(localDataSource.getOrderDetailsByIdFromDB(orderId))
        }
    }
    
    suspend fun createOrder(
        userId: String,
        restaurantId: String,
        items: List<com.example.datasource.local.entity.BasketItem>,
        deliveryLocation: com.example.datasource.local.entity.MyGeoPoint,
        deliveryFee: Double = 2.99
    ): Result<String> {
        return try {
            // Convert basket items to order items
            val orderItems = mapper.basketItemsToOrderItems(items)
            
            // Calculate total amount
            val itemsTotal = items.sumOf { it.price * it.quantity }
            val totalAmount = itemsTotal + deliveryFee
            
            // Create order entity for local storage
            val orderId = java.util.UUID.randomUUID().toString()
            val orderEntity = OrdersDetails(
                orderId = orderId,
                userId = userId,
                restaurantId = restaurantId,
                status = "pending",
                deliveryFee = deliveryFee,
                totalAmount = totalAmount,
                deliveryLocation = deliveryLocation,
                items = orderItems
            )
            
            // Save to local database first
            localDataSource.insertOrdersDetailsInDB(orderEntity)
            
            // Convert to DTO for Firestore
            val orderDto = mapper.toOrderDetailsDto(orderEntity)
            
            // Save to Firestore
            val result = remoteDataSource.createOrder(orderDto)
            
            result.onSuccess { firestoreOrderId ->
                // Update local entity with Firestore document ID
                val updatedEntity = orderEntity.copy(orderId = firestoreOrderId)
                localDataSource.insertOrdersDetailsInDB(updatedEntity)
            }
            
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncOrdersFromRemote(userId: String): Result<Unit> {
        return try {
            val remoteOrders = remoteDataSource.getOrdersByUserId(userId)
            remoteOrders.onSuccess { orders ->
                orders.forEach { orderDto ->
                    val orderEntity = mapper.toOrdersDetailsEntity(orderDto)
                    localDataSource.insertOrdersDetailsInDB(orderEntity)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### 2.2 Create Checkout Use Case

**File**: `app/src/main/java/com/example/yumyum/domain/usecase/CreateOrderUseCase.kt`

```kotlin
package com.example.yumyum.domain.usecase

import com.example.datasource.local.entity.BasketItem
import com.example.datasource.local.entity.MyGeoPoint
import com.example.yumyum.data.repository.OrderRepositoryImpl
import com.example.yumyum.domain.repository.IBasketRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CreateOrderUseCase @Inject constructor(
    private val orderRepository: OrderRepositoryImpl,
    private val basketRepository: IBasketRepository
) {
    suspend operator fun invoke(
        userId: String,
        deliveryLocation: MyGeoPoint,
        deliveryFee: Double = 2.99
    ): Result<String> {
        return try {
            // Get current basket items
            val basketItems = basketRepository.getAllBasketItems().first()
            
            if (basketItems.isEmpty()) {
                return Result.failure(Exception("Basket is empty"))
            }
            
            // Get restaurant ID (assuming all items are from same restaurant)
            val restaurantId = basketItems.first().restaurantId
            
            // Create order
            val result = orderRepository.createOrder(
                userId = userId,
                restaurantId = restaurantId,
                items = basketItems,
                deliveryLocation = deliveryLocation,
                deliveryFee = deliveryFee
            )
            
            // Clear basket on successful order creation
            result.onSuccess {
                basketRepository.clearBasket()
            }
            
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### 2.3 Create DI Module for Checkout Use Case

**File**: `app/src/main/java/com/example/yumyum/di/CheckoutUseCaseModule.kt`

```kotlin
package com.example.yumyum.di

import com.example.yumyum.domain.usecase.CreateOrderUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CheckoutUseCaseModule {
    
    @Provides
    @Singleton
    fun provideCreateOrderUseCase(
        orderRepository: com.example.yumyum.data.repository.OrderRepositoryImpl,
        basketRepository: com.example.yumyum.domain.repository.IBasketRepository
    ): CreateOrderUseCase {
        return CreateOrderUseCase(orderRepository, basketRepository)
    }
}
```

## Phase 3: UI Layer Implementation

### 3.1 Update BasketUiState

**File**: `app/src/main/java/com/example/yumyum/presentation/Basket/BasketUiState.kt`

```kotlin
package com.example.yumyum.presentation.Basket

import com.example.datasource.local.entity.BasketItem

data class BasketUiState(
    val items: List<BasketItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val itemCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    // Checkout related states
    val isCheckingOut: Boolean = false,
    val checkoutError: String? = null,
    val checkoutSuccess: Boolean = false,
    val orderId: String? = null
)
```

### 3.2 Update BasketViewModel with Checkout Functionality

**File**: `app/src/main/java/com/example/yumyum/presentation/Basket/BasketViewModel.kt`

```kotlin
package com.example.yumyum.presentation.Basket

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datasource.local.entity.MyGeoPoint
import com.example.yumyum.domain.usecase.CreateOrderUseCase
import com.example.yumyum.domain.usecase.basket.GetBasketItemsUseCase
import com.example.yumyum.domain.usecase.basket.GetBasketTotalUseCase
import com.example.yumyum.domain.usecase.basket.RemoveFromBasketUseCase
import com.example.yumyum.domain.usecase.basket.UpdateBasketQuantityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BasketViewModel @Inject constructor(
    private val getBasketItemsUseCase: GetBasketItemsUseCase,
    private val updateBasketQuantityUseCase: UpdateBasketQuantityUseCase,
    private val removeFromBasketUseCase: RemoveFromBasketUseCase,
    private val getBasketTotalUseCase: GetBasketTotalUseCase,
    private val createOrderUseCase: CreateOrderUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "BasketViewModel"
    }

    private val _state = MutableStateFlow(BasketUiState())
    val state: StateFlow<BasketUiState> = _state.asStateFlow()

    init {
        observeBasket()
    }

    private fun observeBasket() {
        viewModelScope.launch {
            combine(
                getBasketItemsUseCase(),
                getBasketTotalUseCase()
            ) { items, total ->
                BasketUiState(
                    items = items,
                    totalAmount = total,
                    itemCount = items.sumOf { item -> item.quantity }
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun checkout(deliveryLocation: MyGeoPoint, userId: String) {
        viewModelScope.launch {
            _state.update { 
                it.copy(
                    isCheckingOut = true,
                    checkoutError = null,
                    checkoutSuccess = false
                ) 
            }

            val result = createOrderUseCase(
                userId = userId,
                deliveryLocation = deliveryLocation
            )

            result.onSuccess { orderId ->
                Log.d(TAG, "Order created successfully: $orderId")
                _state.update { 
                    it.copy(
                        isCheckingOut = false,
                        checkoutSuccess = true,
                        orderId = orderId
                    ) 
                }
            }.onFailure { error ->
                Log.e(TAG, "Error creating order: ${error.message}")
                _state.update { 
                    it.copy(
                        isCheckingOut = false,
                        checkoutError = error.message
                    ) 
                }
            }
        }
    }

    fun clearCheckoutState() {
        _state.update { 
            it.copy(
                checkoutSuccess = false,
                checkoutError = null,
                orderId = null
            ) 
        }
    }

    fun updateQuantity(itemId: String, newQuantity: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val result = updateBasketQuantityUseCase(itemId, newQuantity)

            result.onSuccess {
                Log.d(TAG, "Quantity updated successfully")
            }.onFailure { error ->
                Log.e(TAG, "Error updating quantity: ${error.message}")
                _state.update { it.copy(error = error.message) }
            }

            _state.update { it.copy(isLoading = false) }
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val result = removeFromBasketUseCase(itemId)

            result.onSuccess {
                Log.d(TAG, "Item removed successfully")
            }.onFailure { error ->
                Log.e(TAG, "Error removing item: ${error.message}")
                _state.update { it.copy(error = error.message) }
            }

            _state.update { it.copy(isLoading = false) }
        }
    }

    fun incrementQuantity(itemId: String) {
        val currentItem = _state.value.items.find { it.itemId == itemId }
        currentItem?.let {
            updateQuantity(itemId, it.quantity + 1)
        }
    }

    fun decrementQuantity(itemId: String) {
        val currentItem = _state.value.items.find { it.itemId == itemId }
        currentItem?.let {
            if (it.quantity > 1) {
                updateQuantity(itemId, it.quantity - 1)
            } else {
                removeItem(itemId)
            }
        }
    }
}
```

### 3.3 Create Checkout Flow Components

**File**: `app/src/main/java/com/example/yumyum/presentation/Basket/CheckoutScreen.kt`

```kotlin
package com.example.yumyum.presentation.Basket

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.design.components.CenterTopAppBar
import com.example.design.ui.theme.AppTheme
import com.google.android.gms.maps.model.LatLng

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    onCheckoutSuccess: (orderId: String) -> Unit,
    viewModel: BasketViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var deliveryLocation by remember { mutableStateOf<LatLng?>(null) }
    var showLocationPicker by remember { mutableStateOf(false) }

    // Handle checkout success
    LaunchedEffect(state.checkoutSuccess) {
        if (state.checkoutSuccess && state.orderId != null) {
            onCheckoutSuccess(state.orderId!!)
            viewModel.clearCheckoutState()
        }
    }

    Scaffold(
        topBar = {
            CenterTopAppBar(
                title = {
                    Text(
                        text = "Checkout",
                        style = AppTheme.typography.titleNormal,
                        color = AppTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "←",
                            style = AppTheme.typography.titleNormal,
                            color = AppTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Order Summary
            OrderSummarySection(
                items = state.items,
                totalAmount = state.totalAmount,
                deliveryFee = 2.99
            )

            // Delivery Location
            DeliveryLocationSection(
                deliveryLocation = deliveryLocation,
                onLocationClick = { showLocationPicker = true }
            )

            // Checkout Error
            state.checkoutError?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AppTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        style = AppTheme.typography.labelNormal,
                        color = AppTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Checkout Button
            Button(
                onClick = {
                    deliveryLocation?.let { location ->
                        val geoPoint = com.example.datasource.local.entity.MyGeoPoint(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        // TODO: Get actual user ID from auth
                        viewModel.checkout(geoPoint, "user_id_placeholder")
                    }
                },
                enabled = !state.isCheckingOut && deliveryLocation != null && state.items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isCheckingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AppTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Place Order • $${String.format("%.2f", state.totalAmount + 2.99)}",
                        style = AppTheme.typography.labelNormal,
                        color = AppTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }

    // Location Picker Dialog (simplified)
    if (showLocationPicker) {
        AlertDialog(
            onDismissRequest = { showLocationPicker = false },
            title = {
                Text("Select Delivery Location")
            },
            text = {
                Text("Location picker would be implemented here. For now, using default location.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deliveryLocation = LatLng(37.7749, -122.4194) // San Francisco
                        showLocationPicker = false
                    }
                ) {
                    Text("Use Default Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun OrderSummarySection(
    items: List<com.example.datasource.local.entity.BasketItem>,
    totalAmount: Double,
    deliveryFee: Double
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Order Summary",
                style = AppTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}x ${item.name}",
                        style = AppTheme.typography.labelNormal
                    )
                    Text(
                        text = "$${String.format("%.2f", item.price * item.quantity)}",
                        style = AppTheme.typography.labelNormal
                    )
                }
            }
            
            Divider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Subtotal",
                    style = AppTheme.typography.labelNormal
                )
                Text(
                    text = "$${String.format("%.2f", totalAmount)}",
                    style = AppTheme.typography.labelNormal
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Delivery Fee",
                    style = AppTheme.typography.labelNormal
                )
                Text(
                    text = "$${String.format("%.2f", deliveryFee)}",
                    style = AppTheme.typography.labelNormal
                )
            }
            
            Divider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total",
                    style = AppTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$${String.format("%.2f", totalAmount + deliveryFee)}",
                    style = AppTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DeliveryLocationSection(
    deliveryLocation: LatLng?,
    onLocationClick: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Delivery Location",
                style = AppTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (deliveryLocation != null) {
                Text(
                    text = "Selected: ${deliveryLocation.latitude}, ${deliveryLocation.longitude}",
                    style = AppTheme.typography.labelNormal
                )
            } else {
                Text(
                    text = "No location selected",
                    style = AppTheme.typography.labelNormal,
                    color = AppTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onLocationClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (deliveryLocation != null) "Change Location" else "Select Location",
                    style = AppTheme.typography.labelNormal,
                    color = AppTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
```

### 3.4 Create Order Success Screen

**File**: `app/src/main/java/com/example/yumyum/presentation/Basket/OrderSuccessScreen.kt`

```kotlin
package com.example.yumyum.presentation.Basket

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.design.components.CenterTopAppBar
import com.example.design.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSuccessScreen(
    orderId: String,
    onViewOrders: () -> Unit,
    onBackToHome: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterTopAppBar(
                title = {
                    Text(
                        text = "Order Confirmed",
                        style = AppTheme.typography.titleNormal,
                        color = AppTheme.colorScheme.onBackground
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Success Icon (simplified)
            Text(
                text = "✓",
                style = AppTheme.typography.displayLarge,
                color = AppTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
            
            // Success Message
            Text(
                text = "Order Placed Successfully!",
                style = AppTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            // Order ID
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Order ID",
                        style = AppTheme.typography.labelSmall,
                        color = AppTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = orderId,
                        style = AppTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Delivery Information
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Delivery Information",
                        style = AppTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Estimated delivery time: 30-45 minutes",
                        style = AppTheme.typography.labelNormal
                    )
                    
                    Text(
                        text = "You'll receive updates on your order status",
                        style = AppTheme.typography.labelSmall,
                        color = AppTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onViewOrders,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View My Orders",
                        style = AppTheme.typography.labelNormal,
                        color = AppTheme.colorScheme.onPrimary
                    )
                }
                
                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Back to Home",
                        style = AppTheme.typography.labelNormal,
                        color = AppTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
```

### 3.5 Update BasketScreen to Handle Checkout Flow

**File**: `app/src/main/java/com/example/yumyum/presentation/Basket/BasketScreen.kt` (Updated)

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketScreen(
    onBackClick: () -> Unit,
    onCheckout: () -> Unit,
    viewModel: BasketViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterTopAppBar(
                title = {
                    Text(
                        text = "My Basket",
                        style = AppTheme.typography.titleNormal,
                        color = AppTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "←",
                            style = AppTheme.typography.titleNormal,
                            color = AppTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                BasketBottomBar(
                    totalAmount = state.totalAmount,
                    onCheckout = onCheckout,
                    isCheckingOut = state.isCheckingOut
                )
            }
        }
    ) { paddingValues ->
        if (state.items.isEmpty()) {
            EmptyBasketContent(paddingValues)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = state.items,
                    key = { it.itemId }
                ) { item ->
                    BasketItemCard(
                        item = item,
                        onIncrement = { viewModel.incrementQuantity(item.itemId) },
                        onDecrement = { viewModel.decrementQuantity(item.itemId) },
                        onRemove = { viewModel.removeItem(item.itemId) }
                    )
                }
            }
        }
    }
}

@Composable
fun BasketBottomBar(
    totalAmount: Double,
    onCheckout: () -> Unit,
    isCheckingOut: Boolean = false
) {
    Surface(
        shadowElevation = 8.dp,
        color = AppTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Total",
                    style = AppTheme.typography.labelSmall,
                    color = AppTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "$${String.format("%.2f", totalAmount)}",
                    style = AppTheme.typography.titleLarge,
                    color = AppTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onCheckout,
                enabled = !isCheckingOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colorScheme.primary
                )
            ) {
                if (isCheckingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AppTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Checkout",
                        style = AppTheme.typography.labelNormal,
                        color = AppTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
```

## Phase 4: Navigation Integration

### 4.1 Update Navigation to Include Checkout Flow

The navigation would need to be updated to include the new checkout screens. This would typically be done in the NavigationRoot.kt file to include:

- CheckoutScreen route
- OrderSuccessScreen route
- Proper navigation between screens

## Phase 5: Testing Strategy

### 5.1 Unit Tests

**BasketViewModel Tests**:
- Test checkout functionality with valid data
- Test checkout error handling
- Test state management during checkout

**CreateOrderUseCase Tests**:
- Test order creation with valid basket items
- Test empty basket handling
- Test repository integration

**OrderDetailsMapper Tests**:
- Test entity to DTO conversion
- Test DTO to entity conversion
- Test basket items to order items conversion

### 5.2 Integration Tests

**Repository Tests**:
- Test dual-write to local and remote
- Test offline behavior
- Test sync functionality

**Remote DataSource Tests**:
- Test Firestore operations
- Test error handling
- Test real-time listeners

## Phase 6: Error Handling & Edge Cases

### 6.1 Network Error Handling
- Implement retry mechanisms for failed Firestore operations
- Provide offline queue for order creation when network is unavailable
- Show appropriate error messages to users

### 6.2 Data Validation
- Validate basket items before checkout
- Ensure delivery location is provided
- Validate user authentication state

### 6.3 Edge Cases
- Handle empty basket during checkout
- Handle concurrent checkout attempts
- Handle app crashes during checkout process

## Phase 7: Security Considerations

### 7.1 Firebase Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /orders/{orderId} {
      allow read, write: if request.auth != null && 
        request.auth.uid == resource.data.userId;
      allow create: if request.auth != null && 
        request.auth.uid == request.resource.data.userId;
    }
  }
}
```

### 7.2 Data Validation
- Validate order data on the server side
- Implement proper input sanitization
- Ensure user can only access their own orders

## Implementation Priority

1. **High Priority**: Core checkout flow (mapper, use case, ViewModel)
2. **Medium Priority**: UI components and navigation
3. **Low Priority**: Advanced features like real-time updates, offline queue

This implementation guide provides a complete path from the existing Basket implementation to a fully functional checkout system with Firestore persistence, following the existing architectural patterns in the YumYum app.