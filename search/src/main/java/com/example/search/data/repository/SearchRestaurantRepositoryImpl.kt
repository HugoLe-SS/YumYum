package com.example.search.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.datasource.local.entity.RestaurantDetails
import com.example.search.data.paging.RestaurantSearchPagingSource
import com.example.search.domain.repository.SearchRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore

): SearchRepository {
    override fun searchRestaurants(query: String): Flow<PagingData<RestaurantDetails>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                RestaurantSearchPagingSource(firestore, query)
            }
        ).flow.flowOn(Dispatchers.IO)
    }
}