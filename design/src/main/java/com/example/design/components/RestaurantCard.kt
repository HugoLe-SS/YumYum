package com.example.yumyum.presentation.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.datasource.local.entity.RestaurantDetails
import com.example.design.components.ImageComponent
import com.example.design.components.RatingChip
import com.example.design.ui.theme.AppTheme
import com.example.utilities.AppLogger
import com.example.yumyum.R

@Composable
fun RestaurantListItem(
    restaurantDetails: RestaurantDetails,
    restaurantCardClicked: () -> Unit = {}
) {
    Box {
        RestaurantCard(
            restaurantImage = restaurantDetails.imageUrl ?: "",
            restaurantName = restaurantDetails.name ?: "YumYum restaurant",
            deliveryFee = restaurantDetails.deliveryFee ?: "Free",
            estimatedDeliveryTime = restaurantDetails.estimatedDeliveryTime ?: "Unknown",
            rating = restaurantDetails.rating ?: "0.0",
            specialCoupon = false,
            onClicked = restaurantCardClicked
        )


        if (restaurantDetails.isOpen == false) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(AppTheme.colorScheme.background.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Closed",
                    style = AppTheme.typography.titleLarge,
                    color = AppTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun RestaurantCard(
    restaurantImage: String,
    restaurantName: String,
    deliveryFee: String,
    estimatedDeliveryTime: String,
    rating: String,
    specialCoupon: Boolean = false,
    onClicked: () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(205.dp)
            .padding(12.dp)
            .clickable(
                onClick = onClicked
            )
    ){

        ImageComponent(
            modifier = Modifier.fillMaxSize()
                .weight(3f),
            imageUrl = restaurantImage,
            contentDescription = stringResource(R.string.restaurant_image),
            contentScale = ContentScale.FillBounds
        )

        Box(
            modifier = Modifier.weight(1f)
        ){
            RestaurantCardDetails(
                restaurantName = restaurantName,
                deliveryFee = deliveryFee,
                estimatedDeliveryTime = estimatedDeliveryTime,
                rating = rating
            )
        }

    }
}

@Composable
fun RestaurantCardDetails(
    restaurantName: String,
    deliveryFee: String,
    estimatedDeliveryTime: String,
    rating: String,
){
    Column(
        modifier = Modifier.fillMaxSize()
    ){
        Row(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                text = restaurantName,
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colorScheme.background
            )

            RatingChip(
                rating = rating
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ){
            Text(
                text = deliveryFee,
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                text = "•",
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                text = estimatedDeliveryTime,
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showSystemUi = false, showBackground = true)
@Composable
fun RestaurantCardPreview(){
    AppTheme(
        isDarkTheme = true
    ){
        RestaurantCard(
            restaurantImage = "",
            restaurantName = "Sizzling Slices",
            deliveryFee = "$1.25",
            estimatedDeliveryTime = "10-25 min",
            rating = "4.5",
            specialCoupon = false
        )
    }

}