package com.example.yumyum.presentation.Basket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.design.components.BasketItemCard
import com.example.design.components.CenterTopAppBar
import com.example.design.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketScreen(
    onBackClick: () -> Unit,
    onCheckout: () -> Unit,
    viewModel: BasketViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterTopAppBar(
                title = {
                    Text(
                        text = "My Basket",
                        style = AppTheme.typography.titleNormal,
                        color = AppTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "←",
                            style = AppTheme.typography.titleNormal,
                            color = AppTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                BasketBottomBar(
                    totalAmount = state.totalAmount,
                    onCheckout = onCheckout
                )
            }
        }
    ) { paddingValues ->
        if (state.items.isEmpty()) {
            EmptyBasketContent(paddingValues)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = state.items,
                    key = { it.itemId }
                ) { item ->
                    BasketItemCard(
                        item = item,
                        onIncrement = { viewModel.incrementQuantity(item.itemId) },
                        onDecrement = { viewModel.decrementQuantity(item.itemId) },
                        onRemove = { viewModel.removeItem(item.itemId) }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyBasketContent(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Your basket is empty",
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Add items from a restaurant to get started",
                style = AppTheme.typography.labelNormal,
                color = AppTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun BasketBottomBar(
    totalAmount: Double,
    onCheckout: () -> Unit
) {
    Surface(
        shadowElevation = 8.dp,
        color = AppTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Total",
                    style = AppTheme.typography.labelSmall,
                    color = AppTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "$${String.format("%.2f", totalAmount)}",
                    style = AppTheme.typography.titleLarge,
                    color = AppTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onCheckout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Checkout",
                    style = AppTheme.typography.labelNormal,
                    color = AppTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
