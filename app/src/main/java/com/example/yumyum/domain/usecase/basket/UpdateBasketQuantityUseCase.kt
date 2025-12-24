package com.example.yumyum.domain.usecase.basket

import com.example.yumyum.domain.repository.IBasketRepository
import javax.inject.Inject

class UpdateBasketQuantityUseCase @Inject constructor(
    private val basketRepository: IBasketRepository
) {
    suspend operator fun invoke(itemId: String, quantity: Int): Result<Unit> {
        return basketRepository.updateQuantity(itemId, quantity)
    }
}
