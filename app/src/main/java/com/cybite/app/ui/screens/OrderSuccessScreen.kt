package com.cybite.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.PriceRow
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.viewmodel.OrderViewModel

@Composable
fun OrderSuccessScreen(
    orderId: String,
    orderVm: OrderViewModel,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val order = orderVm.orderById(orderId)
    val popScale = remember { Animatable(0f) }

    // system back goes to Home, never back into checkout
    BackHandler { onContinueShopping() }

    LaunchedEffect(Unit) {
        popScale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(popScale.value)
                .background(Color(0xFFE6F6EC), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(96.dp).background(CybiteGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(56.dp))
            }
        }

        Spacer(Modifier.height(24.dp))
        AnimatedEntrance(300) {
            Text("Order Placed!", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(8.dp))
        AnimatedEntrance(400) {
            Text(
                "Thank you for shopping with Cybite.\nYour order has been confirmed.",
                color = CybiteGrey,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))
        AnimatedEntrance(500) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                PriceRow("Order ID", orderId)
                PriceRow("Amount", (order?.summary?.total ?: 0).toRupees())
                PriceRow("Payment", order?.payment?.label ?: "-")
                PriceRow("Estimated delivery", "3 - 5 days")
            }
        }

        Spacer(Modifier.height(32.dp))
        PrimaryButton("View My Orders", onViewOrders, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Continue Shopping", onContinueShopping, Modifier.fillMaxWidth(), outlined = true)
    }
}