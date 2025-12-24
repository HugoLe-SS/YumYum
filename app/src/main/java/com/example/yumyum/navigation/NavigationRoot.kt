package com.example.yumyum.navigation

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.design.components.BottomNavBar
import com.example.search.presentation.SearchScreen
import com.example.utilities.AppLogger
import com.example.utilities.navigation.Route
import com.example.yumyum.presentation.Basket.BasketScreen
import com.example.yumyum.presentation.Home.HomeScreen
import com.example.yumyum.presentation.Orders.OrdersScreen
import com.example.yumyum.presentation.RestaurantDetails.RestaurantDetailsScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun NavigationRoot(
    modifier: Modifier
){
    // State to track which tab is selected
    var selectedTab by remember { mutableStateOf<Route>(Route.HomeScreen) }

    // Create separate back stacks for each tab
    val homeBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.HomeScreen::class, Route.HomeScreen.serializer())
                    subclass(Route.SearchScreen::class, Route.SearchScreen.serializer())
                    subclass(Route.RestaurantDetailsScreen::class, Route.RestaurantDetailsScreen.serializer())
                    subclass(Route.GroceryScreen::class, Route.GroceryScreen.serializer())
                    subclass(Route.BasketScreen::class, Route.BasketScreen.serializer())
                    subclass(Route.AccountScreen::class, Route.AccountScreen.serializer())
                    subclass(Route.OrdersScreen::class, Route.OrdersScreen.serializer())
                }
            }
        },
        Route.HomeScreen
    )

    val searchBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.HomeScreen::class, Route.HomeScreen.serializer())
                    subclass(Route.SearchScreen::class, Route.SearchScreen.serializer())
                    subclass(
                        Route.RestaurantDetailsScreen::class,
                        Route.RestaurantDetailsScreen.serializer()
                    )
                    subclass(Route.GroceryScreen::class, Route.GroceryScreen.serializer())
                    subclass(Route.BasketScreen::class, Route.BasketScreen.serializer())
                    subclass(Route.AccountScreen::class, Route.AccountScreen.serializer())
                    subclass(Route.OrdersScreen::class, Route.OrdersScreen.serializer())
                }
            }
        },
        Route.SearchScreen
    )

    val groceryBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.HomeScreen::class, Route.HomeScreen.serializer())
                    subclass(Route.SearchScreen::class, Route.SearchScreen.serializer())
                    subclass(
                        Route.RestaurantDetailsScreen::class,
                        Route.RestaurantDetailsScreen.serializer()
                    )
                    subclass(Route.GroceryScreen::class, Route.GroceryScreen.serializer())
                    subclass(Route.BasketScreen::class, Route.BasketScreen.serializer())
                    subclass(Route.AccountScreen::class, Route.AccountScreen.serializer())
                    subclass(Route.OrdersScreen::class, Route.OrdersScreen.serializer())
                }
            }
        },
        Route.GroceryScreen
    )

    val basketBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.HomeScreen::class, Route.HomeScreen.serializer())
                    subclass(Route.SearchScreen::class, Route.SearchScreen.serializer())
                    subclass(
                        Route.RestaurantDetailsScreen::class,
                        Route.RestaurantDetailsScreen.serializer()
                    )
                    subclass(Route.GroceryScreen::class, Route.GroceryScreen.serializer())
                    subclass(Route.BasketScreen::class, Route.BasketScreen.serializer())
                    subclass(Route.AccountScreen::class, Route.AccountScreen.serializer())
                    subclass(Route.OrdersScreen::class, Route.OrdersScreen.serializer())
                }
            }
        },
        Route.BasketScreen
    )

    val accountBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.HomeScreen::class, Route.HomeScreen.serializer())
                    subclass(Route.SearchScreen::class, Route.SearchScreen.serializer())
                    subclass(
                        Route.RestaurantDetailsScreen::class,
                        Route.RestaurantDetailsScreen.serializer()
                    )
                    subclass(Route.GroceryScreen::class, Route.GroceryScreen.serializer())
                    subclass(Route.BasketScreen::class, Route.BasketScreen.serializer())
                    subclass(Route.AccountScreen::class, Route.AccountScreen.serializer())
                    subclass(Route.OrdersScreen::class, Route.OrdersScreen.serializer())
                }
            }
        },
        Route.AccountScreen
    )

    // Get the current back stack based on selected tab
    val currentBackStack = when (selectedTab) {
        is Route.HomeScreen -> homeBackStack
        is Route.SearchScreen -> searchBackStack
        is Route.GroceryScreen -> groceryBackStack
        is Route.BasketScreen -> basketBackStack
        is Route.AccountScreen -> accountBackStack
        else -> homeBackStack
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            BottomNavBar(
                selectedRoute = selectedTab,
                onNavigateToTab = { route ->
                    selectedTab = route
                }
            )
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = currentBackStack,
            //Global transitions for every screen. You can implement custom transition for each screen if necessary.
            transitionSpec = {
                NavTransitions.slideInFromRight() togetherWith
                        NavTransitions.slideOutToLeft()
            },
            popTransitionSpec = {
                NavTransitions.slideInFromLeft() togetherWith
                        NavTransitions.slideOutToRight()
            },

            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key ->
                when (key) {
                    is Route.HomeScreen -> {
                        NavEntry(key) {
                            HomeScreen(
                                restaurantCardClicked = { restaurantId ->
                                    AppLogger.d(message = "Restaurant car clicked: $restaurantId ")
                                    currentBackStack.add(Route.RestaurantDetailsScreen(restaurantId = restaurantId))

                                },
                                onBasketClick = {
                                    AppLogger.d(message = "Basket clicked from Home")
                                    currentBackStack.add(Route.BasketScreen)
                                }
                            )
                        }
                    }

                    is Route.SearchScreen -> {
                        NavEntry(key) {
                            SearchScreen(
                                restaurantCardClicked = { restaurantId ->
                                    AppLogger.d(message = "Restaurant car clicked: $restaurantId ")
                                    currentBackStack.add(Route.RestaurantDetailsScreen(restaurantId = restaurantId))
                                }
                            )
                        }
                    }

                    is Route.RestaurantDetailsScreen -> {
                        NavEntry(key) {
                            RestaurantDetailsScreen(
                                restaurantId = key.restaurantId,
                                backButtonClicked = {
                                    if (currentBackStack.isNotEmpty()) {
                                        currentBackStack.removeAt(currentBackStack.lastIndex)
                                    }
                                }
                            )
                        }
                    }

                    is Route.GroceryScreen -> {
                        NavEntry(key) {
                            // TODO: Implement GroceryScreen
                            // Placeholder
                        }
                    }

                    is Route.BasketScreen -> {
                        NavEntry(key) {
                            BasketScreen(
                                onBackClick = {
                                    if (currentBackStack.isNotEmpty()) {
                                        currentBackStack.removeAt(currentBackStack.lastIndex)
                                    }
                                },
                                onCheckout = {
                                    // TODO: Navigate to checkout screen when implemented
                                    AppLogger.d(message = "Checkout clicked")
                                }
                            )
                        }
                    }

                    is Route.OrdersScreen -> {
                        NavEntry(key) {
                            OrdersScreen()
                        }
                    }

                    is Route.AccountScreen -> {
                        NavEntry(key) {
                            // TODO: Implement AccountScreen
                            // Placeholder
                        }
                    }

                    else -> error("Unknown NavKey: $key")
                }
            }
        )
    }
}
