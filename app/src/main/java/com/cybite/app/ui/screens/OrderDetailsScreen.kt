package com.cybite.app.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.OrderStatus
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.PriceRow
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.ProductImage
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.CartViewModel
import com.cybite.app.viewmodel.OrderViewModel

@Composable
fun OrderDetailScreen(
    orderId: String,
    orderVm: OrderViewModel,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onReorder: () -> Unit,
    showMessage: (String) -> Unit
) {
    val orders by orderVm.orders.collectAsState()
    val order = orders.find { it.id == orderId }

    if (order == null) {
        Column(Modifier.fillMaxSize()) {
            CybiteTopBar("Order Details", onBack)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Filled.Inventory2, "Order not found", "We couldn't find this order.")
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar("Order Details", onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedEntrance(0) {
                InfoCard(null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Order #${order.id}", style = MaterialTheme.typography.titleMedium)
                            Text("Placed on ${order.date}", color = CybiteGrey, fontSize = 12.sp)
                        }
                        StatusChip(order.status)
                    }
                }
            }

            AnimatedEntrance(100) {
                InfoCard("Order Status") { OrderTimeline(order.status) }
            }

            AnimatedEntrance(200) {
                InfoCard("Items (${order.items.sumOf { it.quantity }})") {
                    order.items.forEachIndexed { index, item ->
                        if (index > 0) Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProductImage(item.product, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.product.name,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("Qty: ${item.quantity}", color = CybiteGrey, fontSize = 12.sp)
                            }
                            Text(item.lineTotal.toRupees(), color = CybiteRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedEntrance(300) {
                InfoCard("Delivery Address") {
                    Text("${order.address.label}: ${order.address.name}", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(order.address.line, color = CybiteGrey, fontSize = 13.sp)
                    Text(order.address.phone, color = CybiteGrey, fontSize = 13.sp)
                }
            }

            AnimatedEntrance(400) {
                InfoCard("Payment") {
                    Text(order.payment.label, fontWeight = FontWeight.SemiBold)
                    Text(order.payment.subtitle, color = CybiteGrey, fontSize = 13.sp)
                }
            }

            AnimatedEntrance(500) {
                InfoCard("Price Details") {
                    PriceRow("Subtotal", order.summary.subtotal.toRupees())
                    if (order.summary.discount > 0) {
                        PriceRow("Promo discount", "- ${order.summary.discount.toRupees()}", valueColor = CybiteGreen)
                    }
                    PriceRow(
                        "Delivery",
                        if (order.summary.delivery == 0) "FREE" else order.summary.delivery.toRupees(),
                        valueColor = if (order.summary.delivery == 0) CybiteGreen else CybiteInk
                    )
                    Spacer(Modifier.height(6.dp))
                    PriceRow("Total", order.summary.total.toRupees(), valueColor = CybiteRed, bold = true)
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // ---------- bottom action ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp)
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            if (order.status == OrderStatus.DELIVERED) {
                PrimaryButton(
                    text = "Reorder",
                    onClick = {
                        order.items.forEach { cartVm.addToCart(it.product, it.quantity) }
                        showMessage("Items added to your cart")
                        onReorder()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Filled.Replay
                )
            } else {
                PrimaryButton(
                    text = "Track Order",
                    onClick = { showMessage("On its way! Estimated delivery in 2 to 3 days") },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Filled.LocalShipping
                )
            }
        }
    }
}

/** White rounded card with an optional title. */
@Composable
private fun InfoCard(title: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
        }
        content()
    }
}

/** Vertical Placed > Packed > Shipped > Delivered timeline. The current step pulses. */
@Composable
private fun OrderTimeline(status: OrderStatus) {
    val steps = OrderStatus.values()
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )

    Column {
        steps.forEachIndexed { index, step ->
            val done = index < status.ordinal || status == OrderStatus.DELIVERED
            val current = index == status.ordinal && status != OrderStatus.DELIVERED

            Row {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                        when {
                            done -> Box(
                                modifier = Modifier.fillMaxSize().background(CybiteRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }

                            current -> {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .scale(pulse)
                                        .background(CybiteRed.copy(alpha = 0.25f), CircleShape)
                                )
                                Box(Modifier.size(14.dp).background(CybiteRed, CircleShape))
                            }

                            else -> Box(Modifier.fillMaxSize().background(CybiteBlush2, CircleShape))
                        }
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(34.dp)
                                .background(if (done) CybiteRed else CybiteBlush2)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.padding(top = 3.dp)) {
                    Text(
                        step.label,
                        fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                        color = if (done || current) CybiteInk else CybiteGrey
                    )
                    Text(
                        when {
                            done -> "Completed"
                            current -> "In progress"
                            else -> "Pending"
                        },
                        color = if (current) CybiteRed else CybiteGrey,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun StatusChip(status: OrderStatus) {
    val color = statusColor(status)
    Text(
        status.label,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

internal fun statusColor(status: OrderStatus): Color = when (status) {
    OrderStatus.PLACED -> CybiteRed
    OrderStatus.PACKED -> Color(0xFFE08A00)
    OrderStatus.SHIPPED -> Color(0xFF1E88E5)
    OrderStatus.DELIVERED -> CybiteGreen
}