package com.example.quickbasket.data

class BasketRepository(private val dao: BasketDao) {
    val basket = dao.observeBasket()
    val orders = dao.observeOrders()
    suspend fun setQuantity(id: String, quantity: Int) {
        if (quantity <= 0) dao.remove(id) else dao.put(BasketItem(id, quantity))
    }
    suspend fun clearBasket() = dao.clear()
    suspend fun placeOrder(order: SavedOrder) = dao.saveOrder(order)
}
