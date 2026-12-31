package com.example.customartcraftorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Components.kt - Chhote reusable hisse - buttons, cards, bottom bar
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- Small reusable pieces ----------------
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Navy, contentColor = Color.White)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Real product photos: files must be in res/drawable (see README)
fun productImage(p: Product): Int {
    return when (p.id) {
        1 -> R.drawable.img_painting
        2 -> R.drawable.img_name_frame
        3 -> R.drawable.img_gift_box
        4 -> R.drawable.img_pencil_sketch
        5 -> R.drawable.img_resin_keychain
        6 -> R.drawable.img_calligraphy
        7 -> R.drawable.img_watercolor
        8 -> R.drawable.img_collage_frame
        9 -> R.drawable.img_birthday_box
        10 -> R.drawable.img_charcoal
        11 -> R.drawable.img_resin_coaster
        12 -> R.drawable.img_calligraphy_plate
        13 -> R.drawable.img_mini_acrylic
        14 -> R.drawable.img_anniversary_frame
        15 -> R.drawable.img_eid_hamper
        16 -> R.drawable.img_resin_name_stand
        17 -> R.drawable.img_gold_necklace
        18 -> R.drawable.img_silver_bracelet
        19 -> R.drawable.img_earrings
        20 -> R.drawable.img_ring_box
        21 -> R.drawable.img_mens_watch
        22 -> R.drawable.img_womens_watch
        23 -> R.drawable.img_smart_watch
        24 -> R.drawable.img_perfume_luxury
        25 -> R.drawable.img_perfume_set
        26 -> R.drawable.img_attar_perfume
        27 -> R.drawable.img_chocolate_box
        28 -> R.drawable.img_flower_box
        29 -> R.drawable.img_birthday_decor
        30 -> R.drawable.img_birthday_balloons
        31 -> R.drawable.img_teddy_bear
        32 -> R.drawable.img_candle_set
        33 -> R.drawable.img_mug_set
        34 -> R.drawable.img_mens_wallet
        35 -> R.drawable.img_handbag
        36 -> R.drawable.img_sunglasses
        37 -> R.drawable.img_skincare_set
        38 -> R.drawable.img_dry_fruits_hamper
        39 -> R.drawable.img_cash_bouquet
        40 -> R.drawable.img_photo_lamp
        else -> R.drawable.img_hero
    }
}

@Composable
fun ProductVisual(p: Product, modifier: Modifier = Modifier, emojiSize: Int = 64) {
    Image(
        painter = painterResource(productImage(p)),
        contentDescription = p.name,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun RatingLine(p: Product) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("★ " + p.rating, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("  (" + p.reviews + ")  •  " + p.time, color = Grey, fontSize = 12.sp)
    }
}

@Composable
fun SectionTitle(title: String, action: String = "", onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
        if (action.isNotEmpty()) {
            Text(action, color = TealDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onAction() })
        }
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) Navy else Color.White)
            .border(1.dp, if (selected) Navy else LightGrey, RoundedCornerShape(50.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(text, color = if (selected) Color.White else Ink,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CircleBtn(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).shadow(3.dp, CircleShape).clip(CircleShape)
            .background(Color.White).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 17.sp, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BottomBar(state: AppState) {
    val tabs = listOf(
        Triple(Screen.HOME, "⌂", "Home"),
        Triple(Screen.EXPLORE, "⌕", "Explore"),
        Triple(Screen.CART, "🛒", "Cart"),
        Triple(Screen.ORDERS, "▦", "Orders"),
        Triple(Screen.PROFILE, "◉", "Profile")
    )
    Surface(shadowElevation = 10.dp, color = Color.White) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { tab ->
                val active = state.screen == tab.first ||
                        (tab.first == Screen.HOME && state.screen == Screen.DETAIL)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp).clickable { state.screen = tab.first }
                        .padding(vertical = 2.dp)
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Text(tab.second, fontSize = 20.sp,
                            color = if (active) Navy else Grey, fontWeight = FontWeight.Bold)
                        if (tab.first == Screen.CART && state.cartCount > 0) {
                            Box(
                                modifier = Modifier.size(17.dp).clip(CircleShape)
                                    .background(RedSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(state.cartCount.toString(), color = Color.White,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(tab.third, fontSize = 11.sp,
                        color = if (active) Navy else Grey,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
fun TopBar(title: String, state: AppState, back: Screen? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back != null) {
            CircleBtn("‹") { state.screen = back }
            Spacer(Modifier.width(12.dp))
        }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.weight(1f))
        if (state.cartCount > 0 && state.screen != Screen.CART) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50.dp)).background(Navy)
                    .clickable { state.screen = Screen.CART }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("🛒 " + state.cartCount, color = Color.White,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MessageBar(state: AppState) {
    if (state.message.isNotEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp)).background(TealDark)
                .clickable { state.message = "" }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(state.message + "   ✕", color = Color.White, fontSize = 13.sp)
        }
    }
}
