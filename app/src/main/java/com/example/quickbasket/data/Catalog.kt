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
        Product("cleaner", "Citrus Floor Cleaner", "Household Essentials", "1 L", 149, 179, "https://images.unsplash.com/photo-1563453392212-326f5e854473?w=640&q=85", "Fresh citrus cleaning power for gleaming floors."),
        Product("toothpaste", "Herbal Mint Toothpaste", "Personal Care", "150 g", 99, 120, "https://images.unsplash.com/photo-1609840114035-3c981b782dfe?w=640&q=85", "Everyday fluoride toothpaste with a clean mint finish."),
        Product("facewash", "Gentle Daily Face Wash", "Personal Care", "100 ml", 179, 210, "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=640&q=85", "A gentle daily cleanser for a fresh, comfortable feel."),
        Product("lotion", "Nourishing Body Lotion", "Personal Care", "200 ml", 165, 199, "https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?w=640&q=85", "Lightweight hydration for everyday skin care."),
        Product("detergent", "Fresh Linen Detergent", "Household Essentials", "1 kg", 189, 220, "https://images.unsplash.com/photo-1585421514738-01798e348b17?w=640&q=85", "A reliable wash for fresh, clean everyday laundry."),
        Product("dishsoap", "Lemon Dishwash Liquid", "Household Essentials", "500 ml", 89, 105, "https://images.unsplash.com/photo-1583947215259-38e31be8751f?w=640&q=85", "Cuts through grease with a bright lemon scent."),
        Product("trashbags", "Strong Kitchen Bags", "Household Essentials", "30 bags", 79, 95, "https://images.unsplash.com/photo-1605600659873-d808a13e4d9a?w=640&q=85", "Durable bags for tidy everyday kitchen clean-up."),
        Product("noodles", "Masala Instant Noodles", "Instant Food", "4 pack · 280 g", 56, 64, "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=640&q=85", "A quick, comforting noodle bowl with a savoury masala blend."),
        Product("oats", "Rolled Breakfast Oats", "Instant Food", "500 g", 119, 145, "https://images.unsplash.com/photo-1517673132405-a56a62b18caf?w=640&q=85", "Wholegrain rolled oats for a warm, easy breakfast."),
        Product("soup", "Tomato Cup Soup", "Instant Food", "3 pack", 75, 90, "https://images.unsplash.com/photo-1547592180-85f173990554?w=640&q=85", "A quick and comforting tomato soup, ready in minutes."),
        Product("bread", "Whole Wheat Sandwich Bread", "Bakery", "400 g", 55, 65, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=640&q=85", "Soft whole wheat bread, baked fresh for everyday sandwiches."),
        Product("cookies", "Butter Cookie Bites", "Bakery", "180 g", 89, 110, "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?w=640&q=85", "Crisp, buttery cookies for a little tea-time treat."),
        Product("cake", "Chocolate Tea Cake", "Bakery", "250 g", 149, 175, "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=640&q=85", "A soft chocolate loaf cake, sliced and ready to share.")
    )

    fun find(id: String) = products.firstOrNull { it.id == id }
}
