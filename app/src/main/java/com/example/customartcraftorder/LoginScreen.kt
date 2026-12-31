package com.example.customartcraftorder

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

// LoginScreen.kt - Login page, DummyJSON API se login aur token secure save
// Same package hai, is liye baaki files se khud connect ho jati hai.

@Composable
fun LoginScreen(state: AppState) {
    val context = LocalContext.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    // Demo account pehle se likha hai taake teacher ko test karna asaan ho
    var username by remember { mutableStateOf("emilys") }
    var password by remember { mutableStateOf("emilyspass") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    fun doLogin() {
        if (username.isBlank() || password.isBlank()) {
            errorText = "Please enter username and password"
            return
        }
        loading = true
        errorText = ""
        executor.execute {
            var code = 0
            var body = ""
            try {
                val connection =
                    URL("https://dummyjson.com/auth/login").openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                val jsonBody = JSONObject()
                    .put("username", username.trim())
                    .put("password", password)
                    .put("expiresInMins", 30)
                    .toString()
                connection.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
                code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream
                else connection.errorStream
                if (stream != null) {
                    body = BufferedReader(InputStreamReader(stream)).use { it.readText() }
                }
                connection.disconnect()
            } catch (e: Exception) {
                body = e.message ?: "Network error"
            }

            mainHandler.post {
                loading = false
                if (code in 200..299) {
                    val json = try { JSONObject(body) } catch (e: Exception) { JSONObject() }
                    val token = json.optString("accessToken")
                    if (token.isNotBlank()) {
                        // Token secure storage mein save, phir Home
                        SecureTokenStore.saveToken(context, token)
                        val fullName = (json.optString("firstName") + " " +
                            json.optString("lastName")).trim()
                        state.loginUser(
                            if (fullName.isBlank()) json.optString("username") else fullName,
                            json.optString("email")
                        )
                        NotificationHelper.show(
                            context, "Task completed", "Login successful. Welcome!"
                        )
                        state.screen = Screen.HOME
                    } else {
                        errorText = "Login failed. Token not received. Please retry."
                    }
                } else if (code == 400 || code == 401) {
                    errorText = "Wrong username or password (status " + code + ")"
                } else if (code == 0) {
                    errorText = "No internet connection. Please retry."
                } else {
                    errorText = "Login failed (status " + code + "). Please retry."
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White)
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Spacer(Modifier.height(10.dp))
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
        Spacer(Modifier.height(22.dp))

        Image(
            painter = painterResource(R.drawable.img_hero),
            contentDescription = "Handmade gifts",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(190.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(24.dp))

        Text("Welcome Back", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text("Login to order handmade art and custom gifts.",
            fontSize = 14.sp, color = Grey)
        Spacer(Modifier.height(20.dp))

        if (state.isLoggedIn) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LightGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("You are already logged in",
                        fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("Continue to Home", modifier = Modifier.fillMaxWidth()) {
                        state.screen = Screen.HOME
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        OutlinedTextField(
            value = username, onValueChange = { username = it },
            label = { Text("Username") }, singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") }, singleLine = true,
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (showPassword) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                Text(
                    if (showPassword) "Hide" else "Show",
                    color = TealDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { showPassword = !showPassword }
                        .padding(8.dp)
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (errorText.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(errorText, color = RedSoft, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text("Retry", color = TealDark, fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { if (!loading) doLogin() }.padding(4.dp))
        }

        Spacer(Modifier.height(20.dp))
        if (loading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(color = Navy, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(12.dp))
                Text("Logging in, please wait...", color = Grey, fontSize = 14.sp)
            }
        } else {
            PrimaryButton("Login", modifier = Modifier.fillMaxWidth()) { doLogin() }
        }

        Spacer(Modifier.height(14.dp))
        Text("Continue as Guest", color = Grey, fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
                .clickable { state.screen = Screen.HOME }.padding(8.dp))
        Spacer(Modifier.height(6.dp))
        Text("Demo account: emilys / emilyspass (DummyJSON API)",
            color = Grey, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
    }
}
