package com.example.utilities.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable



sealed interface Route: NavKey {

    @Serializable
    data object HomeScreen : Route, NavKey

    @Serializable
    data object SearchScreen : Route, NavKey

    @Serializable
    data object OrdersScreen : Route, NavKey

    @Serializable
    data class RestaurantDetailsScreen(val restaurantId: String) : Route, NavKey

    @Serializable
    data object GroceryScreen : Route, NavKey

    @Serializable
    data object BasketScreen : Route, NavKey

    @Serializable
    data object AccountScreen : Route, NavKey

//
//    @Serializable
//    data class StandingsDetailsScreen(val constructorClickInfo: ConstructorClickInfo?= null , val driverClickInfo: DriverClickInfo?= null) : Route, NavKey
}