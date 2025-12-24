package com.example.yumyum.domain.usecase.basket

import com.example.datasource.local.entity.BasketItem
import com.example.yumyum.domain.repository.IBasketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBasketItemsUseCase @Inject constructor(
    private val basketRepository: IBasketRepository
) {
    operator fun invoke(): Flow<List<BasketItem>> {
        return basketRepository.getAllBasketItems()
    }

    fun getByRestaurant(restaurantId: String): Flow<List<BasketItem>> {
        return basketRepository.getBasketItemsByRestaurant(restaurantId)
    }
}
