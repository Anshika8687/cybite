package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Category
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.SearchBarField
import com.cybite.app.ui.components.bounceClick
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed

@Composable
fun CategoryScreen(
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Categories", style = MaterialTheme.typography.headlineSmall)
                Text("Find what you love", color = CybiteGrey, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                SearchBarField(onClick = onSearchClick)
            }
        }

        // "All products" tile spans full width
        item(span = { GridItemSpan(maxLineSpan) }) {
            AnimatedEntrance(100) {
                AllProductsBanner { onCategoryClick("all") }
            }
        }

        itemsIndexed(SampleData.categories) { index, cat ->
            AnimatedEntrance(150 + index * 70) {
                CategoryCard(cat, SampleData.productsOf(cat.id).size) { onCategoryClick(cat.id) }
            }
        }
    }
}

@Composable
private fun AllProductsBanner(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .bounceClick(onClick)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF111111), Color(0xFF3A0A0C), CybiteRed)),
                MaterialTheme.shapes.large
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text("All Products", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text("${SampleData.products.size} items • Browse everything", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun CategoryCard(category: Category, count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().bounceClick(onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Brush.verticalGradient(listOf(CybiteBlush2, CybiteBlush)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(category.icon, category.name, tint = CybiteRed, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(category.name, style = MaterialTheme.typography.titleMedium)
            Text("$count products", color = CybiteGrey, fontSize = 12.sp)
        }
    }
}