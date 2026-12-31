package com.example.customartcraftorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// SplashScreen.kt - Screen 1 - Splash aur Onboarding
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- 1. Splash & Onboarding ----------------
@Composable
fun SplashScreen(state: AppState) {
    var page by remember { mutableStateOf(0) }
    val pageImages = listOf(
        R.drawable.img_hero, R.drawable.img_pencil_sketch, R.drawable.img_gift_box
    )
    val pages = listOf(
        Triple("🎨", "Handmade art,\ndelivered to your doorstep",
            "Paintings, frames, gift boxes and sketches, made by hand only for you."),
        Triple("✏️", "Your photo,\nturned into a sketch",
            "Send your favourite photo and get a realistic pencil portrait."),
        Triple("🎁", "Custom gifts\nfor every occasion",
            "Birthday, Eid, anniversary - design it yourself in our studio.")
    )
    val current = pages[page]

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White)
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                    .background(Navy),
                contentAlignment = Alignment.Center
            ) { Text("🎨", fontSize = 22.sp) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Custom Art Craft Order", fontWeight = FontWeight.Bold,
                    fontSize = 17.sp, color = Ink)
                Text("Handmade with love", fontSize = 12.sp, color = Grey)
            }
        }
        Spacer(Modifier.height(26.dp))

        // Hero visual - real photo
        Image(
            painter = painterResource(pageImages[page]),
            contentDescription = "Handmade gifts",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(330.dp)
                .clip(RoundedCornerShape(28.dp))
        )

        Spacer(Modifier.height(28.dp))
        Text(current.second, fontSize = 27.sp, fontWeight = FontWeight.Bold,
            color = Ink, lineHeight = 34.sp)
        Spacer(Modifier.height(10.dp))
        Text(current.third, fontSize = 15.sp, color = Grey, lineHeight = 22.sp)
        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            if (page < 2) "Next" else "Get Started",
            modifier = Modifier.fillMaxWidth()
        ) {
            if (page < 2) page++
            else state.screen = if (state.isLoggedIn) Screen.HOME else Screen.LOGIN
        }
        if (page < 2) {
            Spacer(Modifier.height(8.dp))
            Text("Skip", color = Grey, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable {
                    state.screen = if (state.isLoggedIn) Screen.HOME else Screen.LOGIN
                }
                    .padding(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            pages.indices.forEach { i ->
                Box(
                    modifier = Modifier.padding(horizontal = 3.dp)
                        .width(if (i == page) 26.dp else 8.dp).height(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (i == page) Navy else LightGrey)
                        .clickable { page = i }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
