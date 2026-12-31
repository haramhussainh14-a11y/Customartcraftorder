package com.example.customartcraftorder

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// AppState.kt - App ki halat aur data save karna (SharedPreferences)
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- App state + saving ----------------
enum class Screen { SPLASH, LOGIN, HOME, EXPLORE, DETAIL, CART, TRACKING, ORDERS, PROFILE, STUDIO, API, PERMISSIONS }

class AppState(private val context: Context) {
    var screen by mutableStateOf(Screen.SPLASH)
    var selected by mutableStateOf(products[0])
    var search by mutableStateOf("")
    var category by mutableStateOf("All")
    var userName by mutableStateOf("")
    var userEmail by mutableStateOf("")
    var message by mutableStateOf("")
    var lastOrderId by mutableStateOf("")
    var isLoggedIn by mutableStateOf(false)

    val cart = mutableStateListOf<CartItem>()
    val orders = mutableStateListOf<Order>()
    val favourites = mutableStateListOf<Int>()

    init {
        load()
        isLoggedIn = SecureTokenStore.readToken(context) != null
    }

    fun loginUser(name: String, email: String) {
        if (name.isNotBlank()) userName = name
        if (email.isNotBlank()) userEmail = email
        isLoggedIn = true
        save()
        message = "Welcome, " + userName
    }

    fun logout() {
        SecureTokenStore.clearToken(context)
        isLoggedIn = false
        message = "Logged out"
        screen = Screen.LOGIN
    }

    val cartCount: Int get() = cart.sumOf { it.qty }
    val subtotal: Int get() = cart.sumOf { it.price * it.qty }

    fun addToCart(p: Product, qty: Int = 1, note: String = "") {
        val key = "p" + p.id + note
        val found = cart.firstOrNull { it.key == key }
        if (found != null) {
            val i = cart.indexOf(found)
            cart[i] = found.copy(qty = found.qty + qty)
        } else {
            cart.add(CartItem(key, p.name, p.price, p.emoji, qty, note))
        }
        save()
        message = p.name + " added to cart"
    }

    fun addCustom(name: String, price: Int, emoji: String, note: String) {
        val key = "c" + System.currentTimeMillis()
        cart.add(CartItem(key, name, price, emoji, 1, note))
        save()
        message = "Custom design added to cart"
    }

    fun changeQty(item: CartItem, delta: Int) {
        val i = cart.indexOf(item)
        if (i < 0) return
        val newQty = item.qty + delta
        if (newQty <= 0) cart.removeAt(i) else cart[i] = item.copy(qty = newQty)
        save()
    }

    fun toggleFav(id: Int) {
        if (favourites.contains(id)) favourites.remove(id) else favourites.add(id)
        save()
    }

    fun placeOrder(address: String, payment: String, total: Int): Order {
        val id = "CA-" + (1000 + orders.size * 7 + cartCount)
        val text = cart.joinToString(", ") { it.name + " x" + it.qty }
        val order = Order(id, text, cartCount, total, 0, address, payment, "Today")
        orders.add(0, order)
        lastOrderId = id
        cart.clear()
        save()
        return order
    }

    fun advanceStatus(order: Order) {
        val i = orders.indexOf(order)
        if (i >= 0 && order.status < 3) {
            orders[i] = order.copy(status = order.status + 1)
            save()
        }
    }

    fun save() {
        val prefs = context.getSharedPreferences("craftify", Context.MODE_PRIVATE)
        val cartText = cart.joinToString(";") {
            listOf(it.key, it.name, it.price.toString(), it.emoji, it.qty.toString(), it.note)
                .joinToString("|")
        }
        val orderText = orders.joinToString(";") {
            listOf(it.id, it.itemsText, it.itemCount.toString(), it.total.toString(),
                it.status.toString(), it.address, it.payment, it.date).joinToString("|")
        }
        prefs.edit()
            .putString("cart", cartText)
            .putString("orders", orderText)
            .putString("favs", favourites.joinToString(","))
            .putString("name", userName)
            .putString("email", userEmail)
            .apply()
    }

    private fun load() {
        val prefs = context.getSharedPreferences("craftify", Context.MODE_PRIVATE)
        userName = prefs.getString("name", "") ?: ""
        userEmail = prefs.getString("email", "") ?: ""
        val favText = prefs.getString("favs", "") ?: ""
        if (favText.isNotBlank()) {
            favText.split(",").forEach { it.toIntOrNull()?.let { id -> favourites.add(id) } }
        }
        val cartText = prefs.getString("cart", "") ?: ""
        if (cartText.isNotBlank()) {
            cartText.split(";").forEach { row ->
                val p = row.split("|")
                if (p.size >= 5) {
                    cart.add(CartItem(p[0], p[1], p[2].toIntOrNull() ?: 0, p[3],
                        p[4].toIntOrNull() ?: 1, if (p.size > 5) p[5] else ""))
                }
            }
        }
        val orderText = prefs.getString("orders", "") ?: ""
        if (orderText.isNotBlank()) {
            orderText.split(";").forEach { row ->
                val p = row.split("|")
                if (p.size >= 8) {
                    orders.add(Order(p[0], p[1], p[2].toIntOrNull() ?: 0,
                        p[3].toIntOrNull() ?: 0, p[4].toIntOrNull() ?: 0, p[5], p[6], p[7]))
                }
            }
        }
        if (orders.isNotEmpty()) lastOrderId = orders[0].id
    }
}
