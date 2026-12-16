package com.example.quickbasket.data

data class GroceryCategory(val name: String, val emoji: String, val tint: Long)

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val price: Int,
    val mrp: Int,
    val imageUrl: String,
    val description: String,
    val badge: String = "",
    val popular: Boolean = false
) {
    val discount: Int get() = if (mrp > price) ((mrp - price) * 100 / mrp) else 0
}

object Catalog {
    val categories = listOf(
        GroceryCategory("Fruits & Vegetables", "🥑", 0xFFEAF4E5),
        GroceryCategory("Dairy & Breakfast", "🥛", 0xFFEAF2FB),
        GroceryCategory("Snacks & Munchies", "🥨", 0xFFFFF0E5),
        GroceryCategory("Cold Drinks & Juices", "🧃", 0xFFE7F5F4),
        GroceryCategory("Bakery", "🥐", 0xFFFFF3DC),
        GroceryCategory("Personal Care", "🧴", 0xFFF4EAF5),
        GroceryCategory("Household Essentials", "🧹", 0xFFEAF1F2),
        GroceryCategory("Instant Food", "🍜", 0xFFFFEBEB)
    )

    val products = listOf(
        Product("avocado", "Avocado", "Fruits & Vegetables", "2 pcs · 300 g", 119, 149, "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=640&q=85", "Creamy, nutrient-rich avocados, carefully selected at peak ripeness.", "FRESH PICK", true),
        Product("strawberry", "Strawberries", "Fruits & Vegetables", "1 pack · 200 g", 99, 129, "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=640&q=85", "Sweet, ruby-red strawberries. Rinse gently and enjoy fresh.", "20% OFF", true),
        Product("banana", "Robusta Banana", "Fruits & Vegetables", "6 pcs · 500 g", 42, 50, "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=640&q=85", "Naturally sweet bananas, a perfect everyday snack.", "BESTSELLER", true),
        Product("tomato", "Local Tomatoes", "Fruits & Vegetables", "500 g", 28, 35, "https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=640&q=85", "Juicy, farm-fresh tomatoes for your everyday cooking.", "FARM FRESH", true),
        Product("milk", "Farm Fresh Toned Milk", "Dairy & Breakfast", "1 L · Pouch", 58, 62, "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=640&q=85", "Pasteurised toned milk sourced from trusted dairy farms.", "AM ESSENTIAL", true),
        Product("eggs", "Classic White Eggs", "Dairy & Breakfast", "6 pcs", 54, 60, "https://images.unsplash.com/photo-1506976785307-8732e854ad03?w=640&q=85", "Protein-rich farm eggs, packed with care.", "10% OFF", true),
        Product("croissant", "Butter Croissant", "Bakery", "2 pcs · 120 g", 89, 110, "https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=640&q=85", "Golden, flaky layers made with real butter. Baked this morning."),
        Product("orangejuice", "Orange Juice", "Cold Drinks & Juices", "1 L", 125, 150, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=640&q=85", "Bright and refreshing orange juice with no added sugar."),
        Product("chips", "Sea Salt Potato Chips", "Snacks & Munchies", "Classic · 100 g", 40, 45, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=640&q=85", "Thin, crisp potato chips with a touch of sea salt."),
        Product("shampoo", "Daily Nourish Shampoo", "Personal Care", "340 ml", 219, 249, "https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?w=640&q=85", "A gentle everyday shampoo for soft, healthy-looking hair."),
        Product("pasta", "Penne Rigate Pasta", "Instant Food", "500 g", 79, 95, "https://images.unsplash.com/photo-1555949258-eb67b1ef0ceb?w=640&q=85", "Durum wheat pasta with ridges that hold every sauce."),
        Product("cleaner", "Citrus Floor Cleaner", "Household Essentials", "1 L", 149, 179, "https://images.unsplash.com/photo-1563453392212-326f5e854473?w=640&q=85", "Fresh citrus cleaning power for gleaming floors.")
    )

    fun find(id: String) = products.firstOrNull { it.id == id }
}
