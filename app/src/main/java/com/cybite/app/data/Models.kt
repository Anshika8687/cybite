package com.cybite.app.data

import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val id: String,
    val name: String,
    val icon: ImageVector
)

data class Product(
    val id: String,
    val name: String,
    val categoryId: String,
    val price: Int,
    val oldPrice: Int? = null,
    val rating: Float,
    val reviews: Int,
    val description: String,
    val imageUrl: String = ""   // leave empty -> icon placeholder is shown
) {
    val discountPercent: Int
        get() = oldPrice?.let { ((it - price) * 100) / it } ?: 0
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Int get() = product.price * quantity
}

data class Banner(
    val tag: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val icon: ImageVector,
    val categoryId: String
)

data class User(
    val name: String,
    val email: String,
    val phone: String = ""
)

data class Address(
    val id: String,
    val label: String,
    val name: String,
    val phone: String,
    val line: String
)

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI("UPI", "Google Pay, PhonePe, Paytm"),
    CARD("Credit / Debit Card", "Visa, Mastercard, RuPay"),
    COD("Cash on Delivery", "Pay when your order arrives")
}

enum class OrderStatus(val label: String) {
    PLACED("Order Placed"),
    PACKED("Packed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered")
}

/** Price breakdown shown on Cart and Checkout. */
data class CartSummary(
    val subtotal: Int,
    val discount: Int,
    val delivery: Int
) {
    val total: Int get() = subtotal - discount + delivery

    companion object {
        const val PROMO_CODE = "CYBITE10"
        const val FREE_DELIVERY_ABOVE = 999
        const val DELIVERY_FEE = 49

        fun from(items: List<CartItem>, promoApplied: Boolean): CartSummary {
            val subtotal = items.sumOf { it.lineTotal }
            val discount = if (promoApplied) subtotal / 10 else 0
            val delivery = if (subtotal == 0 || subtotal >= FREE_DELIVERY_ABOVE) 0 else DELIVERY_FEE
            return CartSummary(subtotal, discount, delivery)
        }
    }
}

data class Order(
    val id: String,
    val items: List<CartItem>,
    val summary: CartSummary,
    val address: Address,
    val payment: PaymentMethod,
    val date: String,
    val status: OrderStatus
)