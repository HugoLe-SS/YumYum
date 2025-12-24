package com.example.yumyum.domain.usecase.basket

import com.example.yumyum.domain.repository.IBasketRepository
import javax.inject.Inject

class RemoveFromBasketUseCase @Inject constructor(
    private val basketRepository: IBasketRepository
) {
    suspend operator fun invoke(itemId: String): Result<Unit> {
        return basketRepository.removeFromBasket(itemId)
    }
}
