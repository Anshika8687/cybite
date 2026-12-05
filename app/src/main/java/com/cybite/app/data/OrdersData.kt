package com.cybite.app.orders

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class OrderStatus(val label: String) {
    PLACED("Order placed"), PACKED("Packed"), SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for delivery"), DELIVERED("Delivered"), CANCELLED("Cancelled")
}

data class OrderItem(val name: String, val imageUrl: String, val quantity: Int, val price: Double)

data class Order(
    val id: String,
    val date: String,
    val status: OrderStatus,
    val items: List<OrderItem>,
    val address: String,
    val paymentMethod: String,
    val deliveryFee: Double = 0.0,
    val discount: Double = 0.0
) {
    val subtotal: Double get() = items.sumOf { it.price * it.quantity }
    val total: Double get() = subtotal + deliveryFee - discount
    val isActive: Boolean
        get() = status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED
}

fun Double.rupees(): String = "₹" + "%,.0f".format(this)

class OrdersViewModel : ViewModel() {
    private val _orders = MutableStateFlow(sampleOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun addOrder(order: Order) = _orders.update { listOf(order) + it }

    fun cancelOrder(id: String) = _orders.update { list ->
        list.map {
            if (it.id == id && it.status == OrderStatus.PLACED)
                it.copy(status = OrderStatus.CANCELLED) else it
        }
    }
}

private fun sampleOrders() = listOf(
    Order("CYB-10482", "02 Dec 2026", OrderStatus.SHIPPED,
        listOf(
            OrderItem("Wireless Earbuds Pro", "https://picsum.photos/seed/earbuds/200", 1, 2499.0),
            OrderItem("Phone Case", "https://picsum.photos/seed/case/200", 2, 399.0)
        ),
        "12, Baner Road, Pune, Maharashtra 411045", "UPI", 0.0, 330.0),
    Order("CYB-10377", "21 Nov 2026", OrderStatus.DELIVERED,
        listOf(OrderItem("Smart Watch S2", "https://picsum.photos/seed/watch/200", 1, 3999.0)),
        "12, Baner Road, Pune, Maharashtra 411045", "Credit / Debit Card"),
    Order("CYB-10211", "03 Nov 2026", OrderStatus.CANCELLED,
        listOf(OrderItem("Laptop Backpack", "https://picsum.photos/seed/bag/200", 1, 1299.0)),
        "Hostel Block B, Pune, Maharashtra 411007", "Cash on Delivery", 49.0)
)