package com.cybite.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Watch

/** Photos live in res/drawable. This builds the address Coil uses to load them. */
private const val IMG = "android.resource://com.cybite.app/drawable/"

object SampleData {

    val categories = listOf(
        Category("fashion", "Fashion", Icons.Filled.Checkroom),
        Category("electronics", "Electronics", Icons.Filled.Headphones),
        Category("home", "Home", Icons.Filled.Chair),
        Category("beauty", "Beauty", Icons.Filled.Face),
        Category("sports", "Sports", Icons.Filled.SportsSoccer),
        Category("accessories", "Accessories", Icons.Filled.Watch)
    )

    val banners = listOf(
        Banner("UP TO 50% OFF", "Big Fashion Sale", "New styles every week", "Shop Now", Icons.Filled.Checkroom, "fashion"),
        Banner("NEW ARRIVALS", "Audio Fest", "Headphones & earbuds", "Explore", Icons.Filled.Headphones, "electronics"),
        Banner("FLAT 30% OFF", "Home Makeover", "Decor that feels like you", "Shop Now", Icons.Filled.Chair, "home")
    )

    val products = listOf(
        Product("p1", "Oversized Hoodie", "fashion", 1999, 2999, 4.5f, 238, "Soft fleece oversized hoodie with a relaxed fit. Perfect for everyday comfort.", IMG + "hoodie"),
        Product("p2", "Slim Fit Jeans", "fashion", 1599, 2199, 4.3f, 412, "Stretch denim slim fit jeans that stay comfortable all day.", IMG + "jeans"),
        Product("p3", "Summer Dress", "fashion", 1299, 1899, 4.6f, 187, "Lightweight floral dress made from breathable cotton.", IMG + "dress"),
        Product("p4", "Crop Top", "fashion", 799, null, 4.1f, 96, "Casual ribbed crop top, easy to pair with anything.", IMG + "crop_top"),
        Product("p5", "Bass Headphones", "electronics", 4999, 6999, 4.7f, 1024, "Over-ear wireless headphones with deep bass and 30 hour battery.", IMG + "headphones"),
        Product("p6", "Wireless Earbuds", "electronics", 2999, 3999, 4.4f, 876, "True wireless earbuds with noise reduction and a charging case.", IMG + "earbuds"),
        Product("p7", "Smart Watch", "electronics", 3499, 4999, 4.2f, 640, "Fitness tracking, heart rate monitor and 7 day battery life.", IMG + "smartwatch"),
        Product("p8", "Gaming Mouse", "electronics", 1299, null, 4.5f, 321, "Ergonomic RGB gaming mouse with adjustable DPI.", IMG + "mouse"),
        Product("p9", "Table Lamp", "home", 899, 1299, 4.3f, 154, "Minimal warm-light lamp for desks and bedside tables.", IMG + "lamp"),
        Product("p10", "Cushion Set", "home", 699, null, 4.0f, 88, "Set of 4 soft cushion covers in matching tones.", IMG + "cushions"),
        Product("p11", "Face Serum", "beauty", 599, 899, 4.6f, 530, "Vitamin C brightening serum for glowing skin.", IMG + "serum"),
        Product("p12", "Matte Lipstick", "beauty", 399, null, 4.4f, 290, "Long-lasting matte finish in a bold red shade.", IMG + "lipstick"),
        Product("p13", "Running Shoes", "sports", 2499, 3499, 4.5f, 702, "Lightweight cushioned running shoes with breathable mesh.", IMG + "shoes"),
        Product("p14", "Yoga Mat", "sports", 799, 1099, 4.2f, 210, "Non-slip 6mm yoga mat with carry strap.", IMG + "yoga_mat"),
        Product("p15", "Leather Backpack", "accessories", 1799, 2499, 4.4f, 265, "Everyday backpack with a laptop sleeve and multiple pockets.", IMG + "backpack"),
        Product("p16", "Sunglasses", "accessories", 999, null, 4.1f, 143, "UV400 protection with a classic frame.", IMG + "sunglasses")
    )

    val trending: List<Product> get() = products.filter { it.id in listOf("p13", "p5", "p1", "p6", "p7") }
    val featured: List<Product> get() = products.filter { it.oldPrice != null }.take(6)

    fun categoryById(id: String): Category? = categories.find { it.id == id }
    fun productById(id: String): Product? = products.find { it.id == id }
    fun productsOf(categoryId: String): List<Product> =
        if (categoryId == "all") products else products.filter { it.categoryId == categoryId }
}