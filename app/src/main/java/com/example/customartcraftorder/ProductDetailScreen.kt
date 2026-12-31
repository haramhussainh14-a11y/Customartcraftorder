package com.example.customartcraftorder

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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ProductDetailScreen.kt - Screen 3 - Product ki detail
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- 3. Product / Studio detail ----------------
@Composable
fun DetailScreen(state: AppState) {
    val p = state.selected
    var tab by remember(p.id) { mutableStateOf(0) }
    var qty by remember(p.id) { mutableStateOf(1) }
    var size by remember(p.id) { mutableStateOf("Medium") }
    val related = products.filter { it.category == p.category && it.id != p.id }
        .ifEmpty { products.filter { it.id != p.id }.take(4) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp)) {
            item {
                Box {
                    ProductVisual(p, Modifier.fillMaxWidth().height(300.dp), 130)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircleBtn("‹") { state.screen = Screen.HOME }
                        Row {
                            CircleBtn("↗") { state.message = "Share link copied" }
                            Spacer(Modifier.width(10.dp))
                            CircleBtn(if (state.favourites.contains(p.id)) "♥" else "♡") {
                                state.toggleFav(p.id)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                            .clip(RoundedCornerShape(50.dp)).background(Color.White)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("⏱ Made in " + p.time, fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, color = Ink)
                    }
                }
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(16.dp))
                    Text(p.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text(p.category + " • Handmade Studio • Faisalabad",
                        fontSize = 13.sp, color = Grey)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Teal)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("★ " + p.rating, color = Color.White,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("  " + p.reviews + " reviews  •  Delivery " + p.time,
                            fontSize = 13.sp, color = Grey)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(money(p.price), fontSize = 22.sp,
                            fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.width(10.dp))
                        Text(money(p.oldPrice), fontSize = 15.sp, color = Grey)
                        Spacer(Modifier.width(10.dp))
                        val off = (100 - p.price * 100 / p.oldPrice)
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(off.toString() + "% OFF", color = TealDark,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Size", fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Small", "Medium", "Large").forEach { s ->
                            Chip(s, size == s) { size = s }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quantity", fontWeight = FontWeight.Bold, color = Ink)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircleBtn("−") { if (qty > 1) qty-- }
                            Text(qty.toString(), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp))
                            CircleBtn("+") { if (qty < 10) qty++ }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    // Tabs like Menu / Details / Reviews
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, LightGrey, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp)).background(Color.White)
                            .padding(4.dp)
                    ) {
                        listOf("Items", "Details", "Reviews").forEachIndexed { i, t ->
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (tab == i) Navy else Color.Transparent)
                                    .clickable { tab = i }.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(t, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (tab == i) Color.White else Grey)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            when (tab) {
                0 -> items(related) { r -> ProductRow(state, r) }
                1 -> item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("About this craft", fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp, color = Ink)
                                Spacer(Modifier.height(8.dp))
                                Text(p.desc, color = Grey, fontSize = 14.sp, lineHeight = 21.sp)
                                Spacer(Modifier.height(14.dp))
                                DetailLine("Material", "Premium handmade materials")
                                DetailLine("Making time", p.time)
                                DetailLine("Delivery", "All over Pakistan")
                                DetailLine("Custom name", "Available, write in studio")
                                DetailLine("Return", "7 days if damaged")
                            }
                        }
                    }
                }
                else -> items(reviewList(p)) { r ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape)
                                        .background(Color(p.color1)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(r.first.take(1), fontWeight = FontWeight.Bold, color = Ink)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(r.first, fontWeight = FontWeight.Bold, color = Ink)
                                    Text("★★★★★  Verified order", color = Gold, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(r.second, color = Grey, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }

        // View Cart / Add bar
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            shadowElevation = 12.dp, color = Color.White
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(money(p.price * qty), fontWeight = FontWeight.Bold,
                        fontSize = 18.sp, color = Ink)
                    Text(size + " • Qty " + qty, fontSize = 12.sp, color = Grey)
                }
                PrimaryButton("Add to Cart", modifier = Modifier.width(150.dp)) {
                    state.addToCart(p, qty, size)
                }
                if (state.cartCount > 0) {
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.height(54.dp).clip(RoundedCornerShape(14.dp))
                            .background(Teal).clickable { state.screen = Screen.CART }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("View Cart (" + state.cartCount + ")",
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Grey, fontSize = 13.sp)
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun reviewList(p: Product): List<Pair<String, String>> {
    return listOf(
        "Ayesha K." to "Quality bohat achi thi, packing bhi premium lagi. " +
            p.name + " bilkul picture jaisa mila.",
        "Fatima S." to "Gift ke liye order kiya tha, sab ko bohat pasand aaya. " +
            "Delivery time par ho gayi.",
        "Ali R." to "Handmade work saaf nazar aata hai. Price ke hisaab se best hai, " +
            "dobara order karunga."
    )
}
