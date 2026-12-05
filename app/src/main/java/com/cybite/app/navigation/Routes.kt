package com.cybite.app.navigation

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val CART = "cart"
    const val ACCOUNT = "account"
    const val SEARCH = "search"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val WISHLIST = "wishlist"
    const val ADDRESSES = "addresses"

    const val PRODUCT_LIST = "products/{categoryId}"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val ORDER_SUCCESS = "order_success/{orderId}"
    const val ORDER_DETAIL = "order/{orderId}"
    const val LOGIN = "login?redirect={redirect}"
    const val REGISTER = "register?redirect={redirect}"

    fun productList(categoryId: String) = "products/$categoryId"
    fun productDetail(productId: String) = "product/$productId"
    fun orderSuccess(orderId: String) = "order_success/$orderId"
    fun orderDetail(orderId: String) = "order/$orderId"

    /** [redirect] = route to open after login succeeds (empty = just go back). */
    fun login(redirect: String = "") = "login?redirect=$redirect"
    fun register(redirect: String = "") = "register?redirect=$redirect"
}