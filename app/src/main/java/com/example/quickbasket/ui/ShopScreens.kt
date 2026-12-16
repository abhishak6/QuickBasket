package com.example.quickbasket.ui

import androidx.compose.foundation.background
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.example.quickbasket.data.Catalog
import com.example.quickbasket.data.GroceryCategory
import com.example.quickbasket.data.Product
import java.text.SimpleDateFormat
import java.util.Date

private val Ink = Color(0xFF202820)
private val Muted = Color(0xFF7A8379)
private val Green = Color(0xFF287A45)
private val Pale = Color(0xFFF4F7F1)
private val Line = Color(0xFFE8ECE5)

@Composable
private fun PageTitle(title: String, subtitle: String? = null, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        }
        if (action != null && onAction != null) TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(action, color = Green, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun ProductImage(product: Product, modifier: Modifier = Modifier, radius: Int = 14) {
    Box(modifier.clip(RoundedCornerShape(radius.dp)).background(Color(0xFFF1F4EE)), contentAlignment = Alignment.Center) {
        Text("🥬", fontSize = 30.sp)
        AsyncImage(model = product.imageUrl, contentDescription = product.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun QtyControl(count: Int, onChange: (Int) -> Unit, compact: Boolean = false) {
    val height = if (compact) 34.dp else 42.dp
    Surface(modifier = Modifier.animateContentSize(), color = Green, shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.height(height), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange(-1) }, modifier = Modifier.size(height)) { Icon(Icons.Filled.Remove, "Remove one", tint = Color.White, modifier = Modifier.size(17.dp)) }
            Text(count.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            IconButton(onClick = { onChange(1) }, modifier = Modifier.size(height)) { Icon(Icons.Filled.Add, "Add one", tint = Color.White, modifier = Modifier.size(17.dp)) }
        }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit, label: String = "ADD") {
    OutlinedButton(onClick, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 17.dp, vertical = 0.dp), modifier = Modifier.height(36.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        if (label == "ADD") { Spacer(Modifier.width(5.dp)); Icon(Icons.Filled.Add, null, modifier = Modifier.size(15.dp)) }
    }
}

@Composable
private fun ProductCard(product: Product, state: ShopState, viewModel: ShoppingViewModel, onClick: () -> Unit, wide: Boolean = false) {
    val width = if (wide) 168.dp else 158.dp
    Card(modifier = Modifier.width(width).animateContentSize().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(10.dp)) {
            Box(Modifier.fillMaxWidth()) {
                ProductImage(product, Modifier.fillMaxWidth().height(128.dp))
                if (product.badge.isNotBlank()) Surface(Modifier.align(Alignment.TopStart).padding(7.dp), color = Color.White.copy(alpha = .94f), shape = RoundedCornerShape(5.dp)) { Text(product.badge, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), color = Green, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .35.sp) }
            }
            Spacer(Modifier.height(9.dp))
            Text(product.name, fontSize = 14.sp, color = Ink, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(product.unit, fontSize = 11.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("₹${product.price}", fontSize = 14.sp, color = Ink, fontWeight = FontWeight.Bold)
                    if (product.mrp > product.price) Text("₹${product.mrp}", fontSize = 10.sp, color = Muted, textDecoration = TextDecoration.LineThrough)
                }
                val count = state.quantities[product.id] ?: 0
                if (count == 0) AddButton(onClick = { viewModel.add(product) }) else QtyControl(count, onChange = { viewModel.changeQuantity(product, it) }, compact = true)
            }
        }
    }
}

@Composable
private fun CategoryTile(category: GroceryCategory, selected: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.width(91.dp).clip(RoundedCornerShape(16.dp)).background(if (selected) Color(0xFFE2F1E3) else Color(category.tint)).clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(category.emoji, fontSize = 26.sp)
        Spacer(Modifier.height(7.dp))
        Text(category.name.replace(" & ", " &\n"), color = Ink, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 13.sp, textAlign = TextAlign.Center, minLines = 2)
    }
}

