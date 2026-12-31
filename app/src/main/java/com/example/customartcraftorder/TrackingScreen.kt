package com.example.customartcraftorder

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// TrackingScreen.kt - Screen 5 - Order Tracking aur My Orders
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- 5. Order Tracking ----------------
@Composable
fun TrackingScreen(state: AppState) {
    val order = state.orders.firstOrNull { it.id == state.lastOrderId }
        ?: state.orders.firstOrNull()
    var showCall by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TopBar("Order Tracking", state, Screen.ORDERS) }

        if (order == null) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📦", fontSize = 72.sp)
                    Spacer(Modifier.height(14.dp))
                    Text("No order yet", fontSize = 19.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Text("Place an order and track it here.", color = Grey)
                    Spacer(Modifier.height(18.dp))
                    PrimaryButton("Start Shopping", modifier = Modifier.width(210.dp)) {
                        state.screen = Screen.HOME
                    }
                }
            }
        } else {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    // Map like area
                    Box(
                        modifier = Modifier.fillMaxWidth().height(300.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFEAF1EC))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // streets
                            val street = Color.White
                            for (i in 1..4) {
                                drawLine(street, Offset(0f, size.height * i / 5f),
                                    Offset(size.width, size.height * i / 5f - 40f), 22f)
                                drawLine(street, Offset(size.width * i / 5f, 0f),
                                    Offset(size.width * i / 5f - 50f, size.height), 22f)
                            }
                            // park and river hints
                            drawCircle(Color(0xFFCDE8D2), radius = 80f,
                                center = Offset(size.width * 0.15f, size.height * 0.85f))
                            drawCircle(Color(0xFFC7E3F5), radius = 70f,
                                center = Offset(size.width * 0.92f, size.height * 0.9f))
                            // route
                            val path = Path().apply {
                                moveTo(size.width * 0.22f, size.height * 0.82f)
                                cubicTo(
                                    size.width * 0.35f, size.height * 0.55f,
                                    size.width * 0.45f, size.height * 0.62f,
                                    size.width * 0.58f, size.height * 0.42f
                                )
                                cubicTo(
                                    size.width * 0.68f, size.height * 0.28f,
                                    size.width * 0.72f, size.height * 0.30f,
                                    size.width * 0.80f, size.height * 0.18f
                                )
                            }
                            drawPath(path, Teal, style = Stroke(width = 9f, cap = StrokeCap.Round))
                            drawCircle(Color.White, radius = 20f,
                                center = Offset(size.width * 0.22f, size.height * 0.82f))
                            drawCircle(Teal, radius = 13f,
                                center = Offset(size.width * 0.22f, size.height * 0.82f))
                            drawCircle(Color.White, radius = 22f,
                                center = Offset(size.width * 0.80f, size.height * 0.18f))
                            drawCircle(Navy, radius = 14f,
                                center = Offset(size.width * 0.80f, size.height * 0.18f))
                        }
                        Box(
                            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                                .clip(RoundedCornerShape(50.dp)).background(Color.White)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text("🚲  Artist studio → Your home", fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold, color = Ink)
                        }
                        Text("📍", fontSize = 30.sp,
                            modifier = Modifier.align(Alignment.TopEnd).padding(18.dp))
                    }
                    Spacer(Modifier.height(20.dp))

                    val arriveText = when (order.status) {
                        0 -> "Making starts soon"
                        1 -> "Arriving in 3-5 days"
                        2 -> "Arriving today"
                        else -> "Delivered"
                    }
                    Text(arriveText, fontSize = 23.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Text("Order " + order.id + " • " + order.itemCount +
                        " item(s) • " + money(order.total), color = Grey, fontSize = 13.sp)
                    Spacer(Modifier.height(22.dp))

                    // Progress steps
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        statusNames.forEachIndexed { i, _ ->
                            val done = i <= order.status
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape)
                                    .background(if (done) Teal else LightGrey),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (done) "✓" else (i + 1).toString(),
                                    color = Color.White, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                            if (i < statusNames.size - 1) {
                                Box(
                                    modifier = Modifier.weight(1f).height(4.dp)
                                        .background(if (i < order.status) Teal else LightGrey)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        statusNames.forEachIndexed { i, s ->
                            Text(
                                s, fontSize = 10.sp,
                                color = if (i <= order.status) Ink else Grey,
                                fontWeight = if (i == order.status) FontWeight.Bold
                                    else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))

                    // Courier / artist card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(52.dp).clip(CircleShape)
                                    .background(Color(0xFFFFE3EC)),
                                contentAlignment = Alignment.Center
                            ) { Text("👩‍🎨", fontSize = 28.sp) }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Haram (Artist)", fontWeight = FontWeight.Bold, color = Ink)
                                Text("Your craft maker • ★ 4.9", color = Grey, fontSize = 12.sp)
                            }
                            Text("›", fontSize = 24.sp, color = Grey)
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            DetailLine("Items", order.itemsText)
                            DetailLine("Payment", order.payment)
                            DetailLine("Deliver to", order.address)
                            DetailLine("Status", statusNames[order.status])
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    PrimaryButton("📞  Call Artist", modifier = Modifier.fillMaxWidth()) {
                        showCall = true
                    }
                    if (showCall) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp)).background(Color(0xFFE8F5E9))
                                .padding(14.dp)
                        ) {
                            Text("Calling artist... (demo)  •  0300-1234567",
                                color = TealDark, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { showCall = false })
                        }
                    }
                    if (order.status < 3) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, LightGrey, RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .clickable { state.advanceStatus(order) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Update Status (Demo) → " + statusNames[order.status + 1],
                                color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("View My Orders", color = TealDark,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                            .clickable { state.screen = Screen.ORDERS }.padding(8.dp))
                }
            }
        }
    }
}

// ---------------- My Orders ----------------
@Composable
fun OrdersScreen(state: AppState) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TopBar("My Orders", state) }
        if (state.orders.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("▦", fontSize = 64.sp, color = Grey)
                    Spacer(Modifier.height(12.dp))
                    Text("No orders yet", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = Ink)
                    Text("Your orders will appear here.", color = Grey)
                }
            }
        }
        items(state.orders.toList()) { order ->
            Card(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable {
                        state.lastOrderId = order.id
                        state.screen = Screen.TRACKING
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Order " + order.id, fontWeight = FontWeight.Bold, color = Ink)
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(50.dp))
                                .background(if (order.status == 3)
                                    Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(statusNames[order.status], fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (order.status == 3) TealDark else RedSoft)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(order.itemsText, color = Grey, fontSize = 13.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(order.date + " • " + order.payment,
                            color = Grey, fontSize = 12.sp)
                        Text(money(order.total), fontWeight = FontWeight.Bold, color = Ink)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Track order  →", color = TealDark,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
