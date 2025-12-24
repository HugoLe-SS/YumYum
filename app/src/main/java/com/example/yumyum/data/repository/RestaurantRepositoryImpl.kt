package com.example.yumyum.data.repository

import com.example.datasource.local.entity.RestaurantDetails
import com.example.utilities.AppError
import com.example.utilities.AppLogger
import com.example.utilities.AppUtilities.toAppError
import com.example.utilities.Resource
import com.example.yumyum.data.dto.RestaurantDetailsDto
import com.example.yumyum.data.mapper.toRestaurantDetails
import com.example.yumyum.domain.repository.IRestaurantRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RestaurantRepositoryImplementation @Inject constructor(
    private val firestore: FirebaseFirestore
) : IRestaurantRepository {
    override fun getRestaurants(): Flow<Resource<List<RestaurantDetails>, AppError>> = flow{
        AppLogger.d(message = "Inside getRestaurants")

        try {
            val snapshot = firestore.collection("restaurants")
                .get()
                .await()

            val restaurants = snapshot.documents.mapNotNull { doc ->
                doc.toObject(RestaurantDetailsDto::class.java)
                    ?.toRestaurantDetails(doc.id)
            }

            // Save to Room

            (Resource.Success(restaurants))

        } catch (e: Exception) {
            emit(Resource.Error(e.toAppError()))
        }

    }
}