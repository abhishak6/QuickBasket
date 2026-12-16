package com.example.quickbasket.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class TabItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun QuickBasketApp(viewModel: ShoppingViewModel) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route.orEmpty()
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    val tabs = listOf(
        TabItem("home", "Home", Icons.Filled.Home), TabItem("categories", "Shop", Icons.Filled.Category),
        TabItem("cart", "Basket", Icons.Filled.ShoppingBag), TabItem("orders", "Orders", Icons.Filled.ReceiptLong),
        TabItem("profile", "You", Icons.Filled.PersonOutline)
    )
    val showTabs = current in tabs.map { it.route }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showTabs) NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White, tonalElevation = 0.dp) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = { navController.navigate(tab.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                        icon = {
                            if (tab.route == "cart" && state.itemCount > 0) androidx.compose.material3.BadgedBox(badge = { Badge { Text(state.itemCount.toString()) } }) { Icon(tab.icon, null) }
                            else Icon(tab.icon, null)
                        },
                        label = { Text(tab.label) }, alwaysShowLabel = true
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCategory = { viewModel.category(it); navController.navigate("categories") }, onAllCategories = { viewModel.category(null); navController.navigate("categories") }, onCart = { navController.navigate("cart") }, onSearch = { viewModel.search(it) }) }
            composable("categories") { CategoriesScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCategory = { viewModel.category(it) }) }
            composable("cart") { CartScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCheckout = { navController.navigate("checkout") }, onShop = { navController.navigate("categories") }) }
            composable("orders") { OrdersScreen(state, onProduct = { navController.navigate("product/${it.id}") }, onShop = { navController.navigate("categories") }) }
            composable("profile") { ProfileScreen(state, viewModel, onOrders = { navController.navigate("orders") }, onFavorites = { viewModel.category("FAVORITES"); navController.navigate("categories") }) }
            composable("product/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                ProductDetailsScreen(entry.arguments?.getString("id").orEmpty(), state, viewModel, onBack = { navController.popBackStack() }, onCart = { navController.navigate("cart") })
            }
            composable("checkout") { CheckoutScreen(state, viewModel, onBack = { navController.popBackStack() }, onPlaced = { navController.navigate("orders") { popUpTo("home") } }) }
        }
    }
}
