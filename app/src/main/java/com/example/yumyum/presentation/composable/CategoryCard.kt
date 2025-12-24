package com.example.yumyum.presentation.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.design.components.ImageComponent
import com.example.design.ui.theme.AppTheme
import com.example.yumyum.R


@Composable
fun BigCategoryCard(
    image: Int?= null,
    title: String,
    cardOnClick: () -> Unit = {}
){
    Column(
        modifier = Modifier
            .width(170.dp)
            .height(90.dp)
            .background(AppTheme.colorScheme.onSurface)
            .padding(8.dp)
            .clickable(
                onClick = cardOnClick
            )
    ){
        //Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.CenterEnd
        ){
            ImageComponent(
                imageResourceValue = image,
                contentDescription = "Category Image",
                contentScale = ContentScale.Fit,
            )
        }

        //Text
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.CenterStart
        ){
            Text(
                text = title,
                style = AppTheme.typography.labelNormal,
                color = AppTheme.colorScheme.background
            )
        }

    }
}

@Composable
fun SmallCategoryCard(
    image: Int?= null,
    title: String,
    cardOnClick: () -> Unit = {}
){
    Column(
        modifier = Modifier
            .width(100.dp)
            .height(90.dp)
            .background(AppTheme.colorScheme.onSurface)
            .padding(8.dp)
            .clickable { cardOnClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        //Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ){
            ImageComponent(
                imageResourceValue = image,
                contentDescription = "Category Image",
                contentScale = ContentScale.Fit,
            )
        }

        //Text
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ){
            Text(
                text = title,
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colorScheme.background
            )
        }

    }
}


@Preview(showSystemUi = false, showBackground = true)
@Composable
fun CardPreview(){
    AppTheme (
        isDarkTheme = true
    ){
//        BigCategoryCard(
//            image = R.drawable.ic_launcher_background,
//            title = "Category"
//        )

        SmallCategoryCard(
            image = R.drawable.ic_launcher_background,
            title = "Pet supplies"
        )
    }

}