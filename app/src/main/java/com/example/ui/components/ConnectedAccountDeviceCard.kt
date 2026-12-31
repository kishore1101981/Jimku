package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.UserProfile
import com.example.data.WearSyncStatus
import com.example.data.safeFirebaseAuth
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LiveDeviceDetails(
    val phoneModel: String,
    val osVersion: String,
    val securityPatch: String?,
    val abi: String,
    val screenSpec: String,
    val totalRam: String,
    val batteryText: String,
    val isCharging: Boolean,
    val networkText: String
)

private fun readLiveDeviceDetails(context: Context): LiveDeviceDetails {
    val manufacturer = Build.MANUFACTURER.orEmpty()
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
    val model = Build.MODEL.orEmpty().trim()
    val fullModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
        model
    } else {
        "$manufacturer $model".trim()
    }.ifEmpty { "Android Device" }

    val osVersion = "Android ${Build.VERSION.RELEASE ?: "?"} (API ${Build.VERSION.SDK_INT})"
    val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Build.VERSION.SECURITY_PATCH?.takeIf { it.isNotBlank() }
    } else null
    val abi = Build.SUPPORTED_ABIS?.firstOrNull() ?: "Unknown"
    val dm = context.resources.displayMetrics
    val screenSpec = "${dm.widthPixels}×${dm.heightPixels} (${dm.densityDpi} dpi)"

    val totalRam = try {
        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val gb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        if (gb > 0.1) String.format(Locale.US, "%.1f GB RAM", gb) else "Unavailable"
    } catch (_: Exception) {
        "Unavailable"
    }

    var batteryText = "Unavailable"
    var isCharging = false
    try {
        val batt = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (batt != null) {
            val level = batt.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = batt.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = batt.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            if (level >= 0 && scale > 0) {
                val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
                batteryText = if (isCharging) "$pct% • Charging" else "$pct%"
            }
        }
    } catch (_: Exception) {
        // Keep safe fallback
    }

    val networkText = try {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val net = cm?.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi • Connected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular • Connected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet • Connected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN • Connected"
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> "Online"
            else -> "Offline"
        }
    } catch (_: Exception) {
        "Unknown"
    }

    return LiveDeviceDetails(
        phoneModel = fullModel,
        osVersion = osVersion,
        securityPatch = securityPatch,
        abi = abi,
        screenSpec = screenSpec,
        totalRam = totalRam,
        batteryText = batteryText,
        isCharging = isCharging,
        networkText = networkText
    )
}

