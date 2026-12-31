package com.example.customartcraftorder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// StudioScreen.kt - Custom Design Studio
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- Custom Design Studio ----------------
@Composable
fun StudioScreen(state: AppState) {
    var type by remember { mutableStateOf("Name Frame") }
    var colour by remember { mutableStateOf("Blush Pink") }
    var nameText by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf(2000) }

    val types = listOf(
        Triple("Name Frame", "🖼️", 1500),
        Triple("Canvas Painting", "🎨", 2500),
        Triple("Gift Box", "🎁", 1200),
        Triple("Pencil Sketch", "✏️", 2000),
        Triple("Resin Stand", "✨", 1350)
    )
    val colours = listOf(
        "Blush Pink" to 0xFFFFE3EC, "Sky Blue" to 0xFFE3F2FD,
        "Mint" to 0xFFE8F5E9, "Lavender" to 0xFFF3E5F5, "Cream" to 0xFFFFF8E1
    )
    val chosen = types.first { it.first == type }
    val bgColour = colours.first { it.first == colour }.second
    val price = chosen.third + if (nameText.isNotBlank()) 200 else 0

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            TopBar("Custom Design Studio", state, Screen.HOME)
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("Design your own craft and see live preview.",
                    color = Grey, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))

                // Live preview
                Box(
                    modifier = Modifier.fillMaxWidth().height(260.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(
                            listOf(Color(bgColour), Color.White))),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.White.copy(alpha = 0.5f), radius = 90f,
                            center = Offset(size.width * 0.88f, size.height * 0.12f))
                        drawCircle(Color.White.copy(alpha = 0.4f), radius = 70f,
                            center = Offset(size.width * 0.08f, size.height * 0.9f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(chosen.second, fontSize = 84.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (nameText.isBlank()) "Your Name Here" else nameText,
                            fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink
                        )
                        Text(type + " • " + colour, fontSize = 13.sp, color = Grey)
                    }
                }
                Spacer(Modifier.height(20.dp))

                Text("1. Choose product", fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { t ->
                        Chip(t.second + " " + t.first, type == t.first) { type = t.first }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("2. Choose colour", fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colours.forEach { c ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(CircleShape)
                                    .background(Color(c.second))
                                    .border(
                                        if (colour == c.first) 3.dp else 1.dp,
                                        if (colour == c.first) Navy else LightGrey,
                                        CircleShape
                                    )
                                    .clickable { colour = c.first },
                                contentAlignment = Alignment.Center
                            ) {
                                if (colour == c.first) Text("✓", fontWeight = FontWeight.Bold)
                            }
                            Text(c.first.substringBefore(" "), fontSize = 10.sp, color = Grey)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("3. Write name / text", fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { if (it.length <= 24) nameText = it },
                    placeholder = { Text("e.g. Haram") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Your budget", fontWeight = FontWeight.Bold, color = Ink)
                    Text(money(budget), fontWeight = FontWeight.Bold, color = TealDark)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1000, 2000, 3000, 5000).forEach { b ->
                        Chip(money(b), budget == b) { budget = b }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailLine("Product", type)
                        DetailLine("Colour", colour)
                        DetailLine("Text", if (nameText.isBlank()) "-" else nameText)
                        DetailLine("Making time", "3-5 days")
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total price", fontWeight = FontWeight.Bold, color = Ink)
                            Text(money(price), fontWeight = FontWeight.Bold,
                                fontSize = 18.sp, color = Ink)
                        }
                        if (price > budget) {
                            Text("Note: price is above your budget.",
                                color = RedSoft, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton("Add Custom Design to Cart",
                    modifier = Modifier.fillMaxWidth()) {
                    state.addCustom(
                        "Custom " + type, price, chosen.second,
                        colour + if (nameText.isBlank()) "" else " • " + nameText
                    )
                    state.screen = Screen.CART
                }
            }
        }
    }
}
