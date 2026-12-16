package com.example.quickbasket.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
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
        TabItem("home", "Home", Icons.Outlined.Home), TabItem("orders", "Order Again", Icons.Outlined.ReceiptLong),
        TabItem("categories", "Categories", Icons.Outlined.Category), TabItem("cart", "Basket", Icons.Outlined.ShoppingBag)
    )
    val showTabs = current in tabs.map { it.route } || current == "profile"
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showTabs) Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(Modifier.weight(1f), color = Color.White, shape = RoundedCornerShape(50.dp), shadowElevation = 10.dp) {
                    Row(Modifier.padding(horizontal = 6.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        tabs.forEach { tab ->
                            val selected = current == tab.route || (current == "profile" && tab.route == "home")
                            Column(Modifier.weight(1f).clickable { navController.navigate(tab.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }.padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(32.dp).background(if (selected) Color(0xFFF8CB46) else Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(tab.icon, null, tint = if (selected) Color(0xFF1C1C1C) else Color(0xFF747B75), modifier = Modifier.size(19.dp))
                                    if (tab.route == "cart" && state.itemCount > 0) Badge(Modifier.align(Alignment.TopEnd)) { Text(state.itemCount.toString()) }
                                }
                                Text(tab.label, color = if (selected) Color(0xFF1C1C1C) else Color(0xFF747B75), fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                            }
                        }
                    }
                }
                Surface(Modifier.size(58.dp).clickable { viewModel.applyCoupon("FRESH10"); navController.navigate("categories") }, color = Color(0xFFF8CB46), shape = CircleShape, shadowElevation = 8.dp) {
                    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Icon(Icons.Filled.LocalOffer, null, tint = Color(0xFF1C1C1C), modifier = Modifier.size(17.dp)); Text("OFFERS", color = Color(0xFF1C1C1C), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding).statusBarsPadding()) {
            composable("home") { HomeScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCategory = { viewModel.category(it); navController.navigate("categories") }, onAllCategories = { viewModel.category(null); navController.navigate("categories") }, onCart = { navController.navigate("cart") }, onProfile = { navController.navigate("profile") }, onSearchOpen = { navController.navigate("search") }) }
            composable("categories") { CategoriesScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCategory = { viewModel.category(it) }) }
            composable("cart") { CartScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onCheckout = { navController.navigate("checkout") }, onShop = { navController.navigate("categories") }) }
            composable("orders") { OrdersScreen(state, onProduct = { navController.navigate("product/${it.id}") }, onShop = { navController.navigate("categories") }) }
            composable("profile") { ProfileScreen(state, viewModel, onOrders = { navController.navigate("orders") }, onFavorites = { viewModel.category("FAVORITES"); navController.navigate("categories") }) }
            composable("search") { SearchScreen(state, viewModel, onProduct = { navController.navigate("product/${it.id}") }, onBack = { navController.popBackStack() }) }
            composable("product/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                ProductDetailsScreen(entry.arguments?.getString("id").orEmpty(), state, viewModel, onBack = { navController.popBackStack() }, onCart = { navController.navigate("cart") })
            }
            composable("checkout") { CheckoutScreen(state, viewModel, onBack = { navController.popBackStack() }, onPlaced = { navController.navigate("orders") { popUpTo("home") } }) }
        }
    }
}
