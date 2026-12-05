package com.cybite.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.cybite.app.data.Product
import com.cybite.app.data.SampleData
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteRedDark
import com.cybite.app.ui.theme.CybiteStar
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

/* ---------- helpers ---------- */

fun Int.toRupees(): String =
    "₹" + NumberFormat.getNumberInstance(Locale("en", "IN")).format(this)

/** Scales down slightly while pressed, then springs back. */
fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bounce"
    )
    this
        .scale(scale)
        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
}

/** Fades + slides content in after [delayMillis]. Use for staggered entrances. */
@Composable
fun AnimatedEntrance(delayMillis: Int = 0, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 6 }
    ) { content() }
}

/* ---------- logo ---------- */

@Composable
fun CybiteLogo(markSize: Dp = 72.dp, showTagline: Boolean = true) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(markSize)
                .shadow(10.dp, RoundedCornerShape(markSize / 3.2f))
                .clip(RoundedCornerShape(markSize / 3.2f))
                .background(Brush.linearGradient(listOf(CybiteRed, CybiteRedDark))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "C",
                color = Color.White,
                fontSize = (markSize.value * 0.62f).sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Cybite",
            fontSize = (markSize.value * 0.5f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (showTagline) {
            Text("Shop Smart. Live Better", color = CybiteRed, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}

/* ---------- search bar ---------- */

@Composable
fun SearchBarField(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Search, contentDescription = "Search", tint = CybiteGrey)
        Spacer(Modifier.width(10.dp))
        Text("Search products, brands...", color = CybiteGrey, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(CybiteBlush2),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Tune, contentDescription = "Filter", tint = CybiteRed, modifier = Modifier.size(18.dp))
        }
    }
}

/* ---------- section header ---------- */

@Composable
fun SectionHeader(title: String, actionText: String? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (actionText != null) {
            Text(
                actionText,
                color = CybiteRed,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clickable(onClick = onAction).padding(4.dp)
            )
        }
    }
}

/* ---------- product image ---------- */

/** Soft pink tile with the category icon. Shown when there is no photo, while loading, or if loading fails. */
@Composable
private fun ProductPlaceholder(product: Product, modifier: Modifier = Modifier) {
    val icon = SampleData.categoryById(product.categoryId)?.icon ?: Icons.Filled.ShoppingBag
    Box(
        modifier = modifier.background(Brush.verticalGradient(listOf(CybiteBlush2, CybiteBlush))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = product.name,
            tint = CybiteRed.copy(alpha = 0.55f),
            modifier = Modifier.size(56.dp)
        )
    }
}

@Composable
fun ProductImage(product: Product, modifier: Modifier = Modifier) {
    if (product.imageUrl.isBlank()) {
        ProductPlaceholder(product, modifier)
    } else {
        SubcomposeAsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = { ProductPlaceholder(product, Modifier.fillMaxSize()) },
            error = { ProductPlaceholder(product, Modifier.fillMaxSize()) }
        )
    }
}

/* ---------- product card ---------- */

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartColor by animateColorAsState(if (isFavorite) CybiteRed else CybiteGrey, label = "heartColor")
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "heartScale"
    )

    Card(
        modifier = modifier.bounceClick(onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box {
            ProductImage(product, Modifier.fillMaxWidth().aspectRatio(1f))

            if (product.discountPercent > 0) {
                Text(
                    "${product.discountPercent}% OFF",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CybiteRed)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onFavoriteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Wishlist",
                    tint = heartColor,
                    modifier = Modifier.size(18.dp).scale(heartScale)
                )
            }
        }

        Column(Modifier.padding(10.dp)) {
            Text(
                product.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, null, tint = CybiteStar, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(2.dp))
                Text("${product.rating}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text("  (${product.reviews})", fontSize = 11.sp, color = CybiteGrey)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(product.price.toRupees(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CybiteRed)
                    product.oldPrice?.let {
                        Text(
                            it.toRupees(),
                            fontSize = 11.sp,
                            color = CybiteGrey,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CybiteRed)
                        .clickable(onClick = onAddToCart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add to cart", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}