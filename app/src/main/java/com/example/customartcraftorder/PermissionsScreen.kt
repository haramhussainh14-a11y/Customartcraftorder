package com.example.customartcraftorder

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// PermissionsScreen.kt - Camera, gallery, location aur notification permissions

private fun permissionStatus(
    context: Context,
    permission: String,
    asked: Boolean
): String {
    val granted = ContextCompat.checkSelfPermission(
        context, permission
    ) == PackageManager.PERMISSION_GRANTED
    if (granted) return "Allowed"
    if (!asked) return "Not asked yet"

    val activity = context as? Activity
    val showRationale = activity != null &&
        ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    return if (showRationale) "Denied - dobara pooch sakte hain"
    else "Never ask again - Settings se allow karo"
}

private fun lastLocationText(context: Context): String {
    val granted = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return "Location permission nahi mili"

    return try {
        val manager =
            context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        if (location == null) "Location abhi available nahi, GPS on karke dobara try karo"
        else "Latitude: " + location.latitude + "\nLongitude: " + location.longitude
    } catch (e: Exception) {
        "Location nahi mil saki: " + (e.message ?: "unknown error")
    }
}

@Composable
fun PermissionCard(
    title: String,
    status: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text("Status: " + status, fontSize = 13.sp, color = Grey)
            Spacer(Modifier.height(12.dp))
            PrimaryButton(buttonText, Modifier.fillMaxWidth()) { onClick() }
        }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
fun PermissionsScreen(state: AppState) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }

    var cameraAsked by remember { mutableStateOf(false) }
    var locationAsked by remember { mutableStateOf(false) }
    var notificationAsked by remember { mutableStateOf(false) }

    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var galleryUri by remember { mutableStateOf<Uri?>(null) }
    var locationText by remember { mutableStateOf("Location abhi check nahi ki") }
    var messageText by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        cameraBitmap = bitmap
        messageText = if (bitmap != null) "Camera photo mil gayi"
        else "Camera photo cancel ho gayi"
        if (bitmap != null) {
            NotificationHelper.show(context, "Task completed", "Camera photo saved in app screen")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraAsked = true
        refresh++
        if (granted) cameraLauncher.launch(null)
        else messageText = "Camera permission denied"
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        galleryUri = uri
        messageText = if (uri != null) "Gallery image select ho gayi"
        else "Gallery selection cancel ho gayi"
        if (uri != null) {
            NotificationHelper.show(context, "Task completed", "Gallery image selected")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationAsked = true
        refresh++
        locationText = if (granted) lastLocationText(context)
        else "Location permission denied"
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationAsked = true
        refresh++
        messageText = if (granted) "Notifications allowed"
        else "Notifications denied / never ask"
        if (granted) {
            NotificationHelper.show(
                context, "Notifications on", "Ab task complete honay par notification aayegi"
            )
        }
    }

    val galleryBitmap = remember(galleryUri) {
        val uri = galleryUri
        if (uri == null) null else try {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            }
        } catch (e: Exception) {
            null
        }
    }

    // refresh sirf status dobara parhne ke liye hai
    val refreshValue = refresh

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            TopBar("Permissions", state, Screen.PROFILE)
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Camera, gallery, location aur notifications ki permission yahan test karo.",
                    fontSize = 14.sp, color = Grey
                )
                Spacer(Modifier.height(16.dp))

                PermissionCard(
                    "Camera",
                    permissionStatus(context, Manifest.permission.CAMERA, cameraAsked) +
                        if (refreshValue < 0) "" else "",
                    "Ask Camera Permission"
                ) {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }

                PermissionCard(
                    "Gallery",
                    if (galleryUri == null) "Photo picker se image select karo"
                    else "Image selected",
                    "Open Gallery"
                ) {
                    galleryLauncher.launch("image/*")
                }

                PermissionCard(
                    "Location",
                    permissionStatus(
                        context, Manifest.permission.ACCESS_FINE_LOCATION, locationAsked
                    ),
                    "Ask Location Permission"
                ) {
                    locationPermissionLauncher.launch(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                }
                Text(locationText, fontSize = 13.sp, color = Grey)
                Spacer(Modifier.height(14.dp))

                val notificationStatus = if (Build.VERSION.SDK_INT < 33) {
                    "Allowed (old Android version)"
                } else {
                    permissionStatus(
                        context, Manifest.permission.POST_NOTIFICATIONS, notificationAsked
                    )
                }
                PermissionCard(
                    "Notifications",
                    notificationStatus,
                    "Ask Notification Permission"
                ) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        notificationPermissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    } else {
                        messageText = "Is Android version mein alag permission nahi chahiye"
                        NotificationHelper.show(
                            context, "Task completed", "Test notification"
                        )
                    }
                }

                PrimaryButton("Send Test Notification", Modifier.fillMaxWidth()) {
                    NotificationHelper.show(
                        context, "Task completed",
                        "Ye test notification hai. Kaam complete ho gaya."
                    )
                    messageText = "Notification bhejne ki koshish ho gayi. " +
                        "Agar nazar na aaye to notification permission check karo."
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Open App Settings", Modifier.fillMaxWidth()) {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + context.packageName)
                    )
                    context.startActivity(intent)
                }

                if (messageText.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Text(messageText, color = Ink, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold)
                }

                val shownBitmap = cameraBitmap ?: galleryBitmap
                if (shownBitmap != null) {
                    Spacer(Modifier.height(18.dp))
                    Text("Selected Image", fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    Image(
                        bitmap = shownBitmap.asImageBitmap(),
                        contentDescription = "Selected image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        }
    }
}
