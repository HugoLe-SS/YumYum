package com.example.search.domain.repository

import androidx.paging.PagingData
import com.example.datasource.local.entity.RestaurantDetails
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun searchRestaurants(query: String): Flow<PagingData<RestaurantDetails>>
}