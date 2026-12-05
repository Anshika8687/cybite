package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.ProductCard
import com.cybite.app.ui.components.RoundIconButton
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.CartViewModel

private enum class SortOption(val label: String) {
    POPULAR("Popular"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    RATING("Top Rated")
}

@Composable
fun ProductListScreen(
    categoryId: String,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (String) -> Unit,
    showMessage: (String) -> Unit
) {
    val favorites by cartVm.favorites.collectAsState()
    val cartItems by cartVm.items.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }

    var selectedCategory by rememberSaveable { mutableStateOf(categoryId) }
    var sortIndex by rememberSaveable { mutableStateOf(0) }
    var offersOnly by rememberSaveable { mutableStateOf(false) }

    val products = remember(selectedCategory, sortIndex, offersOnly) {
        var list = SampleData.productsOf(selectedCategory)
        if (offersOnly) list = list.filter { it.oldPrice != null }
        when (SortOption.values()[sortIndex]) {
            SortOption.POPULAR -> list.sortedByDescending { it.reviews }
            SortOption.PRICE_LOW -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
            SortOption.RATING -> list.sortedByDescending { it.rating }
        }
    }

    val title = if (selectedCategory == "all") "All Products"
    else SampleData.categoryById(selectedCategory)?.name ?: "Products"

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar(
            title = title,
            onBack = onBack,
            actions = {
                RoundIconButton(Icons.Filled.Search, "Search", onSearchClick)
                Spacer(Modifier.width(8.dp))
                Box {
                    RoundIconButton(Icons.Filled.ShoppingCart, "Cart", onCartClick)
                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .background(CybiteRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$cartCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        )

        // category chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { CybiteChip("All", selectedCategory == "all") { selectedCategory = "all" } }
            items(SampleData.categories) { cat ->
                CybiteChip(cat.name, selectedCategory == cat.id) { selectedCategory = cat.id }
            }
        }

        Spacer(Modifier.height(8.dp))

        // sort + filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SortOption.values().size) { i ->
                CybiteChip(SortOption.values()[i].label, sortIndex == i) { sortIndex = i }
            }
            item { CybiteChip("Offers only", offersOnly) { offersOnly = !offersOnly } }
        }

        Text(
            "${products.size} items",
            color = CybiteGrey,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (products.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Filled.SearchOff, "No products found", "Try removing a filter.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = navBottom + 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(products, key = { _, p -> p.id }) { index, p ->
                    AnimatedEntrance(minOf(index, 8) * 60) {
                        ProductCard(
                            product = p,
                            isFavorite = p.id in favorites,
                            onFavoriteClick = { cartVm.toggleFavorite(p.id) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CybiteChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            labelColor = CybiteInk,
            selectedContainerColor = CybiteRed,
            selectedLabelColor = Color.White
        ),
        border = null
    )
}