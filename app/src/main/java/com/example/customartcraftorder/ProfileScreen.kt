package com.example.customartcraftorder

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ProfileScreen.kt - Profile screen
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- Profile ----------------
@Composable
fun ProfileScreen(state: AppState) {
    var name by remember { mutableStateOf(state.userName) }
    var email by remember { mutableStateOf(state.userEmail) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            TopBar("Profile", state)
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (state.userName.isBlank()) "🎨"
                                else state.userName.take(1).uppercase(),
                                fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Navy
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                if (state.userName.isBlank()) "Guest User" else state.userName,
                                color = Color.White, fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (state.isLoggedIn) "Logged in" +
                                    if (state.userEmail.isBlank()) "" else " - " + state.userEmail
                                else if (state.userEmail.isBlank()) "Guest - save your name below"
                                else state.userEmail,
                                color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBox(state.orders.size.toString(), "Orders", Modifier.weight(1f))
                    StatBox(state.favourites.size.toString(), "Favourites", Modifier.weight(1f))
                    StatBox(state.cartCount.toString(), "In Cart", Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
                Text("Your details", fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Full name") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Save Profile", modifier = Modifier.fillMaxWidth()) {
                    state.userName = name.trim()
                    state.userEmail = email.trim()
                    state.save()
                    state.message = "Profile saved"
                }
                Spacer(Modifier.height(22.dp))
                ProfileRow("▦", "My Orders", state.orders.size.toString() + " order(s)") {
                    state.screen = Screen.ORDERS
                }
                ProfileRow("🪄", "Custom Design Studio", "Design your own craft") {
                    state.screen = Screen.STUDIO
                }
                ProfileRow("♥", "Favourites", state.favourites.size.toString() + " saved") {
                    state.category = "All"; state.search = ""
                    state.screen = Screen.EXPLORE
                    state.message = "Tap ♥ on any craft to save it"
                }
                ProfileRow("🌐", "API & Token", "Dummy API, status codes and secure token") {
                    state.screen = Screen.API
                }
                ProfileRow("🔐", "Permissions & Notifications", "Camera, gallery, location") {
                    state.screen = Screen.PERMISSIONS
                }
                ProfileRow("🎟️", "Coupon", "Use CRAFT10 for 10% off") {
                    state.message = "Coupon code: CRAFT10"
                }
                ProfileRow("ℹ️", "About App", "Custom Art Craft Order v2") {
                    state.message = "Handmade crafts, made in Faisalabad"
                }
                if (state.isLoggedIn) {
                    ProfileRow("🚪", "Logout", "Token delete karke login page par jao") {
                        state.logout()
                    }
                } else {
                    ProfileRow("🔑", "Login", "Login page kholo") {
                        state.screen = Screen.LOGIN
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(label, fontSize = 12.sp, color = Grey)
        }
    }
}

@Composable
fun ProfileRow(emoji: String, title: String, sub: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(sub, fontSize = 12.sp, color = Grey)
            }
            Text("›", fontSize = 22.sp, color = Grey)
        }
    }
}
