# Navigation 3 Bottom Navigation Implementation Guide

## Overview

This guide explains how to implement bottom navigation with Navigation 3 (androidx.navigation3) in
your Jetpack Compose app with proper multi-backstack support.

## Key Concepts

### Navigation 3 vs Navigation 2

**Navigation 3** is fundamentally different from the traditional Jetpack Navigation (Navigation 2):

1. **No NavController**: Navigation 3 doesn't use `NavController`. Instead, you directly manage a
   `NavBackStack`.
2. **Direct Back Stack Management**: Navigation is as simple as adding/removing items from a list.
3. **Multiple Back Stacks**: Each tab can have its own `NavBackStack`, preserving navigation state
   when switching tabs.

## Implementation

### 1. Updated `BottomNavBar` Component

The `BottomNavBar` now accepts:

- `selectedRoute: Route` - The currently selected tab route
- `onNavigateToTab: (Route) -> Unit` - Callback for tab navigation

```kotlin
@Composable
fun BottomNavBar(
    selectedRoute: Route,
    onNavigateToTab: (Route) -> Unit
) {
    val bottomNavItems = listOf(
        BottomNavItem(label = stringResource(R.string.home), icon = R.drawable.ic_home, screen = Route.HomeScreen),
        // ... other tabs
    )
    
    NavigationBar {
        bottomNavItems.forEach { item ->
            val isSelected = selectedRoute::class == item.screen::class
            
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        onNavigateToTab(item.screen)
                    }
                },
                icon = { /* ... */ },
                label = { /* ... */ }
            )
        }
    }
}
```

### 2. Multi-BackStack Navigation in `NavigationRoot`

The key pattern is:

1. **Create Separate Back Stacks for Each Tab**
   ```kotlin
   val homeBackStack = rememberNavBackStack(
       configuration = SavedStateConfiguration { /* ... */ },
       Route.HomeScreen
   )
   
   val searchBackStack = rememberNavBackStack(
       configuration = SavedStateConfiguration { /* ... */ },
       Route.SearchScreen
   )
   // ... repeat for each tab
   ```

2. **Track Selected Tab**
   ```kotlin
   var selectedTab by remember { mutableStateOf<Route>(Route.HomeScreen) }
   ```

3. **Switch Between Back Stacks**
   ```kotlin
   val currentBackStack = when (selectedTab) {
       is Route.HomeScreen -> homeBackStack
       is Route.SearchScreen -> searchBackStack
       // ... etc
       else -> homeBackStack
   }
   ```

4. **Pass to Both BottomNavBar and NavDisplay**
   ```kotlin
   Scaffold(
       bottomBar = {
           BottomNavBar(
               selectedRoute = selectedTab,
               onNavigateToTab = { route -> selectedTab = route }
           )
       }
   ) { innerPadding ->
       NavDisplay(
           backStack = currentBackStack,
           // ... other params
       )
   }
   ```

## Benefits

### ✅ Independent Back Stacks

Each tab maintains its own navigation history. Users can:

- Navigate deep into Tab A
- Switch to Tab B
- Switch back to Tab A and find themselves where they left off

### ✅ State Preservation

When switching tabs, the entire navigation state is preserved, including:

- ViewModels
- Scroll positions
- User input

### ✅ Simple API

Navigation 3's API is more intuitive:

```kotlin
// Navigate to a screen
currentBackStack.add(Route.DetailScreen(id = "123"))

// Go back
currentBackStack.removeLast()
```

## Alternative Approach: Single Shared Back Stack

If you want all tabs to share one back stack (simpler but loses per-tab history):

```kotlin
val backStack = rememberNavBackStack(
    configuration = SavedStateConfiguration { /* ... */ },
    Route.HomeScreen
)

// In BottomNavBar onClick:
onClick = {
    if (!isSelected) {
        // Clear back stack and navigate to tab root
        backStack.clear()
        backStack.add(item.screen)
    }
}
```

## Dependencies Required

Ensure your module's `build.gradle.kts` includes:

```kotlin
dependencies {
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
}
```

## Common Patterns

### Hide Bottom Bar on Detail Screens

You can conditionally show the bottom bar based on the selected tab (note: with the current
implementation, the bottom bar is always shown. If you want to hide it on detail screens, you would
need to track the navigation depth or use a different approach):

```kotlin
Scaffold(
    bottomBar = {
        BottomNavBar(
            selectedRoute = selectedTab,
            onNavigateToTab = { route -> selectedTab = route }
        )
    }
) { /* ... */ }
```

**Alternative**: If you need to hide the bottom bar when navigating to detail screens, you can track
navigation state in your ViewModel or pass it down from the parent composable.

### Navigate to Detail from Any Tab

```kotlin
HomeScreen(
    restaurantCardClicked = { restaurantId ->
        currentBackStack.add(Route.RestaurantDetailsScreen(restaurantId = restaurantId))
    }
)
```

## Resources

- [Official Navigation 3 Documentation](https://developer.android.com/guide/navigation/navigation-3)
- [Nav3 Recipes Repository](https://github.com/android/nav3-recipes)
- [CommonUI Recipe](https://github.com/android/nav3-recipes/blob/main/app/src/main/java/com/example/nav3recipes/commonui/CommonUiActivity.kt) -
  The official example for bottom navigation

## Migration Notes

If migrating from Navigation 2:

1. Remove `NavController` dependencies from bottom navigation components
2. Replace `navController.navigate()` with `backStack.add()`
3. Replace `navController.popBackStack()` with `backStack.removeLast()`
4. Create separate `NavBackStack` instances for each tab if you want independent back stacks
5. Update your `Route` definitions to implement `NavKey` interface (already done in your project)
