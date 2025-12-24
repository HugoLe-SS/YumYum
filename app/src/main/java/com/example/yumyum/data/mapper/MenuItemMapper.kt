package com.example.yumyum.data.mapper

import com.example.datasource.local.entity.MenuItem
import com.example.yumyum.data.dto.MenuItemDto
import com.google.firebase.firestore.DocumentSnapshot

// DTO -> Entity
fun MenuItemDto.toMenuItem(
    itemId: String,
    restaurantId: String
): MenuItem {
    return MenuItem(
        itemId = itemId,
        restaurantId = restaurantId,
        name = name,
        description = description,
        category = category,
        price = price,
        imageUrl = imageUrl,
        isAvailable = isAvailable
    )
}

// Firestore snapshot -> DTO
fun DocumentSnapshot.toMenuItemDto(): MenuItemDto? {
    return toObject(MenuItemDto::class.java)
}
