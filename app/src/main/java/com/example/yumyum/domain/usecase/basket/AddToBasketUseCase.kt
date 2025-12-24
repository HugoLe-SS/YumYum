package com.example.yumyum.domain.usecase.basket

import com.example.datasource.local.entity.BasketItem
import com.example.datasource.local.entity.MenuItem
import com.example.yumyum.domain.repository.IBasketRepository
import javax.inject.Inject

class AddToBasketUseCase @Inject constructor(
    private val basketRepository: IBasketRepository
) {
    suspend operator fun invoke(
        menuItem: MenuItem,
        restaurantId: String,
        quantity: Int = 1
    ): Result<Unit> {
        val basketItem = BasketItem(
            itemId = menuItem.itemId,
            restaurantId = restaurantId,
            name = menuItem.name,
            description = menuItem.description,
            price = menuItem.price,
            imageUrl = menuItem.imageUrl,
            quantity = quantity
        )

        return basketRepository.addToBasket(basketItem)
    }
}
