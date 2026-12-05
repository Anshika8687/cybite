package com.cybite.app.viewmodel

import androidx.lifecycle.ViewModel
import com.cybite.app.data.Address
import com.cybite.app.data.CartItem
import com.cybite.app.data.CartSummary
import com.cybite.app.data.Order
import com.cybite.app.data.OrderStatus
import com.cybite.app.data.PaymentMethod
import com.cybite.app.data.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderViewModel : ViewModel() {

    private val defaultAddress = Address(
        id = "a1",
        label = "Home",
        name = "Anshika Mishra",
        phone = "+91 98765 43210",
        line = "Flat 402, Green Park Society, Pune, Maharashtra 411001"
    )

    private val _addresses = MutableStateFlow(listOf(defaultAddress))
    val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _selectedAddressId = MutableStateFlow(defaultAddress.id)
    val selectedAddressId: StateFlow<String> = _selectedAddressId.asStateFlow()

    private val _orders = MutableStateFlow(demoOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private fun demoOrders(): List<Order> {
        fun item(id: String, qty: Int = 1) = SampleData.productById(id)?.let { CartItem(it, qty) }

        val shipped = listOfNotNull(item("p13"), item("p14"))
        val delivered = listOfNotNull(item("p1"), item("p5"))
        return listOf(
            Order(
                id = "CYB482913",
                items = shipped,
                summary = CartSummary.from(shipped, false),
                address = defaultAddress,
                payment = PaymentMethod.UPI,
                date = "01 Dec 2026",
                status = OrderStatus.SHIPPED
            ),
            Order(
                id = "CYB317754",
                items = delivered,
                summary = CartSummary.from(delivered, false),
                address = defaultAddress,
                payment = PaymentMethod.COD,
                date = "21 Nov 2026",
                status = OrderStatus.DELIVERED
            )
        )
    }

    fun selectAddress(id: String) {
        _selectedAddressId.value = id
    }

    fun addAddress(label: String, name: String, phone: String, line: String) {
        val address = Address(
            id = "a${System.currentTimeMillis()}",
            label = label,
            name = name.trim(),
            phone = phone.trim(),
            line = line.trim()
        )
        _addresses.update { it + address }
        _selectedAddressId.value = address.id
    }

    fun removeAddress(id: String) {
        _addresses.update { list -> list.filterNot { it.id == id } }
        if (_selectedAddressId.value == id) {
            _selectedAddressId.value = _addresses.value.firstOrNull()?.id ?: ""
        }
    }

    fun placeOrder(
        items: List<CartItem>,
        summary: CartSummary,
        address: Address,
        payment: PaymentMethod
    ): Order {
        val order = Order(
            id = "CYB" + (100000..999999).random(),
            items = items,
            summary = summary,
            address = address,
            payment = payment,
            date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
            status = OrderStatus.PLACED
        )
        _orders.update { listOf(order) + it }
        return order
    }

    fun orderById(id: String): Order? = _orders.value.find { it.id == id }
}