package com.example.customartcraftorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// HomeScreen.kt - Screen 2 - Home / Discover, event banner aur Explore
// Same package hai, is liye baaki files se khud connect ho jati hai.

// ---------------- 2. Home / Discover ----------------
fun filteredProducts(state: AppState): List<Product> {
    return products.filter { p ->
        (state.category == "All" || p.category == state.category) &&
            (state.search.isBlank() ||
                p.name.contains(state.search, true) ||
                p.category.contains(state.search, true))
    }
}

@Composable
fun HomeScreen(state: AppState) {
    val list = filteredProducts(state)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            if (state.userName.isBlank()) "Craft Discovery"
                            else "Hello, " + state.userName,
                            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink
                        )
                        Text("📍 Faisalabad, Pakistan", fontSize = 12.sp, color = Grey)
                    }
                    CircleBtn("🔔") { state.message = "No new notifications" }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.search,
                    onValueChange = { state.search = it },
                    placeholder = { Text("Search paintings, frames, gifts...") },
                    leadingIcon = { Text("⌕", fontSize = 20.sp, color = Grey) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                // Event banner (seasonal - Christmas & New Year)
                Box(
                    modifier = Modifier.fillMaxWidth().height(175.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { state.category = "Gift Box" }
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_event),
                        contentDescription = "Christmas and New Year Sale",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.62f),
                                    Color.Transparent)
                            )
                        )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart)
                            .padding(18.dp)
                    ) {
                        Text("🎄 Christmas & New Year Sale",
                            color = Color.White, fontSize = 19.sp,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Up to 30% OFF on gift boxes\nand festive hampers",
                            color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Shop Gifts  →", color = Gold, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                // Custom studio banner
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Navy, NavySoft)))
                        .clickable { state.screen = Screen.STUDIO }
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Design Your Own Craft", color = Color.White,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Pick style, colour and name. Live preview inside.",
                                color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Open Studio  →", color = Gold, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        Text("🪄", fontSize = 46.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Categories", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { c ->
                    Chip(c, state.category == c) { state.category = c }
                }
            }
        }

        item { SectionTitle("Popular Near You", "See All") { state.screen = Screen.EXPLORE } }
        item {
            if (list.isEmpty()) {
                Text("No craft found. Try another search.", color = Grey,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(list.take(8)) { p -> PopularCard(state, p) }
                }
            }
        }

        item { SectionTitle("Popular Crafts", "See all") { state.screen = Screen.EXPLORE } }
        items(list) { p ->
            ProductRow(state, p)
        }
    }
}

@Composable
fun PopularCard(state: AppState, p: Product) {
    Card(
        modifier = Modifier.width(190.dp).clickable {
            state.selected = p; state.screen = Screen.DETAIL
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            ProductVisual(p, Modifier.fillMaxWidth().height(120.dp), 58)
            Column(modifier = Modifier.padding(12.dp)) {
                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(p.category + " • Handmade", fontSize = 11.sp, color = Grey)
                Spacer(Modifier.height(4.dp))
                RatingLine(p)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(money(p.price), fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(Navy)
                            .clickable { state.addToCart(p) },
                        contentAlignment = Alignment.Center
                    ) { Text("+", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun ProductRow(state: AppState, p: Product) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { state.selected = p; state.screen = Screen.DETAIL },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductVisual(p, Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)), 42)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(p.desc, fontSize = 12.sp, color = Grey,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                RatingLine(p)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(money(p.price), fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    Text(money(p.oldPrice), fontSize = 12.sp, color = Grey)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (state.favourites.contains(p.id)) "♥" else "♡",
                    fontSize = 22.sp,
                    color = if (state.favourites.contains(p.id)) RedSoft else Grey,
                    modifier = Modifier.clickable { state.toggleFav(p.id) }.padding(4.dp))
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(Navy)
                        .clickable { state.addToCart(p) },
                    contentAlignment = Alignment.Center
                ) { Text("+", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ---------------- Explore (grid list) ----------------
@Composable
fun ExploreScreen(state: AppState) {
    val list = filteredProducts(state)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            TopBar("Explore Crafts", state)
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                OutlinedTextField(
                    value = state.search,
                    onValueChange = { state.search = it },
                    placeholder = { Text("Search crafts...") },
                    leadingIcon = { Text("⌕", fontSize = 20.sp, color = Grey) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { c -> Chip(c, state.category == c) { state.category = c } }
            }
            Spacer(Modifier.height(8.dp))
            Text(list.size.toString() + " crafts found", color = Grey, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(6.dp))
        }
        if (list.isEmpty()) {
            item {
                Text("No craft found. Clear search or pick another category.",
                    color = Grey, modifier = Modifier.padding(20.dp))
            }
        }
        items(list.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                pair.forEach { p ->
                    Box(modifier = Modifier.weight(1f)) { PopularCard(state, p) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