@Composable
fun HomeScreen(state: ShopState, viewModel: ShoppingViewModel, onProduct: (Product) -> Unit, onCategory: (String) -> Unit, onAllCategories: () -> Unit, onCart: () -> Unit, onSearch: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFF8F9F5)), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Text("●", color = Green, fontSize = 13.sp); Spacer(Modifier.width(5.dp)); Text("QUICK", color = Ink, fontWeight = FontWeight.Black, fontSize = 19.sp, letterSpacing = (-.7).sp); Text("BASKET", color = Green, fontWeight = FontWeight.Black, fontSize = 19.sp, letterSpacing = (-.7).sp) }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 7.dp)) { Icon(Icons.Filled.LocationOn, null, tint = Green, modifier = Modifier.size(16.dp)); Text("Delivering to", color = Muted, fontSize = 11.sp); Text("  Home · Indiranagar", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold); Text("⌄", color = Green, fontSize = 15.sp, modifier = Modifier.padding(start = 3.dp)) }
                }
                Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFE7F1E5)).clickable(onClick = onCart), contentAlignment = Alignment.Center) { Icon(Icons.Filled.ShoppingBag, "Basket", tint = Green) }
            }
        }
        item { SearchBar(state.searchQuery, onSearch, Modifier.fillMaxWidth()) }
        if (state.searchQuery.isNotBlank()) {
            val results = Catalog.products.filter { it.name.contains(state.searchQuery, true) || it.category.contains(state.searchQuery, true) }
            item { Column(verticalArrangement = Arrangement.spacedBy(11.dp)) { PageTitle("Search results", "${results.size} fresh finds"); ProductRail(results, state, viewModel, onProduct) } }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFFEAF3E6), modifier = Modifier.fillMaxWidth().height(166.dp).clickable(onClick = onAllCategories)) {
                Row(Modifier.fillMaxSize().padding(start = 21.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.1f)) {
                        Text("FRESH FINDS,\nAT YOUR DOOR.", color = Color(0xFF173B27), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 24.sp, letterSpacing = (-.45).sp)
                        Text("Groceries in 10 minutes", color = Color(0xFF4E6D53), fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                        Spacer(Modifier.height(12.dp)); Surface(color = Green, shape = RoundedCornerShape(8.dp)) { Text("SHOP FRESH  →", Modifier.clickable(onClick = onAllCategories).padding(horizontal = 12.dp, vertical = 8.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    }
                    Box(Modifier.weight(.9f).fillMaxSize(), contentAlignment = Alignment.Center) { Text("🥬", fontSize = 78.sp) }
                }
            }
        }
        item { Column(verticalArrangement = Arrangement.spacedBy(11.dp)) { PageTitle("Shop by category", action = "See all", onAction = onAllCategories); LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) { items(Catalog.categories) { CategoryTile(it, onClick = { onCategory(it.name) }) } } } }
        item { Column(verticalArrangement = Arrangement.spacedBy(11.dp)) { PageTitle("Bestsellers", "Loved by your neighbourhood", action = "View all", onAction = onAllCategories); ProductRail(Catalog.products.filter { it.popular }.take(5), state, viewModel, onProduct) } }
        item {
            Surface(color = Color(0xFFFFF1E4), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { viewModel.applyCoupon("FRESH10"); onAllCategories() }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Icon(Icons.Filled.LocalOffer, null, tint = Color(0xFFD7783F)) }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text("A little treat for your first basket", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold); Text("Use FRESH10 and save up to ₹100", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp)) }
                    Icon(Icons.Filled.ArrowForward, null, tint = Green, modifier = Modifier.size(18.dp))
                }
            }
        }
        item { Column(verticalArrangement = Arrangement.spacedBy(11.dp)) { PageTitle("Picked for you", "Good things, chosen fresh"); ProductRail(Catalog.products.filterNot { it.popular }.take(5), state, viewModel, onProduct) } }
        if (state.recentlyViewed.isNotEmpty()) item { Column(verticalArrangement = Arrangement.spacedBy(11.dp)) { PageTitle("Recently viewed"); ProductRail(state.recentlyViewed.mapNotNull(Catalog::find), state, viewModel, onProduct) } }
    }
}

