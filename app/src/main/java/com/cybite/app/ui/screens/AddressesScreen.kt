package com.cybite.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Address
import com.cybite.app.data.Validators
import com.cybite.app.ui.components.CybiteTextField
import com.cybite.app.ui.components.CybiteTopBar
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGreen
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteInk
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.OrderViewModel

@Composable
fun AddressesScreen(
    orderVm: OrderViewModel,
    userName: String,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    val addresses by orderVm.addresses.collectAsState()
    val selectedId by orderVm.selectedAddressId.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        CybiteTopBar("My Addresses", onBack)

        if (addresses.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Filled.LocationOn,
                    "No saved addresses",
                    "Add an address to speed up checkout."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { address ->
                    AddressRow(
                        address = address,
                        isDefault = address.id == selectedId,
                        onSelect = { orderVm.selectAddress(address.id) },
                        onDelete = {
                            orderVm.removeAddress(address.id)
                            showMessage("Address removed")
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp)
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = "Add New Address",
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.Add
            )
        }
    }

    if (showDialog) {
        AddressFormDialog(
            defaultName = userName,
            onDismiss = { showDialog = false },
            onSave = { label, name, phone, line ->
                orderVm.addAddress(label, name, phone, line)
                showDialog = false
                showMessage("Address added")
            }
        )
    }
}

@Composable
private fun AddressRow(
    address: Address,
    isDefault: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val borderColor by animateColorAsState(if (isDefault) CybiteRed else Color.Transparent, label = "addrBorder")
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, shape)
            .clip(shape)
            .background(Color.White)
            .border(1.5.dp, borderColor, shape)
            .clickable(onClick = onSelect)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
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
            if (isDefault) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Delivering here by default",
                    color = CybiteGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Icon(
            Icons.Filled.DeleteOutline,
            contentDescription = "Delete address",
            tint = CybiteGrey,
            modifier = Modifier.size(22.dp).clickable(onClick = onDelete)
        )
    }
}

@Composable
private fun AddressFormDialog(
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