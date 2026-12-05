package com.cybite.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cybite.app.ui.screens.AccountScreen
import com.cybite.app.ui.screens.AddressesScreen
import com.cybite.app.ui.screens.CartScreen
import com.cybite.app.ui.screens.CategoryScreen
import com.cybite.app.ui.screens.CheckoutScreen
import com.cybite.app.ui.screens.HomeScreen
import com.cybite.app.ui.screens.LoginScreen
import com.cybite.app.ui.screens.OrderDetailScreen
import com.cybite.app.ui.screens.OrderSuccessScreen
import com.cybite.app.ui.screens.OrdersScreen
import com.cybite.app.ui.screens.ProductDetailScreen
import com.cybite.app.ui.screens.ProductListScreen
import com.cybite.app.ui.screens.RegisterScreen
import com.cybite.app.ui.screens.SearchScreen
import com.cybite.app.ui.screens.SplashScreen
import com.cybite.app.ui.screens.WishlistScreen
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.AuthViewModel
import com.cybite.app.viewmodel.CartViewModel
import com.cybite.app.viewmodel.OrderViewModel
import com.cybite.app.viewmodel.SearchViewModel
import kotlinx.coroutines.launch

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    BottomItem(Routes.CATEGORIES, "Categories", Icons.Outlined.Category, Icons.Filled.Category),
    BottomItem(Routes.CART, "Cart", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart),
    BottomItem(Routes.ACCOUNT, "Account", Icons.Outlined.Person, Icons.Filled.Person)
)

/** Screens that have their own bottom action bar, so snackbars must sit above it. */
private val routesWithActionBar = listOf(
    Routes.PRODUCT_DETAIL,
    Routes.CHECKOUT,
    Routes.CART,
    Routes.ORDER_DETAIL,
    Routes.ADDRESSES
)

