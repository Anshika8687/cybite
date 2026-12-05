package com.cybite.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.CartItem
import com.cybite.app.data.CartSummary
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.CybiteTextField
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.PriceRow
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.ProductImage
import com.cybite.app.ui.components.QuantityStepper
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.CartViewModel

@Composable
fun CartScreen(
    cartVm: CartViewModel,
    onCheckout: () -> Unit,
    onShopNow: () -> Unit,
    onProductClick: (String) -> Unit,
    showMessage: (String) -> Unit
) {
    val cartItems by cartVm.items.collectAsState()
    val summary by cartVm.summary.collectAsState()
    val promoApplied by cartVm.promoApplied.collectAsState()
    val totalCount = cartItems.sumOf { it.quantity }

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar(title = if (totalCount == 0) "My Cart" else "My Cart ($totalCount)")

        if (cartItems.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyState(
                        Icons.Filled.ShoppingCart,
                        "Your cart is empty",
                        "Looks like you haven't added anything yet."
                    )
                    PrimaryButton("Start Shopping", onShopNow, Modifier.width(220.dp))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems, key = { it.product.id }) { item ->
                    CartItemRow(
                        item = item,
                        onClick = { onProductClick(item.product.id) },
                        onMinus = { cartVm.decrease(item.product.id) },
                        onPlus = { cartVm.increase(item.product.id) },
                        onDelete = {
                            cartVm.remove(item.product.id)
                            showMessage("${item.product.name} removed from cart")
                        }
                    )
                }
                item {
                    PromoSection(
                        applied = promoApplied,
                        onApply = { code ->
                            if (cartVm.applyPromo(code)) showMessage("Promo applied: 10% off")
                            else showMessage("Invalid promo code")
                        },
                        onRemove = { cartVm.removePromo() }
                    )
                }
                item { SummaryCard(summary) }
            }

            // bottom bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp)
                    .background(Color.White)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Total Amount", color = CybiteGrey, fontSize = 12.sp)
                    AnimatedContent(targetState = summary.total, label = "total") { total ->
                        Text(
                            total.toRupees(),
                            color = CybiteRed,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                PrimaryButton("Proceed to Checkout", onCheckout, Modifier.width(200.dp))
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onClick: () -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryName = SampleData.categoryById(item.product.categoryId)?.name ?: ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductImage(item.product, Modifier.size(90.dp).clip(RoundedCornerShape(14.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    item.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Remove",
                    tint = CybiteGrey,
                    modifier = Modifier.size(22.dp).clickable(onClick = onDelete)
                )
            }
            Text(categoryName, color = CybiteGrey, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.lineTotal.toRupees(), color = CybiteRed, fontWeight = FontWeight.Bold)
                QuantityStepper(item.quantity, onMinus, onPlus)
            }
        }
    }
}

@Composable
private fun PromoSection(applied: Boolean, onApply: (String) -> Unit, onRemove: () -> Unit) {
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        Text("Promo Code", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        if (applied) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE6F6EC))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.LocalOffer, null, tint = CybiteGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "${CartSummary.PROMO_CODE} applied: 10% off",
                    color = CybiteGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Remove promo",
                    tint = CybiteGreen,
                    modifier = Modifier.size(20.dp).clickable(onClick = onRemove)
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CybiteTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = "Enter code",
                    modifier = Modifier.weight(1f),
                    leadingIcon = Icons.Filled.LocalOffer,
                    imeAction = ImeAction.Done,
                    onDone = { onApply(code) }
                )
                Spacer(Modifier.width(10.dp))
                PrimaryButton("Apply", { onApply(code) }, Modifier.width(92.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text("Try ${CartSummary.PROMO_CODE} for 10% off", color = CybiteGrey, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SummaryCard(summary: CartSummary) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        Text("Price Details", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        PriceRow("Subtotal", summary.subtotal.toRupees())
        if (summary.discount > 0) {
            PriceRow("Promo discount", "- ${summary.discount.toRupees()}", valueColor = CybiteGreen)
        }
        PriceRow(
            "Delivery",
            if (summary.delivery == 0) "FREE" else summary.delivery.toRupees(),
            valueColor = if (summary.delivery == 0) CybiteGreen else Color.Unspecified
        )
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFE3E3)))
        Spacer(Modifier.height(6.dp))
        PriceRow("Total", summary.total.toRupees(), valueColor = CybiteRed, bold = true)
        if (summary.delivery > 0) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Add ${(CartSummary.FREE_DELIVERY_ABOVE - summary.subtotal).toRupees()} more for free delivery",
                color = CybiteGrey,
                fontSize = 12.sp
            )
        }
    }
}