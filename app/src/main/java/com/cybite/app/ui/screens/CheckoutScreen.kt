package com.cybite.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Address
import com.cybite.app.data.PaymentMethod
import com.cybite.app.data.Validators
import com.cybite.app.ui.components.CybiteTextField
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.LoadingButton
import com.cybite.app.ui.components.PriceRow
import com.cybite.app.ui.components.SectionHeader
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.CartViewModel
import com.cybite.app.viewmodel.OrderViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(
    cartVm: CartViewModel,
    orderVm: OrderViewModel,
    userName: String,
    onBack: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    showMessage: (String) -> Unit
) {
    val cartItems by cartVm.items.collectAsState()
    val summary by cartVm.summary.collectAsState()
    val addresses by orderVm.addresses.collectAsState()
    val selectedId by orderVm.selectedAddressId.collectAsState()
    val selectedAddress = addresses.find { it.id == selectedId }

    var payment by remember { mutableStateOf<PaymentMethod?>(null) }
    var placing by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun placeOrder() {
        val address = selectedAddress
        if (address == null) {
            showMessage("Please select a delivery address")
            return
        }
        val method = payment
        if (method == null) {
            showMessage("Please select a payment method")
            return
        }
        placing = true
        scope.launch {
            delay(1500) // pretend to process the payment
            val order = orderVm.placeOrder(cartItems, summary, address, method)
            cartVm.clear()
            onOrderPlaced(order.id)
        }
    }

    if (cartItems.isEmpty() && !placing) {
        Column(Modifier.fillMaxSize()) {
            CybiteTopBar("Checkout", onBack)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Filled.ShoppingCart, "Nothing to check out", "Add some products to your cart first.")
            }
        }
        return
    }

    val currentStep = when {
        selectedAddress == null -> 0
        payment == null -> 1
        else -> 2
    }

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar("Checkout", onBack)
        StepIndicator(listOf("Address", "Payment", "Review"), currentStep)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---------- address ----------
            SectionHeader("Delivery Address", "+ Add New") { showAddDialog = true }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                addresses.forEach { address ->
                    AddressCard(address, address.id == selectedId) { orderVm.selectAddress(address.id) }
                }
            }

            // ---------- payment ----------
            Spacer(Modifier.height(4.dp))
            SectionHeader("Payment Method")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaymentMethod.values().forEach { method ->
                    PaymentCard(method, payment == method) { payment = method }
                }
            }

            // ---------- order summary ----------
            Spacer(Modifier.height(4.dp))
            SectionHeader("Order Summary")
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                cartItems.forEach { item ->
                    PriceRow("${item.product.name} x ${item.quantity}", item.lineTotal.toRupees())
                }
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFE3E3)))
                Spacer(Modifier.height(6.dp))
                PriceRow("Subtotal", summary.subtotal.toRupees())
                if (summary.discount > 0) {
                    PriceRow("Promo discount", "- ${summary.discount.toRupees()}", valueColor = CybiteGreen)
                }
                PriceRow(
                    "Delivery",
                    if (summary.delivery == 0) "FREE" else summary.delivery.toRupees(),
                    valueColor = if (summary.delivery == 0) CybiteGreen else CybiteInk
                )
                Spacer(Modifier.height(6.dp))
                PriceRow("Total", summary.total.toRupees(), valueColor = CybiteRed, bold = true)
            }
            Spacer(Modifier.height(8.dp))
        }

        // ---------- bottom bar ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp)
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Total", color = CybiteGrey, fontSize = 12.sp)
                Text(
                    summary.total.toRupees(),
                    color = CybiteRed,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            LoadingButton("Place Order", placing, { placeOrder() }, Modifier.width(170.dp))
        }
    }

    if (showAddDialog) {
        AddAddressDialog(
            defaultName = userName,
            onDismiss = { showAddDialog = false },
            onSave = { label, name, phone, line ->
                orderVm.addAddress(label, name, phone, line)
                showAddDialog = false
                showMessage("Address added")
            }
        )
    }
}

@Composable
private fun StepIndicator(steps: List<String>, current: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            val circleColor by animateColorAsState(
                if (done || active) CybiteRed else CybiteBlush2,
                label = "stepColor"
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(circleColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(
                            "${index + 1}",
                            color = if (active) Color.White else CybiteGrey,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    fontSize = 11.sp,
                    color = if (done || active) CybiteInk else CybiteGrey
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 13.dp, start = 6.dp, end = 6.dp)
                        .height(2.dp)
                        .background(if (done) CybiteRed else CybiteBlush2)
                )
            }
        }
    }
}

/** White card with a radio dot, used for addresses and payment methods. */
@Composable
private fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val borderColor by animateColorAsState(if (selected) CybiteRed else Color.Transparent, label = "cardBorder")
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, shape)
            .clip(shape)
            .background(Color.White)
            .border(1.5.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(2.dp, if (selected) CybiteRed else CybiteGrey, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Box(Modifier.size(12.dp).background(CybiteRed, CircleShape))
        }
        Spacer(Modifier.width(12.dp))
        content()
    }
}

@Composable
private fun AddressCard(address: Address, selected: Boolean, onClick: () -> Unit) {
    SelectableCard(selected, onClick) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    address.label,
                    color = CybiteRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CybiteBlush2)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(address.name, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(4.dp))
            Text(address.line, color = CybiteGrey, fontSize = 13.sp)
            Text(address.phone, color = CybiteGrey, fontSize = 13.sp)
        }
    }
}

@Composable
private fun PaymentCard(method: PaymentMethod, selected: Boolean, onClick: () -> Unit) {
    val icon: ImageVector = when (method) {
        PaymentMethod.UPI -> Icons.Filled.AccountBalanceWallet
        PaymentMethod.CARD -> Icons.Filled.CreditCard
        PaymentMethod.COD -> Icons.Filled.Payments
    }
    SelectableCard(selected, onClick) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(CybiteBlush),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = CybiteRed, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(method.label, style = MaterialTheme.typography.titleMedium)
            Text(method.subtitle, color = CybiteGrey, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AddAddressDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onSave: (label: String, name: String, phone: String, line: String) -> Unit
) {
    var label by remember { mutableStateOf("Home") }
    var name by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf("") }
    var line by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Add New Address") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Home", "Work", "Other").forEach { option ->
                        val chosen = label == option
                        Text(
                            option,
                            fontSize = 13.sp,
                            color = if (chosen) Color.White else CybiteInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (chosen) CybiteRed else CybiteBlush2)
                                .clickable { label = option }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                CybiteTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full name",
                    error = if (submitted && name.isBlank()) "Enter the receiver's name" else null
                )
                CybiteTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Mobile number",
                    keyboardType = KeyboardType.Phone,
                    error = if (submitted && !Validators.isValidPhone(phone)) "Enter a 10-digit number" else null
                )
                CybiteTextField(
                    value = line,
                    onValueChange = { line = it },
                    label = "Address (house, area, city, PIN)",
                    imeAction = ImeAction.Done,
                    error = if (submitted && line.trim().length < 10) "Enter the full address" else null
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                submitted = true
                if (name.isNotBlank() && Validators.isValidPhone(phone) && line.trim().length >= 10) {
                    onSave(label, name, phone, line)
                }
            }) { Text("Save", color = CybiteRed, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = CybiteGrey) }
        }
    )
}