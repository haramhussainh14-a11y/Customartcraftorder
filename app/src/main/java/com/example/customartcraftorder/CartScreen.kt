package com.example.customartcraftorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// CartScreen.kt - Screen 4 - Cart, address aur checkout
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- 4. Cart & Delivery / Checkout ----------------
@Composable
fun CartScreen(state: AppState) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(state.userName) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Faisalabad") }
    var payment by remember { mutableStateOf("Cash on Delivery") }
    var coupon by remember { mutableStateOf("") }
    var couponApplied by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Totals are calculated in ONE place here.
    val subtotal = state.subtotal
    val discount = CartLogic.discount(subtotal, couponApplied)
    val delivery = CartLogic.delivery(subtotal, discount)
    val grandTotal = CartLogic.grandTotal(subtotal, couponApplied)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TopBar("Cart & Delivery", state, Screen.HOME) }

        if (state.cart.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🛒", fontSize = 72.sp)
                    Spacer(Modifier.height(14.dp))
                    Text("Your cart is empty", fontSize = 19.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Text("Add a handmade craft from Home.",
                        color = Grey, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    PrimaryButton("Browse Crafts", modifier = Modifier.width(210.dp)) {
                        state.screen = Screen.HOME
                    }
                }
            }
        } else {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text("Delivery Address", fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📍", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Delivery Address", fontWeight = FontWeight.Bold,
                                        color = Ink, fontSize = 14.sp)
                                    Text("Pakistan", color = Grey, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = name, onValueChange = { name = it },
                                label = { Text("Full name") }, singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = phone, onValueChange = { phone = it },
                                label = { Text("Phone number") }, singleLine = true,
                                placeholder = { Text("03xx-xxxxxxx") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = address, onValueChange = { address = it },
                                label = { Text("Home address") }, singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = city, onValueChange = { city = it },
                                label = { Text("City") }, singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Ordered Items", fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(6.dp))
                }
            }

            items(state.cart.toList()) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(
                                products.firstOrNull { it.name == item.name }
                                    ?.let { productImage(it) }
                                    ?: R.drawable.img_gift_box
                            ),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold,
                                fontSize = 14.sp, color = Ink,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (item.note.isNotBlank()) {
                                Text(item.note, fontSize = 12.sp, color = Grey)
                            }
                            Text(money(item.price) + " each", fontSize = 12.sp, color = Grey)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(money(item.price * item.qty),
                                fontWeight = FontWeight.Bold, color = Ink)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SmallQtyBtn("−") { state.changeQty(item, -1) }
                                Text(item.qty.toString(), fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp))
                                SmallQtyBtn("+") { state.changeQty(item, 1) }
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(14.dp))
                    // Coupon
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = coupon, onValueChange = { coupon = it },
                            placeholder = { Text("Coupon code (try CRAFT10)") },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.height(54.dp)
                                .clip(RoundedCornerShape(12.dp)).background(Teal)
                                .clickable {
                                    if (CartLogic.isCouponValid(coupon)) {
                                        couponApplied = true
                                        error = ""
                                        state.message = "CRAFT10 applied, 10% off"
                                    } else {
                                        couponApplied = false
                                        error = "Coupon is not valid. Try CRAFT10."
                                    }
                                }
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            DetailLine("Subtotal", money(subtotal))
                            if (discount > 0) DetailLine("Discount (CRAFT10)", "- " + money(discount))
                            DetailLine(
                                "Delivery",
                                if (delivery == 0) "FREE" else money(delivery)
                            )
                            if (delivery > 0) {
                                Text("Free delivery on orders of Rs 3,000 or more.",
                                    color = TealDark, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp, color = Ink)
                                Text(money(grandTotal), fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp, color = Ink)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Payment Method", fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PaymentOption("💵", "Cash on\nDelivery", payment == "Cash on Delivery",
                            Modifier.weight(1f)) { payment = "Cash on Delivery" }
                        PaymentOption("📱", "JazzCash", payment == "JazzCash",
                            Modifier.weight(1f)) { payment = "JazzCash" }
                        PaymentOption("📲", "EasyPaisa", payment == "EasyPaisa",
                            Modifier.weight(1f)) { payment = "EasyPaisa" }
                    }
                    if (error.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(error, color = RedSoft, fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(20.dp))
                    PrimaryButton(
                        "Place Order  •  " + money(grandTotal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when {
                            name.isBlank() -> error = "Please write your full name."
                            phone.length < 10 -> error = "Please write a correct phone number."
                            address.isBlank() -> error = "Please write your home address."
                            city.isBlank() -> error = "Please write your city."
                            else -> {
                                error = ""
                                state.userName = name
                                val fullAddress = name + ", " + address + ", " + city +
                                    " (" + phone + ")"
                                state.placeOrder(fullAddress, payment, grandTotal)
                                NotificationHelper.show(
                                    context, "Task completed",
                                    "Your order has been placed successfully"
                                )
                                state.message = "Order placed successfully"
                                state.screen = Screen.TRACKING
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmallQtyBtn(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(30.dp).clip(CircleShape)
            .border(1.dp, LightGrey, CircleShape).background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink) }
}

@Composable
fun PaymentOption(
    emoji: String, label: String, selected: Boolean,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(16.dp))
            .background(if (selected) Navy else Color.White)
            .border(1.dp, if (selected) Navy else LightGrey, RoundedCornerShape(16.dp))
            .clickable { onClick() }.padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else Ink, textAlign = TextAlign.Center)
        }
    }
}
