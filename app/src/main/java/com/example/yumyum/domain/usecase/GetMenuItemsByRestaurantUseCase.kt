package com.example.yumyum.domain.usecase

import com.example.datasource.local.entity.MenuItem
import com.example.utilities.AppError
import com.example.utilities.Resource
import com.example.yumyum.domain.repository.IMenuRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMenuItemsByRestaurantUseCase @Inject constructor(
    private val menuRepository: IMenuRepository
) {
    suspend operator fun invoke(restaurantId: String): Flow<Resource<List<MenuItem>, AppError>> {
        return menuRepository.getMenuItemsByRestaurantId(restaurantId)
    }
}