@Composable
private fun SearchBar(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(14.dp), shadowElevation = 1.dp) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Search, null, tint = Green, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp))
            BasicTextField(value, onChange, Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 14.sp), decorationBox = { inner -> if (value.isEmpty()) Text("Search fruits, milk, snacks...", color = Color(0xFF9AA198), fontSize = 13.sp); inner() })
        }
    }
}

@Composable
private fun ProductRail(products: List<Product>, state: ShopState, viewModel: ShoppingViewModel, onProduct: (Product) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp), contentPadding = PaddingValues(end = 2.dp)) { items(products, key = { it.id }) { ProductCard(it, state, viewModel, onClick = { onProduct(it) }) } }
}

@Composable
fun CategoriesScreen(state: ShopState, viewModel: ShoppingViewModel, onProduct: (Product) -> Unit, onCategory: (String?) -> Unit) {
    val selected = state.selectedCategory
    val products = when (selected) {
        "FAVORITES" -> Catalog.products.filter { it.id in state.favoriteIds }
        null -> Catalog.products.filter { state.searchQuery.isBlank() || it.name.contains(state.searchQuery, true) || it.category.contains(state.searchQuery, true) }
        else -> Catalog.products.filter { it.category == selected && (state.searchQuery.isBlank() || it.name.contains(state.searchQuery, true)) }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9F5)).padding(horizontal = 18.dp)) {
        Column(Modifier.padding(top = 16.dp, bottom = 12.dp)) { PageTitle(if (selected == "FAVORITES") "Your favourites" else "All groceries", "A good day starts with good food"); Spacer(Modifier.height(13.dp)); SearchBar(state.searchQuery, viewModel::search, Modifier.fillMaxWidth()) }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            item { FilterPill("All", selected == null, onClick = { onCategory(null) }) }
            items(Catalog.categories) { category -> FilterPill(category.emoji + " " + category.name, selected == category.name, onClick = { onCategory(category.name) }) }
        }
        if (products.isEmpty()) EmptyState("No groceries found", "Try another search or category.", "Browse all", onAction = { viewModel.category(null); viewModel.search("") })
        else LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(products, key = { it.id }) { ProductCard(it, state, viewModel, onClick = { onProduct(it) }, wide = true) }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(Modifier.clickable(onClick = onClick), shape = RoundedCornerShape(20.dp), color = if (selected) Green else Color.White, border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Line)) { Text(label, Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = if (selected) Color.White else Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun ProductDetailsScreen(id: String, state: ShopState, viewModel: ShoppingViewModel, onBack: () -> Unit, onCart: () -> Unit) {
    val product = Catalog.find(id)
    if (product == null) { EmptyState("Product unavailable", "This item could not be found.", "Go back", onBack); return }
    LaunchedEffect(id) { viewModel.viewed(id) }
    val count = state.quantities[id] ?: 0
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Ink) }
            Text("Product details", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { viewModel.toggleFavorite(id) }) { Icon(if (id in state.favoriteIds) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favourite", tint = if (id in state.favoriteIds) Color(0xFFD65D62) else Ink) }
        }
        ProductImage(product, Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 18.dp), radius = 24)
        Column(Modifier.weight(1f).padding(horizontal = 22.dp, vertical = 20.dp)) {
            if (product.badge.isNotBlank()) Text(product.badge, color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
            Text(product.name, fontSize = 25.sp, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text(product.unit, fontSize = 14.sp, color = Muted, modifier = Modifier.padding(top = 5.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 15.dp)) { Text("₹${product.price}", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink); if (product.mrp > product.price) { Text("  ₹${product.mrp}", fontSize = 15.sp, textDecoration = TextDecoration.LineThrough, color = Muted); Text("  ${product.discount}% OFF", fontSize = 11.sp, color = Green, fontWeight = FontWeight.Bold) } }
            Divider(Modifier.padding(vertical = 17.dp), color = Line)
            Text("About this item", fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Bold)
            Text(product.description, fontSize = 14.sp, color = Muted, lineHeight = 21.sp, modifier = Modifier.padding(top = 7.dp))
            Text("Freshness you can feel good about.", fontSize = 12.sp, color = Green, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 17.dp))
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (count == 0) Button(onClick = { viewModel.add(product) }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Add to basket · ₹${product.price}", fontWeight = FontWeight.Bold) }
            else { QtyControl(count, { viewModel.changeQuantity(product, it) }); Button(onClick = onCart, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Go to basket", fontWeight = FontWeight.Bold) } }
        }
    }
}

@Composable
fun CartScreen(state: ShopState, viewModel: ShoppingViewModel, onProduct: (Product) -> Unit, onCheckout: () -> Unit, onShop: () -> Unit) {
    if (state.itemCount == 0) { EmptyState("Your basket is taking a breather", "Add a few fresh favourites and we’ll bring them over.", "Explore groceries", onAction = onShop); return }
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9F5))) {
        Column(Modifier.weight(1f)) {
            LazyColumn(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { PageTitle("Your basket", "${state.itemCount} items · delivered in 10 mins") }
                items(state.quantities.keys.toList(), key = { it }) { id -> Catalog.find(id)?.let { CartItemRow(it, state.quantities[id] ?: 0, viewModel, onClick = { onProduct(it) }) } }
                item { AddMoreBanner(onClick = { viewModel.category(null) }) }
                item { CouponCard(state, viewModel) }
                item { BillDetails(state) }
            }
        }
        Surface(color = Color.White, shadowElevation = 8.dp) { Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("₹${state.total}", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("TOTAL · incl. delivery", color = Muted, fontSize = 10.sp, letterSpacing = .3.sp) }
            Button(onClick = onCheckout, shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Green), contentPadding = PaddingValues(horizontal = 19.dp, vertical = 14.dp)) { Text("Continue", fontWeight = FontWeight.Bold); Spacer(Modifier.width(10.dp)); Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(17.dp)) }
        } }
    }
}

