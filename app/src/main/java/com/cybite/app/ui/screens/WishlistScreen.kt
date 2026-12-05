package com.cybite.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.ProductCard
import com.cybite.app.viewmodel.CartViewModel

@Composable
fun WishlistScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onShopNow: () -> Unit,
    showMessage: (String) -> Unit
) {
    val favorites by cartVm.favorites.collectAsState()
    val products = remember(favorites) { SampleData.products.filter { it.id in favorites } }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar("My Wishlist", onBack)

        if (products.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyState(
                        Icons.Filled.FavoriteBorder,
                        "Your wishlist is empty",
                        "Tap the heart on any product to save it here."
                    )
                    PrimaryButton("Browse Products", onShopNow, Modifier.width(220.dp))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = navBottom + 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(products, key = { _, p -> p.id }) { index, p ->
                    AnimatedEntrance(minOf(index, 8) * 60) {
                        ProductCard(
                            product = p,
                            isFavorite = true,
                            onFavoriteClick = {
                                cartVm.toggleFavorite(p.id)
                                showMessage("${p.name} removed from wishlist")
                            },
                            onClick = { onProductClick(p.id) },
                            onAddToCart = {
                                cartVm.addToCart(p)
                                showMessage("${p.name} added to cart")
                            }
                        )
                    }
                }
            }
        }
    }
}