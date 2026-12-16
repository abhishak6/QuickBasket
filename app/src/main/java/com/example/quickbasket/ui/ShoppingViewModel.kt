package com.example.quickbasket.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quickbasket.data.BasketRepository
import com.example.quickbasket.data.Product
import com.example.quickbasket.data.SavedOrder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShopState(
    val quantities: Map<String, Int> = emptyMap(),
    val orders: List<SavedOrder> = emptyList(),
    val coupon: String? = null,
    val couponDiscount: Int = 0,
    val favoriteIds: Set<String> = setOf("avocado", "strawberry"),
    val recentlyViewed: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val message: String? = null
) {
    val itemCount get() = quantities.values.sum()
    val subtotal get() = quantities.entries.sumOf { (id, count) -> (com.example.quickbasket.data.Catalog.find(id)?.price ?: 0) * count }
    val delivery get() = if (subtotal == 0 || subtotal >= 299) 0 else 25
    val total get() = (subtotal - couponDiscount + delivery).coerceAtLeast(0)
    fun discountFor(code: String?, amount: Int): Int = when (code) {
        "FRESH10" -> if (amount >= 199) (amount * 10 / 100).coerceAtMost(100) else 0
        "FIRST50" -> if (amount >= 299) 50 else 0
        else -> 0
    }
}

class ShoppingViewModel(private val repository: BasketRepository) : ViewModel() {
    private val mutableState = kotlinx.coroutines.flow.MutableStateFlow(ShopState())
    val state: StateFlow<ShopState> = combine(repository.basket, repository.orders) { basket, orders ->
        ShopState(quantities = basket.associate { it.productId to it.quantity }, orders = orders)
    }.combine(mutableState) { db, local ->
        db.copy(coupon = local.coupon, couponDiscount = db.discountFor(local.coupon, db.subtotal), favoriteIds = local.favoriteIds,
            recentlyViewed = local.recentlyViewed, searchQuery = local.searchQuery, selectedCategory = local.selectedCategory, message = local.message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShopState())

    fun changeQuantity(product: Product, delta: Int = 1) {
        viewModelScope.launch { repository.setQuantity(product.id, (state.value.quantities[product.id] ?: 0) + delta) }
    }
    fun add(product: Product) = changeQuantity(product, 1)
    fun quantity(id: String) = state.value.quantities[id] ?: 0
    fun toggleFavorite(id: String) {
        mutableState.value = mutableState.value.let { old -> old.copy(favoriteIds = if (id in old.favoriteIds) old.favoriteIds - id else old.favoriteIds + id) }
    }
    fun viewed(id: String) {
        mutableState.value = mutableState.value.copy(recentlyViewed = (listOf(id) + mutableState.value.recentlyViewed.filterNot { it == id }).take(8))
    }
    fun search(query: String) { mutableState.value = mutableState.value.copy(searchQuery = query) }
    fun category(category: String?) { mutableState.value = mutableState.value.copy(selectedCategory = category) }
    fun applyCoupon(codeInput: String) {
        val code = codeInput.trim().uppercase()
        val subtotal = state.value.subtotal
        val validCode = code == "FRESH10" || code == "FIRST50"
        val discount = state.value.discountFor(code, subtotal)
        mutableState.value = mutableState.value.copy(coupon = if (validCode) code else null, couponDiscount = discount,
            message = when {
                discount > 0 -> "$code applied — you saved ₹$discount"
                validCode -> "$code saved. Add ₹${(if (code == "FIRST50") 299 else 199) - subtotal} more to unlock it"
                else -> "That coupon code isn’t available"
            })
    }
    fun removeCoupon() { mutableState.value = mutableState.value.copy(coupon = null, couponDiscount = 0, message = "Coupon removed") }
    fun clearMessage() { mutableState.value = mutableState.value.copy(message = null) }
    fun placeOrder() {
        val snapshot = state.value
        if (snapshot.itemCount == 0) return
        viewModelScope.launch {
            val summary = snapshot.quantities.entries.joinToString(",") { "${it.key}:${it.value}" }
            repository.placeOrder(SavedOrder(placedAt = System.currentTimeMillis(), itemSummary = summary, total = snapshot.total))
            repository.clearBasket()
            mutableState.value = mutableState.value.copy(coupon = null, couponDiscount = 0, message = "Your order is placed")
        }
    }

    class Factory(private val repository: BasketRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ShoppingViewModel(repository) as T
    }
}
