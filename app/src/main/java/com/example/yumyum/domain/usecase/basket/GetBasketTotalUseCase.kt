package com.example.yumyum.domain.usecase.basket

import com.example.yumyum.domain.repository.IBasketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBasketTotalUseCase @Inject constructor(
    private val basketRepository: IBasketRepository
) {
    operator fun invoke(): Flow<Double> {
        return basketRepository.getBasketTotal()
    }
}
