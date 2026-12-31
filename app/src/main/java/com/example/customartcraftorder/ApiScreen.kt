package com.example.customartcraftorder

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

// ApiScreen.kt - DummyJSON API test, status codes, loading/error/retry aur secure token

private data class ApiResult(val code: Int, val body: String)

private fun statusMeaning(code: Int): String {
    return when (code) {
        200 -> "200 OK - Request successful"
        201 -> "201 Created - New data created"
        400 -> "400 Bad Request - Galat data bheja"
        401 -> "401 Unauthorized - Login/token galat hai"
        403 -> "403 Forbidden - Permission nahi hai"
        404 -> "404 Not Found - Page/data nahi mila"
        500 -> "500 Server Error - Server ki taraf masla hai"
        else -> code.toString() + " - Server response"
    }
}

private fun apiRequest(method: String, urlText: String, jsonBody: String?): ApiResult {
    val connection = URL(urlText).openConnection() as HttpURLConnection
    try {
        connection.requestMethod = method
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.setRequestProperty("Content-Type", "application/json")
        if (jsonBody != null) {
            connection.doOutput = true
            connection.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = if (stream == null) "" else BufferedReader(
            InputStreamReader(stream, Charsets.UTF_8)
        ).use { it.readText() }
        return ApiResult(code, body)
    } finally {
        connection.disconnect()
    }
}

@Composable
fun ApiScreen(state: AppState) {
    val context = LocalContext.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var username by remember { mutableStateOf("emilys") }
    var password by remember { mutableStateOf("emilyspass") }
    var loading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("No request sent yet") }
    var resultText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    var lastAction by remember { mutableStateOf("") }
    var tokenText by remember { mutableStateOf(SecureTokenStore.maskedToken(context)) }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    fun runRequest(action: String) {
        lastAction = action
        loading = true
        errorText = ""
        resultText = ""
        statusText = "Loading..."

        executor.execute {
            try {
                val result = when (action) {
                    "products" -> apiRequest(
                        "GET", "https://dummyjson.com/products?limit=5", null
                    )
                    "notfound" -> apiRequest(
                        "GET", "https://dummyjson.com/http/404", null
                    )
                    "server" -> apiRequest(
                        "GET", "https://dummyjson.com/http/500", null
                    )
                    else -> {
                        val body = JSONObject()
                            .put("username", username.trim())
                            .put("password", password)
                            .put("expiresInMins", 30)
                            .toString()
                        apiRequest("POST", "https://dummyjson.com/auth/login", body)
                    }
                }

                mainHandler.post {
                    loading = false
                    statusText = statusMeaning(result.code)
                    if (result.code in 200..299) {
                        errorText = ""
                        if (action == "products") {
                            val products = JSONObject(result.body).optJSONArray("products")
                            val names = mutableListOf<String>()
                            if (products != null) {
                                for (i in 0 until products.length()) {
                                    names.add(
                                        (i + 1).toString() + ". " +
                                            products.optJSONObject(i)?.optString("title")
                                    )
                                }
                            }
                            resultText = names.joinToString("\n")
                        } else if (action == "login") {
                            val json = JSONObject(result.body)
                            val token = json.optString("accessToken")
                            if (token.isNotBlank()) {
                                SecureTokenStore.saveToken(context, token)
                                tokenText = SecureTokenStore.maskedToken(context)
                                resultText = "Login successful: " +
                                    json.optString("username") +
                                    "\nToken secure storage mein save ho gaya."
                            } else {
                                resultText = result.body.take(400)
                            }
                        } else {
                            resultText = result.body.take(400)
                        }
                        NotificationHelper.show(
                            context, "Task completed",
                            "API request completed: " + statusText
                        )
                    } else {
                        resultText = result.body.take(400)
                        errorText = "Request failed. Neeche Retry dabao."
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    loading = false
                    statusText = "Network error"
                    errorText = "Internet check karo aur Retry dabao.\n" +
                        (e.message ?: "Unknown error")
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            TopBar("API & Token", state, Screen.PROFILE)
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Dummy API website: dummyjson.com",
                    fontSize = 14.sp, color = Grey
                )
                Spacer(Modifier.height(16.dp))

                PrimaryButton("Load Products (200)", Modifier.fillMaxWidth()) {
                    runRequest("products")
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Test 404 Error", Modifier.fillMaxWidth()) {
                    runRequest("notfound")
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Test 500 Error", Modifier.fillMaxWidth()) {
                    runRequest("server")
                }

                Spacer(Modifier.height(24.dp))
                Text("Dummy Login", fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = username, onValueChange = { username = it },
                    label = { Text("Username") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Login and Save Token", Modifier.fillMaxWidth()) {
                    runRequest("login")
                }
                Spacer(Modifier.height(10.dp))
                Text(tokenText, fontSize = 13.sp, color = Grey)
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Clear Saved Token", Modifier.fillMaxWidth()) {
                    SecureTokenStore.clearToken(context)
                    tokenText = SecureTokenStore.maskedToken(context)
                    state.message = "Token deleted"
                }

                Spacer(Modifier.height(24.dp))
                if (loading) {
                    CircularProgressIndicator(color = Teal)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading, please wait...", color = Grey)
                    Spacer(Modifier.height(14.dp))
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Status", fontWeight = FontWeight.Bold, color = Ink)
                        Text(statusText, color = Grey, fontSize = 14.sp)
                        if (resultText.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(resultText, color = Ink, fontSize = 14.sp)
                        }
                        if (errorText.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(errorText, color = RedSoft, fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (errorText.isNotBlank() && lastAction.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton("Retry", Modifier.fillMaxWidth()) {
                        runRequest(lastAction)
                    }
                }
            }
        }
    }
}