@Composable
fun CybiteApp() {
    val navController = rememberNavController()
    val cartVm: CartViewModel = viewModel()
    val searchVm: SearchViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()
    val orderVm: OrderViewModel = viewModel()

    val cartItems by cartVm.items.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }
    val user by authVm.user.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomItems.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // after login/register: go to the screen the user wanted, or just go back
    val finishAuth: (String) -> Unit = { redirect ->
        if (redirect.isNotBlank()) {
            navController.navigate(redirect) { popUpTo(Routes.LOGIN) { inclusive = true } }
        } else {
            navController.popBackStack(Routes.LOGIN, inclusive = true)
        }
    }

    // keep snackbars clear of the system bar and of screens with their own bottom bar
    val snackbarModifier = Modifier
        .then(if (showBottomBar) Modifier else Modifier.navigationBarsPadding())
        .padding(bottom = if (currentRoute in routesWithActionBar) 84.dp else 0.dp)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = snackbarModifier) },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(tween(350)) { it } + fadeIn(),
                exit = slideOutVertically(tween(250)) { it } + fadeOut()
            ) {
                CybiteBottomBar(currentRoute, cartCount, navigateTopLevel)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(200)) }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }   // splash removed from back stack
                    }
                })
            }

            composable(Routes.HOME) {
                HomeScreen(
                    cartVm = cartVm,
                    onSearchClick = { navController.navigate(Routes.SEARCH) },
                    onCategoryClick = { navController.navigate(Routes.productList(it)) },
                    onSeeAllCategories = { navigateTopLevel(Routes.CATEGORIES) },
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onSeeAllProducts = { navController.navigate(Routes.productList("all")) },
                    showMessage = showMessage,
                    userName = user?.name?.substringBefore(" ") ?: "Guest"
                )
            }

            composable(Routes.CATEGORIES) {
                CategoryScreen(
                    onSearchClick = { navController.navigate(Routes.SEARCH) },
                    onCategoryClick = { navController.navigate(Routes.productList(it)) }
                )
            }

            composable(Routes.SEARCH) {
                SearchScreen(
                    searchVm = searchVm,
                    cartVm = cartVm,
                    onBack = { navController.popBackStack() },
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    showMessage = showMessage
                )
            }

            composable(
                Routes.PRODUCT_LIST,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("categoryId") ?: "all"
                ProductListScreen(
                    categoryId = id,
                    cartVm = cartVm,
                    onBack = { navController.popBackStack() },
                    onSearchClick = { navController.navigate(Routes.SEARCH) },
                    onCartClick = { navigateTopLevel(Routes.CART) },
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    showMessage = showMessage
                )
            }

            composable(
                Routes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("productId") ?: ""
                ProductDetailScreen(
                    productId = id,
                    cartVm = cartVm,
                    onBack = { navController.popBackStack() },
                    onBuyNow = { navigateTopLevel(Routes.CART) },
                    showMessage = showMessage
                )
            }

            composable(Routes.CART) {
                CartScreen(
                    cartVm = cartVm,
                    onCheckout = {
                        // checkout needs a logged-in user
                        if (user != null) navController.navigate(Routes.CHECKOUT)
                        else navController.navigate(Routes.login(Routes.CHECKOUT))
                    },
                    onShopNow = { navigateTopLevel(Routes.HOME) },
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    showMessage = showMessage
                )
            }

            composable(Routes.CHECKOUT) {
                CheckoutScreen(
                    cartVm = cartVm,
                    orderVm = orderVm,
                    userName = user?.name ?: "",
                    onBack = { navController.popBackStack() },
                    onOrderPlaced = { orderId ->
                        navController.navigate(Routes.orderSuccess(orderId)) {
                            popUpTo(Routes.CHECKOUT) { inclusive = true }
                        }
                    },
                    showMessage = showMessage
                )
            }

            composable(
                Routes.ORDER_SUCCESS,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: ""
                OrderSuccessScreen(
                    orderId = orderId,
                    orderVm = orderVm,
                    onViewOrders = {
                        navController.navigate(Routes.ORDERS) { popUpTo(Routes.HOME) }
                    },
                    onContinueShopping = { navigateTopLevel(Routes.HOME) }
                )
            }

            composable(
                Routes.LOGIN,
                arguments = listOf(navArgument("redirect") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                val redirect = entry.arguments?.getString("redirect") ?: ""
                LoginScreen(
                    authVm = authVm,
                    onLoggedIn = { finishAuth(redirect) },
                    onRegisterClick = { navController.navigate(Routes.register(redirect)) },
                    onBack = { navController.popBackStack() },
                    showMessage = showMessage
                )
            }

            composable(
                Routes.REGISTER,
                arguments = listOf(navArgument("redirect") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                val redirect = entry.arguments?.getString("redirect") ?: ""
                RegisterScreen(
                    authVm = authVm,
                    onRegistered = { finishAuth(redirect) },
                    onLoginClick = { navController.popBackStack() },
                    onBack = { navController.popBackStack() },
                    showMessage = showMessage
                )
            }

            // ---------- Day 4 screens ----------
            composable(Routes.ACCOUNT) {
                AccountScreen(
                    authVm = authVm,
                    cartVm = cartVm,
                    orderVm = orderVm,
                    onLogin = { navController.navigate(Routes.login()) },
                    onRegister = { navController.navigate(Routes.register()) },
                    onOrders = { navController.navigate(Routes.ORDERS) },
                    onWishlist = { navController.navigate(Routes.WISHLIST) },
                    onAddresses = { navController.navigate(Routes.ADDRESSES) },
                    showMessage = showMessage
                )
            }

            composable(Routes.ORDERS) {
                OrdersScreen(
                    orderVm = orderVm,
                    onBack = { navController.popBackStack() },
                    onOrderClick = { navController.navigate(Routes.orderDetail(it)) }
                )
            }

            composable(
                Routes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: ""
                OrderDetailScreen(
                    orderId = orderId,
                    orderVm = orderVm,
                    cartVm = cartVm,
                    onBack = { navController.popBackStack() },
                    onReorder = { navigateTopLevel(Routes.CART) },
                    showMessage = showMessage
                )
            }

            composable(Routes.WISHLIST) {
                WishlistScreen(
                    cartVm = cartVm,
                    onBack = { navController.popBackStack() },
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onShopNow = { navigateTopLevel(Routes.HOME) },
                    showMessage = showMessage
                )
            }

            composable(Routes.ADDRESSES) {
                AddressesScreen(
                    orderVm = orderVm,
                    userName = user?.name ?: "",
                    onBack = { navController.popBackStack() },
                    showMessage = showMessage
                )
            }
        }
    }
}

@Composable
private fun CybiteBottomBar(currentRoute: String?, cartCount: Int, onItemClick: (String) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        bottomItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onItemClick(item.route) },
                icon = {
                    BadgedBox(badge = {
                        if (item.route == Routes.CART && cartCount > 0) Badge { Text("$cartCount") }
                    }) {
                        Icon(if (selected) item.selectedIcon else item.icon, item.label)
                    }
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CybiteRed,
                    selectedTextColor = CybiteRed,
                    indicatorColor = CybiteBlush2,
                    unselectedIconColor = CybiteGrey,
                    unselectedTextColor = CybiteGrey
                )
            )
        }
    }
}