@Composable
private fun CartItemRow(product: Product, count: Int, viewModel: ShoppingViewModel, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductImage(product, Modifier.size(76.dp).clickable(onClick = onClick), radius = 12)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(product.name, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1); Text(product.unit, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp)); Text("₹${product.price * count}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp)) }
            QtyControl(count, { viewModel.changeQuantity(product, it) }, compact = true)
        }
    }
}

@Composable
private fun AddMoreBanner(onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), color = Color(0xFFEAF3E6), shape = RoundedCornerShape(15.dp)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Text("🥕", fontSize = 23.sp); Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text("Forgot something?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text("Add more fresh finds", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp)) }; Icon(Icons.Filled.ArrowForward, null, tint = Green) } }
}

@Composable
private fun CouponCard(state: ShopState, viewModel: ShoppingViewModel) {
    var code by remember { mutableStateOf("") }
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.LocalOffer, null, tint = Green, modifier = Modifier.size(18.dp)); Text("  Have a coupon?", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink) }
            Spacer(Modifier.height(11.dp))
            if (state.coupon != null) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFEAF4E9)).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) { Text(if (state.couponDiscount > 0) "✓  ${state.coupon} applied · save ₹${state.couponDiscount}" else "✓  ${state.coupon} saved · add more to unlock", Modifier.weight(1f), color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold); IconButton(onClick = viewModel::removeCoupon, modifier = Modifier.size(28.dp)) { Icon(Icons.Filled.Close, "Remove coupon", tint = Green, modifier = Modifier.size(16.dp)) } }
            else Row(verticalAlignment = Alignment.CenterVertically) { OutlinedTextField(code, { code = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Enter code", fontSize = 13.sp) }, shape = RoundedCornerShape(10.dp)); Spacer(Modifier.width(8.dp)); TextButton(onClick = { viewModel.applyCoupon(code) }) { Text("APPLY", color = Green, fontWeight = FontWeight.Bold) } }
            Text("Try FRESH10 · 10% off   |   FIRST50 · ₹50 off", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 9.dp))
        }
    }
}

