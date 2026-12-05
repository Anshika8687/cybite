package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Order
import com.cybite.app.data.OrderStatus
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.ProductImage
import com.cybite.app.ui.components.bounceClick
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.OrderViewModel

@Composable
fun OrdersScreen(
    orderVm: OrderViewModel,
    onBack: () -> Unit,
    onOrderClick: (String) -> Unit
) {
    val orders by orderVm.orders.collectAsState()
    var filter by rememberSaveable { mutableStateOf(0) } // 0 = all, 1 = ongoing, 2 = delivered

    val shown = remember(orders, filter) {
        when (filter) {
            1 -> orders.filter { it.status != OrderStatus.DELIVERED }
            2 -> orders.filter { it.status == OrderStatus.DELIVERED }
            else -> orders
        }
    }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar("My Orders", onBack)

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Ongoing", "Delivered").forEachIndexed { index, label ->
                FilterPill(label, filter == index) { filter = index }
            }
        }

        if (shown.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Filled.Inventory2,
                    "No orders here",
                    "Orders you place will show up here."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = navBottom + 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(shown, key = { _, o -> o.id }) { index, order ->
                    AnimatedEntrance(minOf(index, 6) * 70) {
                        OrderCard(order) { onOrderClick(order.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = if (selected) Color.White else CybiteInk,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CybiteRed else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val itemCount = order.items.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick)
            .shadow(2.dp, shape)
            .clip(shape)
            .background(Color.White)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Order #${order.id}", style = MaterialTheme.typography.titleMedium)
                Text(order.date, color = CybiteGrey, fontSize = 12.sp)
            }
            StatusChip(order.status)
        }

        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            order.items.take(3).forEach { item ->
                ProductImage(item.product, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
            }
            if (order.items.size > 3) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(CybiteBlush2),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+${order.items.size - 3}", color = CybiteRed, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFF3E8E8)))
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("$itemCount items", color = CybiteGrey, fontSize = 12.sp)
                Text(order.summary.total.toRupees(), color = CybiteRed, fontWeight = FontWeight.Bold)
            }
            Text("View Details", color = CybiteRed, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Icon(Icons.Filled.ChevronRight, null, tint = CybiteRed, modifier = Modifier.size(20.dp))
        }
    }
}