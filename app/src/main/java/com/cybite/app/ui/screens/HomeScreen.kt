package com.cybite.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Banner
import com.cybite.app.data.Category
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.ProductCard
import com.cybite.app.ui.components.SearchBarField
import com.cybite.app.ui.components.SectionHeader
import com.cybite.app.ui.components.bounceClick
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteRedDark
import com.cybite.app.viewmodel.CartViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    cartVm: CartViewModel,
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onSeeAllCategories: () -> Unit,
    onProductClick: (String) -> Unit,
    onSeeAllProducts: () -> Unit,
    showMessage: (String) -> Unit,
    userName: String = "Anshika"
) {
    val favorites by cartVm.favorites.collectAsState()
    val banners = SampleData.banners
    val pagerState = rememberPagerState(pageCount = { banners.size })

    // auto-scroll the banner every 3.5 s
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % banners.size)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ---------- header ----------
        AnimatedEntrance(0) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Hello, $userName 👋", style = MaterialTheme.typography.titleLarge)
                    Text("Discover amazing deals!", color = CybiteGrey, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .bounceClick { showMessage("No new notifications") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Notifications, "Notifications", tint = CybiteRed)
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(8.dp)
                            .clip(CircleShape).background(CybiteRed)
                    )
                }
            }
        }

        // ---------- search ----------
        AnimatedEntrance(100) {
            SearchBarField(onClick = onSearchClick, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // ---------- banner pager ----------
        AnimatedEntrance(200) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp
                ) { page ->
                    BannerCard(banners[page]) { onCategoryClick(banners[page].categoryId) }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(banners.size) { i ->
                        val selected = pagerState.currentPage == i
                        val width by animateDpAsState(if (selected) 22.dp else 8.dp, label = "dot")
                        Box(
                            Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(if (selected) CybiteRed else CybiteBlush2)
                        )
                    }
                }
            }
        }

        // ---------- categories ----------
        AnimatedEntrance(300) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Categories", "See All", onSeeAllCategories)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(SampleData.categories) { cat ->
                        CategoryChip(cat) { onCategoryClick(cat.id) }
                    }
                }
            }
        }

        // ---------- trending ----------
        AnimatedEntrance(400) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Trending Picks", "See All", onSeeAllProducts)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SampleData.trending) { p ->
                        ProductCard(
                            product = p,
                            isFavorite = p.id in favorites,
                            onFavoriteClick = { cartVm.toggleFavorite(p.id) },
                            onClick = { onProductClick(p.id) },
                            onAddToCart = {
                                cartVm.addToCart(p)
                                showMessage("${p.name} added to cart")
                            },
                            modifier = Modifier.width(165.dp)
                        )
                    }
                }
            }
        }

        // ---------- featured grid ----------
        AnimatedEntrance(500) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Deals For You", style = MaterialTheme.typography.titleLarge)
                SampleData.featured.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { p ->
                            ProductCard(
                                product = p,
                                isFavorite = p.id in favorites,
                                onFavoriteClick = { cartVm.toggleFavorite(p.id) },
                                onClick = { onProductClick(p.id) },
                                onAddToCart = {
                                    cartVm.addToCart(p)
                                    showMessage("${p.name} added to cart")
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerCard(banner: Banner, onClick: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "float")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(CybiteRedDark, CybiteRed)))
    ) {
        Box(
            Modifier
                .size(190.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 50.dp)
                .background(Color.White.copy(alpha = 0.12f), CircleShape)
        )
        Icon(
            imageVector = banner.icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp)
                .size(100.dp)
                .offset(y = floatY.dp)
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.62f)
                .padding(start = 20.dp)
        ) {
            Text(banner.tag, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                banner.title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 28.sp
            )
            Text(banner.subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = CybiteRed),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) { Text(banner.cta, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
    }
}

@Composable
private fun CategoryChip(category: Category, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(68.dp).bounceClick(onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(3.dp, CircleShape)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(category.icon, category.name, tint = CybiteRed, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(category.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}