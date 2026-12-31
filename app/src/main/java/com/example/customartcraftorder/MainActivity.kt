package com.example.customartcraftorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// MainActivity.kt - App ki entry file - yahan se app start hoti hai aur screens connect hoti hain
// Same package hai, is liye baaki files se khud connect ho jati hai.

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Navy,
                    secondary = Teal,
                    background = Bg,
                    surface = Color.White
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
                    CraftifyApp()
                }
            }
        }
    }
}

// ---------------- App shell ----------------
@Composable
fun CraftifyApp() {
    val context = LocalContext.current
    val state = remember { AppState(context) }

    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        Box(modifier = Modifier.weight(1f)) {
            when (state.screen) {
                Screen.SPLASH -> SplashScreen(state)
                Screen.LOGIN -> LoginScreen(state)
                Screen.HOME -> HomeScreen(state)
                Screen.EXPLORE -> ExploreScreen(state)
                Screen.DETAIL -> DetailScreen(state)
                Screen.CART -> CartScreen(state)
                Screen.TRACKING -> TrackingScreen(state)
                Screen.ORDERS -> OrdersScreen(state)
                Screen.PROFILE -> ProfileScreen(state)
                Screen.STUDIO -> StudioScreen(state)
                Screen.API -> ApiScreen(state)
                Screen.PERMISSIONS -> PermissionsScreen(state)
            }
        }
        if (state.screen != Screen.SPLASH && state.screen != Screen.LOGIN) {
            MessageBar(state)
            BottomBar(state)
        }
    }
}
