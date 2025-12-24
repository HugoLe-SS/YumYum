package com.example.yumyum.presentation.Home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.design.components.CustomizableSearchBar
import com.example.design.components.PullToRefreshPagingColumn
import com.example.design.components.RestaurantListItem
import com.example.design.components.BasketBadge
import com.example.design.ui.theme.AppTheme
import com.example.yumyum.presentation.Home.HomeViewModel
import com.example.yumyum.presentation.Home.DiningType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    restaurantCardClicked: (String) -> Unit,
    onBasketClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val basketItemCount by viewModel.basketItemCount.collectAsStateWithLifecycle()

    val restaurantPagingItems = viewModel.restaurantsPagingFlow.collectAsLazyPagingItems()

    val options = listOf("Delivery", "Pickup")
    val selectedIndex = when (state.currentType) {
        DiningType.Delivery -> 0
        DiningType.Pickup -> 1
    }

    Scaffold (
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar with basket badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YumYum",
                        style = AppTheme.typography.titleLarge,
                        color = AppTheme.colorScheme.onBackground
                    )

                    BasketBadge(
                        itemCount = basketItemCount,
                        onClick = onBasketClick
                    )
                }

//                CustomizableSearchBar(
//                    query = state.searchQuery,
//                    onQueryChange = { viewModel.onSearchQueryChange(it) },
//                    onSearch = { viewModel.onSearch(it) },
//                    searchResults = state.searchResults,
//                    onResultClick = { viewModel.onSearchResultClick(it) },
//                    placeholder = { Text("Search restaurants...") }
//                )

//                SingleChoiceSegmentedButton(
//                    options = options,
//                    selectedIndex = selectedIndex,
//                    onOptionSelected = { index ->
////                        viewModel.onEvent(
////                            ScheduleEvent.SetScheduleType(
////                                if (index == 0) ScheduleType.UPCOMING else ScheduleType.PAST
////                            )
////                        )
//                    },
//                    modifier = Modifier.fillMaxWidth()
//                )
            }
        }
    ){ innerPadding ->
        // Paging List
        PullToRefreshPagingColumn(
            paddingValues = innerPadding,
            items = restaurantPagingItems,
            isRefreshing = restaurantPagingItems.loadState.refresh is LoadState.Loading,
            onRefresh = { restaurantPagingItems.refresh() }
        ) { restaurant ->
            restaurant?.let { restaurant ->
                RestaurantListItem(
                    restaurant,
                    restaurantCardClicked = {
                        restaurantCardClicked(restaurant.restaurantId)
                    }
                )
            }
        }
    }
}

