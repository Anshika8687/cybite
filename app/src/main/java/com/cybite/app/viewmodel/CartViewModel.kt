package com.cybite.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybite.app.data.CartItem
import com.cybite.app.data.CartSummary
import com.cybite.app.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** One instance shared by the whole app (created in CybiteApp). */
class CartViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _promoApplied = MutableStateFlow(false)
    val promoApplied: StateFlow<Boolean> = _promoApplied.asStateFlow()

    /** Subtotal, discount, delivery and total, recalculated automatically. */
    val summary: StateFlow<CartSummary> = combine(_items, _promoApplied) { items, promo ->
        CartSummary.from(items, promo)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CartSummary(0, 0, 0))

    fun addToCart(product: Product, quantity: Int = 1) {
        _items.update { list ->
            val existing = list.find { it.product.id == product.id }
            if (existing == null) list + CartItem(product, quantity)
            else list.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
            }
        }
    }

    fun increase(productId: String) = changeQuantity(productId, +1)

    fun decrease(productId: String) = changeQuantity(productId, -1)

    private fun changeQuantity(productId: String, delta: Int) {
        _items.update { list ->
            list.map {
                if (it.product.id == productId) it.copy(quantity = (it.quantity + delta).coerceIn(1, 10)) else it
            }
        }
    }

    fun remove(productId: String) {
        _items.update { list -> list.filterNot { it.product.id == productId } }
    }

    fun clear() {
        _items.value = emptyList()
        _promoApplied.value = false
    }

    /** Returns true if the code is valid. */
    fun applyPromo(code: String): Boolean {
        val valid = code.trim().equals(CartSummary.PROMO_CODE, ignoreCase = true)
        if (valid) _promoApplied.value = true
        return valid
    }

    fun removePromo() {
        _promoApplied.value = false
    }

    fun toggleFavorite(productId: String) {
        _favorites.update { if (productId in it) it - productId else it + productId }
    }
}