@Composable
private fun BillDetails(state: ShopState) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text("Bill details", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            BillRow("Item total", "₹${state.subtotal}")
            BillRow("Delivery fee", if (state.delivery == 0) "FREE" else "₹${state.delivery}", if (state.delivery == 0) Green else Ink)
            if (state.couponDiscount > 0) BillRow("Coupon savings", "−₹${state.couponDiscount}", Green)
            Divider(color = Line)
            BillRow("To pay", "₹${state.total}", Ink, bold = true)
            if (state.subtotal < 299) Text("Add ₹${299 - state.subtotal} more for free delivery", color = Green, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BillRow(label: String, amount: String, color: Color = Muted, bold: Boolean = false) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = if (bold) Ink else Muted, fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal); Text(amount, color = color, fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium) } }

@Composable
fun CheckoutScreen(state: ShopState, viewModel: ShoppingViewModel, onBack: () -> Unit, onPlaced: () -> Unit) {
    var address by remember { mutableStateOf("221, 12th Main Road, Indiranagar, Bengaluru") }
    var name by remember { mutableStateOf("Aarav Mehta") }
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9F5))) {
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.Filled.ArrowBack, "Back") }; Text("Checkout", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { CheckoutSection("DELIVERY ADDRESS", "⌖") { OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true); Spacer(Modifier.height(8.dp)); OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), minLines = 2); TextButton(onClick = { address = "221, 12th Main Road, Indiranagar, Bengaluru" }) { Text("Change address", color = Green) } } }
            item { CheckoutSection("PAYMENT METHOD", "₹") { Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = true, onClick = {}); Column { Text("Cash on Delivery", color = Ink, fontWeight = FontWeight.SemiBold); Text("Pay when your groceries arrive", color = Muted, fontSize = 12.sp) } } } }
            item { CheckoutSection("ORDER SUMMARY", "▤") { state.quantities.forEach { (id, qty) -> Catalog.find(id)?.let { BillRow("${it.name} × $qty", "₹${it.price * qty}") } }; Divider(Modifier.padding(vertical = 10.dp), color = Line); BillRow("Item total", "₹${state.subtotal}"); BillRow("Delivery fee", if (state.delivery == 0) "FREE" else "₹${state.delivery}"); if (state.couponDiscount > 0) BillRow("Coupon savings", "−₹${state.couponDiscount}", Green); Divider(Modifier.padding(vertical = 3.dp), color = Line); BillRow("Amount to pay", "₹${state.total}", Ink, bold = true) } }
            item { Text("By placing this order, you agree to our terms. This demo uses Cash on Delivery only.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp) }
        }
        Surface(color = Color.White, shadowElevation = 8.dp) { Button(onClick = { viewModel.placeOrder(); onPlaced() }, enabled = state.itemCount > 0 && address.isNotBlank(), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp).height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Place order · ₹${state.total}", fontWeight = FontWeight.Bold, fontSize = 15.sp) } }
    }
}

@Composable
private fun CheckoutSection(title: String, symbol: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.fillMaxWidth().padding(16.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Text(symbol, color = Green, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text("  $title", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp) }; Divider(Modifier.padding(vertical = 12.dp), color = Line); content() } }
}

