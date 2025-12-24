package com.example.search.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.datasource.local.entity.RestaurantDetails
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RestaurantSearchPagingSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val query: String
) : PagingSource<DocumentSnapshot, RestaurantDetails>() {

    override suspend fun load(
        params: LoadParams<DocumentSnapshot>
    ): LoadResult<DocumentSnapshot, RestaurantDetails> {
        return try {
            val pageSize = params.loadSize

            var firestoreQuery = firestore.collection("restaurants")
                .orderBy("name")
                .limit(pageSize.toLong())

            if (query.isNotBlank()) {
                firestoreQuery = firestoreQuery
                    .startAt(query)
                    .endAt(query + "\uf8ff")
            }

            val currentPage = params.key?.let {
                firestoreQuery.startAfter(it)
            } ?: firestoreQuery

            val snapshot = currentPage.get().await()

            val data = snapshot.documents.mapNotNull { doc ->
                doc.toRestaurantDetails() // mapper
            }

            LoadResult.Page(
                data = data,
                prevKey = null,
                nextKey = snapshot.documents.lastOrNull()
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<DocumentSnapshot, RestaurantDetails>): DocumentSnapshot? {
        return null
    }
}