@Composable
fun ConnectedUserInfoCard(
    profile: UserProfile?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val firebaseUser = remember(context) { safeFirebaseAuth(context)?.currentUser }
    val isSignedIn = firebaseUser != null

    val displayName = when {
        !firebaseUser?.displayName.isNullOrBlank() -> firebaseUser!!.displayName!!
        !profile?.displayName.isNullOrBlank() -> profile!!.displayName
        else -> "Guest Athlete"
    }
    val email = firebaseUser?.email?.takeIf { it.isNotBlank() } ?: "Offline / Local Mode"
    val photoUrl = firebaseUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() }
    val provider = remember(firebaseUser) {
        if (firebaseUser == null) {
            "Local Guest Session"
        } else {
            val providers = firebaseUser.providerData
                .map { it.providerId }
                .filter { it != "firebase" }
            when {
                providers.contains("google.com") -> "Google Sign-In"
                providers.isNotEmpty() -> providers.joinToString(", ")
                else -> "Firebase Account"
            }
        }
    }
    val shortUid = remember(firebaseUser) {
        val raw = firebaseUser?.uid ?: return@remember "guest"
        if (raw.length > 10) "${raw.take(5)}…${raw.takeLast(4)}" else raw
    }
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }
    val timeFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.US) }
    val joinedLabel = remember(firebaseUser?.metadata?.creationTimestamp) {
        val ts = firebaseUser?.metadata?.creationTimestamp ?: 0L
        if (ts > 0L) dateFmt.format(Date(ts)) else null
    }
    val lastSignInLabel = remember(firebaseUser?.metadata?.lastSignInTimestamp) {
        val ts = firebaseUser?.metadata?.lastSignInTimestamp ?: 0L
        if (ts > 0L) timeFmt.format(Date(ts)) else null
    }
    val initials = remember(displayName) {
        displayName.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "JP" }
    }
    val statusColor = if (isSignedIn) NeonVolt else EmberAmber
    val statusText = if (isSignedIn) "CONNECTED" else "OFFLINE"

    IronCard(
        borderColor = statusColor.copy(alpha = 0.48f),
        modifier = modifier.testTag("settings_connected_user_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = "Connected user",
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CONNECTED USER",
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(IronSurfaceHigh)
                        .border(1.5.dp, statusColor.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "$displayName profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (firebaseUser?.isEmailVerified == true) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Verified account",
                                tint = NeonVolt,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(IronObsidian.copy(alpha = 0.85f))
                    .border(1.dp, IronOutline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    DetailKVRow("Provider", provider, valueColor = if (isSignedIn) SteelCyan else EmberAmber)
                    DetailKVRow("Account ID", shortUid)
                    joinedLabel?.let { DetailKVRow("Member Since", it) }
                    lastSignInLabel?.let { DetailKVRow("Last Sign-In", it) }
                    if (profile != null) {
                        DetailKVRow(
                            "Plan & Streak",
                            "${if (profile.proUnlocked) "Pro Active" else "Standard"} • ${profile.streakDays}d streak",
                            valueColor = NeonVolt
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectedDeviceDetailsCard(
    wearSyncStatus: WearSyncStatus,
    selectedWatchBrand: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val device = remember(context) { readLiveDeviceDetails(context) }
    val watchConnected = wearSyncStatus.connectedNodeCount > 0
    val watchColor = if (watchConnected) NeonVolt else SteelCyan
    val lastSyncLabel = remember(wearSyncStatus.lastSyncTimeMs) {
        if (wearSyncStatus.lastSyncTimeMs > 0L) {
            SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(wearSyncStatus.lastSyncTimeMs))
        } else {
            "Not synced yet"
        }
    }

    IronCard(
        borderColor = SteelCyan.copy(alpha = 0.42f),
        modifier = modifier.testTag("settings_connected_device_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Devices,
                        contentDescription = "Connected devices",
                        tint = SteelCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CONNECTED DEVICE DETAILS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Phone Hardware Details
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(IronObsidian.copy(alpha = 0.85f))
                    .border(1.dp, IronOutline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = NeonVolt,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = device.phoneModel,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    DetailKVRow("OS Version", device.osVersion)
                    device.securityPatch?.let { DetailKVRow("Security Patch", it) }
                    DetailKVRow("Architecture", device.abi)
                    DetailKVRow("Display", device.screenSpec)
                    DetailKVRow("Memory", device.totalRam)
                    DetailKVRow(
                        label = "Battery",
                        value = device.batteryText,
                        valueColor = if (device.isCharging) NeonVolt else Color.White,
                        icon = if (device.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
                    )
                    DetailKVRow(
                        label = "Network",
                        value = device.networkText,
                        valueColor = if (device.networkText.contains("Connected") || device.networkText == "Online") SteelCyan else EmberAmber,
                        icon = Icons.Rounded.Wifi
                    )
                }
            }

            // Connected Smartwatch / Wear OS Device
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(IronObsidian.copy(alpha = 0.85f))
                    .border(1.dp, watchColor.copy(alpha = if (watchConnected) 0.55f else 0.25f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Watch,
                                contentDescription = null,
                                tint = watchColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Wear OS Companion",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(watchColor.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (watchConnected) "${wearSyncStatus.connectedNodeCount} PAIRED" else "NOT PAIRED",
                                style = MaterialTheme.typography.labelSmall,
                                color = watchColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    DetailKVRow("Watch Profile", selectedWatchBrand)
                    DetailKVRow(
                        "Connected Name",
                        if (wearSyncStatus.connectedNodeNames.isNotEmpty()) {
                            wearSyncStatus.connectedNodeNames.joinToString(", ")
                        } else {
                            "No watch connected"
                        },
                        valueColor = if (watchConnected) NeonVolt else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DetailKVRow("Last Sync", lastSyncLabel)
                }
            }
        }
    }
}

@Composable
private fun DetailKVRow(
    label: String,
    value: String,
    valueColor: Color = Color.White,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = valueColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