@Composable
fun OrdersScreen(state: ShopState, onProduct: (Product) -> Unit, onShop: () -> Unit) {
    if (state.orders.isEmpty()) { EmptyState("No orders yet", "Your next favourite is only a few taps away.", "Start shopping", onShop); return }
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFF8F9F5)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { PageTitle("Your orders", "A little history of the good stuff") }
        items(state.orders, key = { it.id }) { order ->
            val summary = order.itemSummary.split(",").mapNotNull { item -> val parts = item.split(":"); val product = parts.getOrNull(0)?.let(Catalog::find); if (product != null) product to (parts.getOrNull(1)?.toIntOrNull() ?: 1) else null }
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFEAF3E6)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.CheckCircle, null, tint = Green, modifier = Modifier.size(20.dp)) }; Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(order.status, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text(SimpleDateFormat("EEE, d MMM · h:mm a", LocalLocale.current.platformLocale).format(Date(order.placedAt)), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp)) }; Text("₹${order.total}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                    Divider(Modifier.padding(vertical = 13.dp), color = Line)
                    Text(summary.joinToString(" · ") { "${it.first.name} × ${it.second}" }, color = Muted, fontSize = 12.sp, maxLines = 2)
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text("●", color = Green); Text("  ${order.status}", color = Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); TextButton(onClick = { summary.firstOrNull()?.first?.let(onProduct) }, contentPadding = PaddingValues(0.dp)) { Text("Order again", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold) } }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(state: ShopState, viewModel: ShoppingViewModel, onOrders: () -> Unit, onFavorites: () -> Unit) {
    var showAddressDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var newAddress by remember { mutableStateOf("") }
    var savedAddress by remember { mutableStateOf("221, 12th Main Road · Indiranagar") }
    var notifications by remember { mutableStateOf(true) }
    if (showAddressDialog) AlertDialog(
        onDismissRequest = { showAddressDialog = false },
        title = { Text("Add a delivery address") },
        text = { OutlinedTextField(newAddress, { newAddress = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Street, area and city") }, minLines = 2) },
        confirmButton = { TextButton(onClick = { if (newAddress.isNotBlank()) savedAddress = newAddress; showAddressDialog = false; newAddress = "" }) { Text("Save address", color = Green) } },
        dismissButton = { TextButton(onClick = { showAddressDialog = false }) { Text("Cancel") } }
    )
    if (showSettingsDialog) AlertDialog(
        onDismissRequest = { showSettingsDialog = false },
        title = { Text("Preferences") },
        text = { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = notifications, onCheckedChange = { notifications = it }); Text("Order and offer notifications", fontSize = 14.sp, color = Ink) } },
        confirmButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("Done", color = Green) } }
    )
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFF8F9F5)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item { PageTitle("Your profile", "The little details that make it yours") }
        item { Surface(color = Color(0xFFEAF3E6), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(56.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Text("AM", color = Green, fontWeight = FontWeight.Bold, fontSize = 18.sp) }; Column(Modifier.padding(start = 13.dp)) { Text("Aarav Mehta", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text("aarav.mehta@email.com", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) } } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) { ProfileStat("${state.orders.size}", "Orders", Modifier.weight(1f), onOrders); ProfileStat("${state.favoriteIds.size}", "Favourites", Modifier.weight(1f), onFavorites); ProfileStat("${state.itemCount}", "In basket", Modifier.weight(1f), { }) } }
        item { ProfileGroup("SAVED ADDRESSES") { ProfileRow("⌂", "Home", savedAddress, { showAddressDialog = true }); Divider(color = Line); ProfileRow("+", "Add a new address", "Save another delivery spot", { showAddressDialog = true }) } }
        item { ProfileGroup("YOUR QUICKBASKET") { ProfileRow("♡", "Favourites", "${state.favoriteIds.size} items saved", onFavorites); Divider(color = Line); ProfileRow("▤", "Order history", "${state.orders.size} previous orders", onOrders); Divider(color = Line); ProfileRow("⚙", "Settings", "Notifications · preferences", { showSettingsDialog = true }) } }
        item { Text("Made for fresher, happier days.", Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = TextAlign.Center, fontSize = 12.sp, color = Muted) }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(15.dp), color = Color.White) { Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = Green, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text(label, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp)) } }
}

@Composable
private fun ProfileGroup(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp)) { Text(title, color = Muted, fontSize = 10.sp, letterSpacing = .7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp)); content() } }
}

@Composable
private fun ProfileRow(symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Text(symbol, color = Green, fontSize = 20.sp, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center); Column(Modifier.weight(1f).padding(start = 8.dp)) { Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Text(subtitle, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp)) }; Icon(Icons.Filled.ArrowForward, null, tint = Muted, modifier = Modifier.size(16.dp)) }
}

@Composable
private fun EmptyState(title: String, description: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9F5)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(104.dp).clip(CircleShape).background(Color(0xFFEAF3E6)), contentAlignment = Alignment.Center) { Text("🧺", fontSize = 46.sp) }
        Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 20.dp))
        Text(description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        if (action != null && onAction != null) Button(onClick = onAction, modifier = Modifier.padding(top = 20.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text(action, fontWeight = FontWeight.Bold) }
    }
}
