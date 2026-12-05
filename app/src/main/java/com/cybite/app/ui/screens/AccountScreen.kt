package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteLogo
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteRedDark
import com.cybite.app.viewmodel.AuthViewModel
import com.cybite.app.viewmodel.CartViewModel
import com.cybite.app.viewmodel.OrderViewModel

@Composable
fun AccountScreen(
    authVm: AuthViewModel,
    cartVm: CartViewModel,
    orderVm: OrderViewModel,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onOrders: () -> Unit,
    onWishlist: () -> Unit,
    onAddresses: () -> Unit,
    showMessage: (String) -> Unit
) {
    val user by authVm.user.collectAsState()
    val orders by orderVm.orders.collectAsState()
    val favorites by cartVm.favorites.collectAsState()
    val cartItems by cartVm.items.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val currentUser = user

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(bottom = 24.dp)
    ) {
        if (currentUser == null) {
            GuestContent(onLogin, onRegister)
        } else {
            // ---------- profile card ----------
            AnimatedEntrance(0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.horizontalGradient(listOf(CybiteRedDark, CybiteRed)))
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            currentUser.name.trim().take(1).uppercase(),
                            color = CybiteRed,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(currentUser.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(currentUser.email, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        if (currentUser.phone.isNotBlank()) {
                            Text("+91 ${currentUser.phone}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                    }
                }
            }

            // ---------- stats ----------
            AnimatedEntrance(100) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(orders.size, "Orders", Modifier.weight(1f))
                    StatTile(favorites.size, "Wishlist", Modifier.weight(1f))
                    StatTile(cartItems.sumOf { it.quantity }, "In Cart", Modifier.weight(1f))
                }
            }

            // ---------- menu ----------
            Spacer(Modifier.height(16.dp))
            AnimatedEntrance(200) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                ) {
                    AccountMenuItem(Icons.Filled.Inventory2, "My Orders", "${orders.size} orders", onClick = onOrders)
                    MenuDivider()
                    AccountMenuItem(Icons.Filled.Favorite, "Wishlist", "${favorites.size} saved items", onClick = onWishlist)
                    MenuDivider()
                    AccountMenuItem(Icons.Filled.LocationOn, "Addresses", "Manage delivery addresses", onClick = onAddresses)
                    MenuDivider()
                    AccountMenuItem(
                        Icons.Filled.CreditCard, "Payment Methods", "UPI, cards and cash on delivery",
                        onClick = { showMessage("You can choose a payment method at checkout") }
                    )
                    MenuDivider()
                    AccountMenuItem(
                        Icons.Filled.SupportAgent, "Help & Support", "help@cybite.com",
                        onClick = { showMessage("Support: help@cybite.com") }
                    )
                    MenuDivider()
                    AccountMenuItem(
                        Icons.Filled.Settings, "Settings", null,
                        onClick = { showMessage("Settings are coming soon") }
                    )
                    MenuDivider()
                    AccountMenuItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Log Out",
                        subtitle = null,
                        titleColor = CybiteRed,
                        onClick = { showLogoutDialog = true }
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            title = { Text("Log out?") },
            text = { Text("You will need to log in again to place orders.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    authVm.logout()
                    showMessage("You have been logged out")
                }) { Text("Log Out", color = CybiteRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel", color = CybiteGrey) }
            }
        )
    }
}

@Composable
private fun GuestContent(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedEntrance(0) { CybiteLogo(markSize = 72.dp) }
        Spacer(Modifier.height(28.dp))
        AnimatedEntrance(100) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Welcome to Cybite", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Login to track orders, save your wishlist and checkout faster.",
                    color = CybiteGrey,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        AnimatedEntrance(200) {
            Column(Modifier.fillMaxWidth()) {
                PrimaryButton("Login", onLogin, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Create Account", onRegister, Modifier.fillMaxWidth(), outlined = true)
            }
        }
    }
}

@Composable
private fun StatTile(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$value", color = CybiteRed, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = CybiteGrey, fontSize = 12.sp)
    }
}

@Composable
private fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    titleColor: Color = CybiteInk,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(CybiteBlush),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = CybiteRed, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = titleColor, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            if (subtitle != null) Text(subtitle, color = CybiteGrey, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = CybiteGrey)
    }
}

@Composable
private fun MenuDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 68.dp)
            .height(1.dp)
            .background(Color(0xFFF3E8E8))
    )
}