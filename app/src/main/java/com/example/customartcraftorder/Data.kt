package com.example.customartcraftorder

import java.text.NumberFormat
import java.util.Locale

// Data.kt - Products, cart aur order ka data
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- Data ----------------
data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Int,
    val oldPrice: Int,
    val rating: String,
    val reviews: Int,
    val time: String,
    val emoji: String,
    val desc: String,
    val color1: Long,
    val color2: Long
)

data class CartItem(
    val key: String,
    val name: String,
    val price: Int,
    val emoji: String,
    val qty: Int,
    val note: String = ""
)

data class Order(
    val id: String,
    val itemsText: String,
    val itemCount: Int,
    val total: Int,
    val status: Int,
    val address: String,
    val payment: String,
    val date: String
)

val categories = listOf("All", "Jewellery", "Watches", "Perfumes", "Birthday", "Gift Box", "Painting", "Frames", "Sketch", "Resin", "Calligraphy")

val products = listOf(
    Product(1, "Handmade Canvas Painting", "Painting", 2500, 3200, "4.9", 214, "3-5 days", "🎨",
        "Original acrylic painting on canvas, made by hand for your room or gift.", 0xFFFFE3EC, 0xFFFFC2D4),
    Product(2, "Custom Name Frame", "Frames", 1500, 1900, "4.8", 186, "2-3 days", "🖼️",
        "Wooden frame with your name in beautiful hand lettering.", 0xFFE3F2FD, 0xFFBBDEFB),
    Product(3, "Handmade Gift Box", "Gift Box", 1200, 1500, "4.8", 159, "1-2 days", "🎁",
        "Decorated gift box with cards, chocolates space and ribbon.", 0xFFFFF3E0, 0xFFFFE0B2),
    Product(4, "Custom Pencil Sketch", "Sketch", 2000, 2600, "5.0", 231, "3-4 days", "✏️",
        "Realistic pencil portrait sketch from your photo.", 0xFFF1F1F1, 0xFFD9D9D9),
    Product(5, "Resin Keychain Set", "Resin", 850, 1100, "4.7", 98, "2 days", "🔑",
        "Shiny resin keychains with flowers and your initial.", 0xFFE8F5E9, 0xFFC8E6C9),
    Product(6, "Arabic Calligraphy Art", "Calligraphy", 2800, 3500, "4.9", 143, "4-6 days", "🖋️",
        "Hand written calligraphy on premium paper with golden touch.", 0xFFFFF8E1, 0xFFFFECB3),
    Product(7, "Watercolor Landscape", "Painting", 2200, 2800, "4.8", 121, "3-5 days", "🌄",
        "Soft watercolor landscape painting, frame ready size A4.", 0xFFE0F7FA, 0xFFB2EBF2),
    Product(8, "Photo Collage Frame", "Frames", 1800, 2300, "4.7", 167, "2-4 days", "📸",
        "Your best photos arranged in one beautiful collage frame.", 0xFFFCE4EC, 0xFFF8BBD0),
    Product(9, "Birthday Surprise Box", "Gift Box", 1700, 2100, "4.9", 202, "1-2 days", "🎂",
        "Birthday box with banner, cards and small handmade gifts.", 0xFFF3E5F5, 0xFFE1BEE7),
    Product(10, "Charcoal Portrait", "Sketch", 3000, 3800, "5.0", 176, "4-5 days", "🖤",
        "Deep charcoal portrait with soft shading, A3 size.", 0xFFECEFF1, 0xFFCFD8DC),
    Product(11, "Resin Coaster Pair", "Resin", 950, 1250, "4.6", 74, "2-3 days", "🌸",
        "Flower resin coasters, pair of two, glossy finish.", 0xFFFCE4EC, 0xFFFFCDD2),
    Product(12, "Name Calligraphy Plate", "Calligraphy", 1600, 2000, "4.8", 88, "3 days", "🏺",
        "Decorative plate with hand painted name calligraphy.", 0xFFE8EAF6, 0xFFC5CAE9),
    Product(13, "Mini Acrylic Painting", "Painting", 999, 1400, "4.7", 132, "2 days", "🌻",
        "Small cute acrylic painting with wooden easel stand.", 0xFFFFFDE7, 0xFFFFF9C4),
    Product(14, "Anniversary Frame", "Frames", 2100, 2700, "4.9", 154, "2-3 days", "💑",
        "Couple frame with date, names and dried flowers.", 0xFFFFEBEE, 0xFFFFCDD2),
    Product(15, "Eid Gift Hamper", "Gift Box", 2400, 3000, "4.8", 117, "2 days", "🌙",
        "Eid hamper box with handmade card and decoration.", 0xFFE0F2F1, 0xFFB2DFDB),
    Product(16, "Resin Name Stand", "Resin", 1350, 1700, "4.8", 91, "3 days", "✨",
        "Glitter resin name stand for desk or dressing table.", 0xFFF3E5F5, 0xFFD1C4E9),
    Product(17, "Gold Necklace Jewellery Set", "Jewellery", 4500, 5800, "4.9", 264, "2-3 days", "💎",
        "Elegant gold necklace set in a premium velvet gift box.", 0xFFFFF8E1, 0xFFFFECB3),
    Product(18, "Silver Charm Bracelet", "Jewellery", 2200, 2900, "4.8", 187, "2 days", "✨",
        "Shiny silver charm bracelet, perfect gift for her.", 0xFFF3E5F5, 0xFFE1BEE7),
    Product(19, "Crystal Drop Earrings", "Jewellery", 1800, 2400, "4.8", 156, "2 days", "💎",
        "Sparkling crystal earrings in a beautiful gift box.", 0xFFE3F2FD, 0xFFBBDEFB),
    Product(20, "Diamond Ring Gift Box", "Jewellery", 6500, 8200, "5.0", 298, "3-4 days", "💍",
        "Premium ring presented in a luxury ring box for special moments.", 0xFFFFEBEE, 0xFFFFCDD2),
    Product(21, "Men Luxury Watch", "Watches", 5500, 7200, "4.9", 321, "2-3 days", "⌚",
        "Premium men watch with metal strap, packed in a gift box.", 0xFFECEFF1, 0xFFCFD8DC),
    Product(22, "Women Rose Gold Watch", "Watches", 4200, 5500, "4.9", 276, "2-3 days", "⌚",
        "Elegant rose gold watch for women, gift ready packing.", 0xFFFFE3EC, 0xFFFFC2D4),
    Product(23, "Smart Watch Gift", "Watches", 6800, 8500, "4.8", 342, "2 days", "⌚",
        "Modern smart watch with extra straps, perfect tech gift.", 0xFFE0F7FA, 0xFFB2EBF2),
    Product(24, "Luxury Perfume", "Perfumes", 3800, 4800, "4.9", 289, "1-2 days", "🌸",
        "Long lasting luxury perfume with premium gift packing.", 0xFFFFF3E0, 0xFFFFE0B2),
    Product(25, "Perfume Gift Set", "Perfumes", 5200, 6500, "4.9", 234, "2 days", "🌸",
        "Set of three elegant perfumes in a decorative gift box.", 0xFFFCE4EC, 0xFFF8BBD0),
    Product(26, "Attar Oil Perfume", "Perfumes", 1500, 2000, "4.8", 178, "1-2 days", "🪔",
        "Traditional attar oil perfume with ornate golden bottles.", 0xFFFFF8E1, 0xFFFFECB3),
    Product(27, "Chocolate Gift Box", "Gift Box", 2000, 2600, "4.9", 367, "1 day", "🍫",
        "Premium assorted chocolates in a ribbon gift box.", 0xFFEFEBE9, 0xFFD7CCC8),
    Product(28, "Flower Bouquet Box", "Gift Box", 2800, 3500, "4.9", 245, "1 day", "🌹",
        "Fresh roses arranged in a round luxury flower box.", 0xFFFFEBEE, 0xFFFFCDD2),
    Product(29, "Birthday Decor Box", "Birthday", 1900, 2500, "4.8", 198, "1-2 days", "🎉",
        "Birthday decoration box with topper, candles and confetti.", 0xFFF3E5F5, 0xFFE1BEE7),
    Product(30, "Birthday Balloons Hamper", "Birthday", 3200, 4000, "4.9", 287, "1 day", "🎈",
        "Birthday hamper with balloons, flowers, cake and gifts.", 0xFFE3F2FD, 0xFFBBDEFB),
    Product(31, "Teddy Bear Gift", "Birthday", 2400, 3100, "4.9", 356, "1-2 days", "🧸",
        "Cute soft teddy bear with heart, best birthday gift.", 0xFFFFF3E0, 0xFFFFE0B2),
    Product(32, "Scented Candle Set", "Gift Box", 1700, 2200, "4.7", 143, "2 days", "🕯️",
        "Fragrance candle jars gift set with flowers and ribbon.", 0xFFFFFDE7, 0xFFFFF9C4),
    Product(33, "Couple Mug Gift Set", "Gift Box", 1300, 1700, "4.7", 167, "2 days", "☕",
        "Pair of cute ceramic mugs in a gift box for couples.", 0xFFFCE4EC, 0xFFFFCDD2),
    Product(34, "Men Leather Wallet", "Gift Box", 2100, 2700, "4.8", 221, "2 days", "👛",
        "Brown leather wallet with keychain in a gift box.", 0xFFEFEBE9, 0xFFD7CCC8),
    Product(35, "Women Handbag Gift", "Gift Box", 4600, 5900, "4.8", 203, "2-3 days", "👜",
        "Elegant women handbag with ribbon and flower packing.", 0xFFFFE3EC, 0xFFFFC2D4),
    Product(36, "Sunglasses Gift Case", "Gift Box", 2600, 3300, "4.7", 134, "2 days", "🕶️",
        "Stylish sunglasses presented in a luxury gift case.", 0xFFE0F7FA, 0xFFB2EBF2),
    Product(37, "Skincare Gift Set", "Perfumes", 3400, 4300, "4.8", 189, "2 days", "🧴",
        "Skincare bottles and jars gift set with flowers.", 0xFFE8F5E9, 0xFFC8E6C9),
    Product(38, "Dry Fruits Hamper", "Gift Box", 3900, 4900, "4.9", 176, "2 days", "🥜",
        "Premium dry fruits hamper with almonds, cashews and dates.", 0xFFFFF8E1, 0xFFFFECB3),
    Product(39, "Cash Bouquet Gift", "Birthday", 3000, 3800, "4.9", 258, "1-2 days", "💐",
        "Beautiful cash bouquet with flowers and gift envelope.", 0xFFE8F5E9, 0xFFC8E6C9),
    Product(40, "Photo Lamp Gift", "Frames", 2700, 3400, "4.9", 212, "3 days", "💡",
        "Glowing photo lamp on wooden base, made from your picture.", 0xFFFFFDE7, 0xFFFFF9C4)
)

val statusNames = listOf("Order Confirmed", "In Production", "Out for Delivery", "Delivered")

fun money(amount: Int): String {
    val f = NumberFormat.getNumberInstance(Locale.US)
    return "Rs " + f.format(amount)
}
