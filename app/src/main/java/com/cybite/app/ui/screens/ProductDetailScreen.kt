package com.cybite.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.QuantityStepper
import com.cybite.app.ui.components.RoundIconButton
import com.cybite.app.ui.components.bounceClick
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteStar
import com.cybite.app.viewmodel.CartViewModel

@Composable
fun ProductDetailScreen(
    productId: String,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onBuyNow: () -> Unit,
    showMessage: (String) -> Unit
) {
    val product = SampleData.productById(productId)
    if (product == null) {
        Column(Modifier.fillMaxSize()) {
            CybiteTopBar("Product", onBack)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Filled.SearchOff, "Product not found", "This product is no longer available.")
            }
        }
        return
    }

    val favorites by cartVm.favorites.collectAsState()
    val isFavorite = product.id in favorites
    val heartColor by animateColorAsState(if (isFavorite) CybiteRed else CybiteInk, label = "heart")

    val sizes = remember(product.id) {
        if (product.categoryId == "fashion") listOf("S", "M", "L", "XL", "XXL") else emptyList()
    }
    var selectedSize by rememberSaveable(product.id) { mutableStateOf<String?>(null) }
    var quantity by rememberSaveable(product.id) { mutableStateOf(1) }

    fun addSelectedToCart(): Boolean {
        if (sizes.isNotEmpty() && selectedSize == null) {
            showMessage("Please select a size")
            return false
        }
        cartVm.addToCart(product, quantity)
        return true
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // ---------- hero image ----------
            Box(Modifier.fillMaxWidth().height(340.dp)) {
                if (product.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val icon = SampleData.categoryById(product.categoryId)?.icon ?: Icons.Filled.ShoppingBag
                    val infinite = rememberInfiniteTransition(label = "hero")
                    val floatY by infinite.animateFloat(
                        initialValue = -8f,
                        targetValue = 8f,
                        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                        label = "floatY"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(CybiteBlush2, CybiteBlush))),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(220.dp).background(Color.White.copy(alpha = 0.6f), CircleShape))
                        Icon(
                            icon,
                            product.name,
                            tint = CybiteRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(130.dp).offset(y = floatY.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                    RoundIconButton(
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Wishlist",
                        onClick = { cartVm.toggleFavorite(product.id) },
                        tint = heartColor
                    )
                }
            }

            // ---------- details sheet ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                AnimatedEntrance(0) {
                    Column {
                        Text(
                            (SampleData.categoryById(product.categoryId)?.name ?: "").uppercase(),
                            color = CybiteRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(product.name, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = CybiteStar, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${product.rating}", fontWeight = FontWeight.Bold)
                            Text("  (${product.reviews} reviews)", color = CybiteGrey, fontSize = 13.sp)
                        }
                    }
                }

                AnimatedEntrance(100) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            product.price.toRupees(),
                            color = CybiteRed,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        product.oldPrice?.let {
                            Spacer(Modifier.width(10.dp))
                            Text(
                                it.toRupees(),
                                color = CybiteGrey,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${product.discountPercent}% OFF",
                                color = CybiteGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE6F6EC))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (sizes.isNotEmpty()) {
                    AnimatedEntrance(200) {
                        Column {
                            Text("Select Size", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                sizes.forEach { size ->
                                    SizeChip(size, size == selectedSize) { selectedSize = size }
                                }
                            }
                        }
                    }
                }

                AnimatedEntrance(300) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quantity", style = MaterialTheme.typography.titleMedium)
                        QuantityStepper(
                            quantity = quantity,
                            onMinus = { if (quantity > 1) quantity-- },
                            onPlus = {
                                if (quantity < 10) quantity++ else showMessage("Maximum 10 per order")
                            }
                        )
                    }
                }

                AnimatedEntrance(400) {
                    Column {
                        Text("Description", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(product.description, color = CybiteGrey, lineHeight = 22.sp)
                    }
                }

                AnimatedEntrance(500) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PerkItem(Icons.Filled.LocalShipping, "Free Delivery", Modifier.weight(1f))
                        PerkItem(Icons.Filled.Autorenew, "7-Day Returns", Modifier.weight(1f))
                        PerkItem(Icons.Filled.Verified, "100% Genuine", Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(100.dp)) // room for the bottom bar
        }

        // ---------- bottom action bar ----------
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(16.dp)
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(
                text = "Add to Cart",
                onClick = { if (addSelectedToCart()) showMessage("${product.name} added to cart") },
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.ShoppingCart,
                outlined = true
            )
            PrimaryButton(
                text = "Buy Now",
                onClick = { if (addSelectedToCart()) onBuyNow() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SizeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) CybiteRed else CybiteBlush, label = "sizeBg")
    val fg by animateColorAsState(if (selected) Color.White else CybiteInk, label = "sizeFg")
    Box(
        modifier = Modifier
            .bounceClick(onClick)
            .size(width = 52.dp, height = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PerkItem(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CybiteBlush)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = CybiteRed, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}