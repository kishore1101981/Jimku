package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.wearable.Wearable
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class HealthStatus {
    PASS,
    WARN,
    FAIL
}

data class DiagnosticCheckItem(
    val id: String,
    val category: String,
    val title: String,
    val status: HealthStatus,
    val value: String,
    val detail: String,
    val fixHint: String? = null
)

data class DiagnosticReport(
    val checkedAtEpochMs: Long,
    val checks: List<DiagnosticCheckItem>,
    val cacheBytes: Long,
    val apkSizeBytes: Long,
    val signingSha1: String
) {
    val passCount: Int get() = checks.count { it.status == HealthStatus.PASS }
    val warnCount: Int get() = checks.count { it.status == HealthStatus.WARN }
    val failCount: Int get() = checks.count { it.status == HealthStatus.FAIL }
    val overallStatus: HealthStatus
        get() = when {
            failCount > 0 -> HealthStatus.FAIL
            warnCount > 0 -> HealthStatus.WARN
            else -> HealthStatus.PASS
        }
    val scorePercent: Int
        get() {
            if (checks.isEmpty()) return 100
            val points = checks.sumOf {
                when (it.status) {
                    HealthStatus.PASS -> 100
                    HealthStatus.WARN -> 65
                    HealthStatus.FAIL -> 15
                }
            }
            return (points / checks.size).coerceIn(0, 100)
        }
}

object AppDiagnostics {

    suspend fun runFullHealthCheck(
        context: Context,
        githubRepo: String = ""
    ): DiagnosticReport = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val checks = mutableListOf<DiagnosticCheckItem>()

        // 1. App Build & APK Integrity
        val apkSizeBytes = readApkSizeBytes(appContext)
        val signingSha1 = readSigningSha1(appContext)
        val installSource = readInstallerPackage(appContext)

        checks += DiagnosticCheckItem(
            id = "build_version",
            category = "Build & Integrity",
            title = "App Version",
            status = HealthStatus.PASS,
            value = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            detail = "Package ${appContext.packageName} • Installer: $installSource"
        )

        checks += DiagnosticCheckItem(
            id = "apk_size",
            category = "Build & Integrity",
            title = "Installed APK Size",
            status = if (apkSizeBytes in 1..(12L * 1024L * 1024L)) HealthStatus.PASS else HealthStatus.WARN,
            value = if (apkSizeBytes > 0L) formatBytes(apkSizeBytes) else "Unknown",
            detail = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • ${Build.MANUFACTURER} ${Build.MODEL}",
            fixHint = if (apkSizeBytes > 12L * 1024L * 1024L) "Keep release builds shrunk with R8 for smaller updates." else null
        )

        checks += DiagnosticCheckItem(
            id = "signing_sha1",
            category = "Build & Integrity",
            title = "Signing Certificate SHA-1",
            status = if (signingSha1 != "Unavailable") HealthStatus.PASS else HealthStatus.WARN,
            value = if (signingSha1 != "Unavailable") "${signingSha1.take(14)}…" else "Unavailable",
            detail = signingSha1,
            fixHint = if (signingSha1 != "Unavailable") "Match this SHA-1 in Firebase Console for Google Sign-In." else null
        )

        // 2. Google Sign-In & Firebase Readiness (boolean checks only, never exposes raw keys/IDs)
        val firebaseReady = isFirebaseReady(appContext)
        val firebaseAppCount = try {
            FirebaseApp.getApps(appContext).size
        } catch (_: Exception) {
            0
        }
        val webClientResId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName
        )
        val hasWebClientId = webClientResId != 0 && runCatching {
            appContext.getString(webClientResId).isNotBlank()
        }.getOrDefault(false)

        val playServicesCode = try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext)
        } catch (_: Exception) {
            ConnectionResult.SERVICE_MISSING
        }
        val playServicesOk = playServicesCode == ConnectionResult.SUCCESS

        checks += DiagnosticCheckItem(
            id = "firebase_init",
            category = "Sign-In & Cloud",
            title = "Firebase Configuration",
            status = if (firebaseReady && firebaseAppCount > 0) HealthStatus.PASS else HealthStatus.WARN,
            value = if (firebaseReady) "Ready ($firebaseAppCount app)" else "Offline Mode",
            detail = if (firebaseReady) {
                "google-services configuration loaded and Firebase initialized."
            } else {
                "Firebase is not initialized; running in offline-capable mode."
            },
            fixHint = if (!firebaseReady) "Include google-services.json during build to enable cloud sync." else null
        )

        checks += DiagnosticCheckItem(
            id = "google_signin",
            category = "Sign-In & Cloud",
            title = "Google Sign-In Readiness",
            status = when {
                firebaseReady && hasWebClientId && playServicesOk -> HealthStatus.PASS
                !playServicesOk -> HealthStatus.FAIL
                else -> HealthStatus.WARN
            },
            value = when {
                firebaseReady && hasWebClientId && playServicesOk -> "Ready"
                !playServicesOk -> "Play Services Missing"
                !hasWebClientId -> "Web Client Missing"
                else -> "Unavailable"
            },
            detail = "Web client ID kept: ${if (hasWebClientId) "Yes" else "No"} • Play Services: ${if (playServicesOk) "OK" else "Code $playServicesCode"}",
            fixHint = when {
                !playServicesOk -> "Update or install Google Play Services on this device."
                !hasWebClientId -> "Rebuild with google-services.json and keep.xml intact."
                else -> null
            }
        )

        val currentUser = safeFirebaseAuth(appContext)?.currentUser
        checks += DiagnosticCheckItem(
            id = "auth_session",
            category = "Sign-In & Cloud",
            title = "Account Session",
            status = HealthStatus.PASS,
            value = if (currentUser != null) "Signed In" else "Guest / Offline",
            detail = if (currentUser != null) {
                "Authenticated Google account active for cloud sync."
            } else {
                "No active cloud session. Local guest features work normally."
            }
        )

        // 3. Network & Update Channel
        val networkInfo = inspectNetwork(appContext)
        checks += DiagnosticCheckItem(
            id = "network",
            category = "Network & Updates",
            title = "Internet Connectivity",
            status = when {
                networkInfo.validated -> HealthStatus.PASS
                networkInfo.connected -> HealthStatus.WARN
                else -> HealthStatus.FAIL
            },
            value = networkInfo.label,
            detail = networkInfo.detail,
            fixHint = if (!networkInfo.validated) "Check Wi-Fi or mobile data connection." else null
        )

        val effectiveRepo = GitHubReleaseChecker.resolveEffectiveRepo(appContext, githubRepo)
        if (effectiveRepo.isBlank()) {
            checks += DiagnosticCheckItem(
                id = "update_channel",
                category = "Network & Updates",
                title = "Update Channel",
                status = HealthStatus.WARN,
                value = "Play Only",
                detail = "No GitHub repository configured for release fallback checks.",
                fixHint = "Set owner/repo inside App Updates Hub if installing from GitHub Releases."
            )
        } else {
            val ping = pingGitHubReleases(effectiveRepo, networkInfo.connected)
            checks += DiagnosticCheckItem(
                id = "update_channel",
                category = "Network & Updates",
                title = "GitHub Releases Reachability",
                status = ping.status,
                value = ping.value,
                detail = "Repo: $effectiveRepo • ${ping.detail}",
                fixHint = ping.fixHint
            )
        }

        // 4. Storage, Cache & Memory
        val cacheBytes = computeDirSize(appContext.cacheDir) +
            (appContext.externalCacheDir?.let { computeDirSize(it) } ?: 0L)
        val cacheMb = cacheBytes / (1024.0 * 1024.0)
        checks += DiagnosticCheckItem(
            id = "cache_size",
            category = "Storage & Memory",
            title = "Temporary Cache",
            status = when {
                cacheMb < 25.0 -> HealthStatus.PASS
                cacheMb < 75.0 -> HealthStatus.WARN
                else -> HealthStatus.FAIL
            },
            value = formatBytes(cacheBytes),
            detail = "Includes cached images and temporary files (user data excluded).",
            fixHint = if (cacheMb >= 25.0) "Use Clear Cache to reclaim temporary storage." else null
        )

        val storage = readInternalStorage()
        val freeMb = storage.availableBytes / (1024L * 1024L)
        checks += DiagnosticCheckItem(
            id = "storage_free",
            category = "Storage & Memory",
            title = "Device Free Storage",
            status = when {
                freeMb >= 1024L -> HealthStatus.PASS
                freeMb >= 300L -> HealthStatus.WARN
                else -> HealthStatus.FAIL
            },
            value = "${formatBytes(storage.availableBytes)} free",
            detail = "Total internal storage: ${formatBytes(storage.totalBytes)}",
            fixHint = if (freeMb < 1024L) "Low free space may slow down app updates or photo vault saves." else null
        )

        val rt = Runtime.getRuntime()
        val usedMem = (rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)
        val maxMem = rt.maxMemory().coerceAtLeast(1L)
        val memPercent = ((usedMem * 100.0) / maxMem).toInt().coerceIn(0, 100)
        checks += DiagnosticCheckItem(
            id = "memory_heap",
            category = "Storage & Memory",
            title = "App Memory (Heap)",
            status = when {
                memPercent < 75 -> HealthStatus.PASS
                memPercent < 90 -> HealthStatus.WARN
                else -> HealthStatus.FAIL
            },
            value = "$memPercent% used",
            detail = "${formatBytes(usedMem)} / ${formatBytes(maxMem)} max heap",
            fixHint = if (memPercent >= 75) "Clear cache or restart app to free memory." else null
        )

        // 5. Notifications & Permissions
        val notificationsEnabled = try {
            NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        } catch (_: Exception) {
            false
        }
        val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        checks += DiagnosticCheckItem(
            id = "notifications",
            category = "Permissions & Alerts",
            title = "Update & Workout Alerts",
            status = if (notificationsEnabled && postNotifGranted) HealthStatus.PASS else HealthStatus.WARN,
            value = if (notificationsEnabled && postNotifGranted) "Enabled" else "Blocked",
            detail = if (notificationsEnabled && postNotifGranted) {
                "System notifications allowed for update and workout alerts."
            } else {
                "Notifications are disabled in system settings."
            },
            fixHint = if (!notificationsEnabled || !postNotifGranted) "Enable notifications in App Settings to receive auto-update alerts." else null
        )

        val cameraGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        checks += DiagnosticCheckItem(
            id = "camera_perm",
            category = "Permissions & Alerts",
            title = "Camera Permission",
            status = HealthStatus.PASS,
            value = if (cameraGranted) "Granted" else "On Demand",
            detail = if (cameraGranted) {
                "Ready for instant meal scanning and progress photos."
            } else {
                "Will request permission only when you open the meal scanner."
            }
        )

        val exactAlarmStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = appContext.getSystemService(AlarmManager::class.java)
            am?.canScheduleExactAlarms() ?: false
        } else {
            true
        }
        checks += DiagnosticCheckItem(
            id = "background_alarms",
            category = "Permissions & Alerts",
            title = "Background Scheduler",
            status = HealthStatus.PASS,
            value = if (exactAlarmStatus) "Exact Ready" else "Inexact (Safe)",
            detail = "Periodic 6h update checks and daily reminders use battery-safe alarms."
        )

        // 6. Wear OS Companion
        val watchInfo = checkWearOsNodes(appContext)
        checks += DiagnosticCheckItem(
            id = "wear_os",
            category = "Companion & Sensors",
            title = "Wear OS Watch Link",
            status = if (watchInfo.connectedCount > 0) HealthStatus.PASS else HealthStatus.PASS,
            value = if (watchInfo.connectedCount > 0) "${watchInfo.connectedCount} Connected" else "No Watch Paired",
            detail = watchInfo.detail
        )

        DiagnosticReport(
            checkedAtEpochMs = System.currentTimeMillis(),
            checks = checks,
            cacheBytes = cacheBytes,
            apkSizeBytes = apkSizeBytes,
            signingSha1 = signingSha1
        )
    }

    fun buildShareableReport(report: DiagnosticReport): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val ts = formatter.format(Date(report.checkedAtEpochMs))
        val sb = StringBuilder()
        sb.appendLine("Jimku Polam Health & Diagnostics Report")
        sb.appendLine("Generated: $ts")
        sb.appendLine("Version: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
        sb.appendLine("Overall: ${report.overallStatus.name} (${report.scorePercent}% • ${report.passCount} pass, ${report.warnCount} warn, ${report.failCount} fail)")
        sb.appendLine("APK Size: ${if (report.apkSizeBytes > 0L) formatBytes(report.apkSizeBytes) else "Unknown"}")
        sb.appendLine("SHA-1: ${report.signingSha1}")
        sb.appendLine()
        report.checks.groupBy { it.category }.forEach { (category, items) ->
            sb.appendLine("[$category]")
            items.forEach { item ->
                val badge = when (item.status) {
                    HealthStatus.PASS -> "PASS"
                    HealthStatus.WARN -> "WARN"
                    HealthStatus.FAIL -> "FAIL"
                }
                sb.appendLine("• [$badge] ${item.title}: ${item.value} — ${item.detail}")
                item.fixHint?.let { sb.appendLine("  Tip: $it") }
            }
            sb.appendLine()
        }
        return sb.toString().trim()
    }

    private data class NetworkInfo(
        val connected: Boolean,
        val validated: Boolean,
        val label: String,
        val detail: String
    )

    private fun inspectNetwork(context: Context): NetworkInfo {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java)
                ?: return NetworkInfo(false, false, "Unavailable", "Connectivity service unavailable.")
            val network = cm.activeNetwork
                ?: return NetworkInfo(false, false, "Offline", "No active Wi-Fi or cellular network.")
            val caps = cm.getNetworkCapabilities(network)
                ?: return NetworkInfo(false, false, "Offline", "Network capabilities unavailable.")
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "Connected"
            }
            val label = when {
                validated -> "$transport • Online"
                hasInternet -> "$transport • Limited"
                else -> "No Internet"
            }
            val detail = when {
                validated -> "Verified internet access active via $transport."
                hasInternet -> "Connected to $transport but internet could not be validated."
                else -> "Connected to $transport without internet capability."
            }
            NetworkInfo(hasInternet, validated, label, detail)
        } catch (_: Exception) {
            NetworkInfo(false, false, "Unknown", "Unable to read connectivity status.")
        }
    }

    private data class PingResult(
        val status: HealthStatus,
        val value: String,
        val detail: String,
        val fixHint: String? = null
    )

    private fun pingGitHubReleases(repo: String, hasNetwork: Boolean): PingResult {
        if (!hasNetwork) {
            return PingResult(
                status = HealthStatus.WARN,
                value = "Offline",
                detail = "Skipped live ping while offline.",
                fixHint = "Reconnect to check GitHub Releases."
            )
        }
        val start = System.currentTimeMillis()
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://api.github.com/repos/$repo/releases/latest")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "JimkuPolam/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            val ms = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            when (code) {
                200 -> PingResult(HealthStatus.PASS, "HTTP 200 (${ms}ms)", "Latest release endpoint reachable.")
                404 -> PingResult(
                    HealthStatus.WARN,
                    "No Release (404)",
                    "Repo is reachable but has no published release (or is private).",
                    fixHint = "Publish a release or ensure the repository is public."
                )
                403 -> PingResult(
                    HealthStatus.WARN,
                    "Rate Limited (403)",
                    "GitHub API rate limit reached temporarily.",
                    fixHint = "Wait a few minutes and re-run diagnostics."
                )
                else -> PingResult(
                    HealthStatus.WARN,
                    "HTTP $code",
                    "Unexpected response from GitHub Releases (${ms}ms)."
                )
            }
        } catch (e: Exception) {
            PingResult(
                status = HealthStatus.WARN,
                value = "Unreachable",
                detail = e.javaClass.simpleName,
                fixHint = "Verify network access and repository name."
            )
        } finally {
            conn?.disconnect()
        }
    }

    private data class WearCheckResult(
        val connectedCount: Int,
        val detail: String
    )

    private suspend fun checkWearOsNodes(context: Context): WearCheckResult {
        return try {
            val nodes = withTimeoutOrNull(2500L) {
                Wearable.getNodeClient(context).connectedNodes.await()
            }
            when {
                nodes == null -> WearCheckResult(0, "Watch check timed out; Bluetooth/Wear OS may be idle.")
                nodes.isEmpty() -> WearCheckResult(0, "No Wear OS watch currently connected to this phone.")
                else -> {
                    val names = nodes.joinToString(", ") { it.displayName }
                    WearCheckResult(nodes.size, "Active link: $names")
                }
            }
        } catch (_: Exception) {
            WearCheckResult(0, "Wear OS Data Layer unavailable on this device.")
        }
    }

    private fun readApkSizeBytes(context: Context): Long {
        return try {
            val path = context.applicationInfo.sourceDir ?: return 0L
            File(path).length().coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    private fun readInstallerPackage(context: Context): String {
        return try {
            val pm = context.packageManager
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(context.packageName)
            }
            when (raw) {
                "com.android.vending" -> "Google Play"
                null -> "Direct / Sideload"
                else -> raw
            }
        } catch (_: Exception) {
            "Unknown"
        }
    }

    @Suppress("DEPRECATION")
    private fun readSigningSha1(context: Context): String {
        return try {
            val pm = context.packageManager
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                val info = pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                )
                info.signatures?.firstOrNull()?.toByteArray()
            } ?: return "Unavailable"
            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            digest.joinToString(":") { "%02X".format(it) }
        } catch (_: Exception) {
            "Unavailable"
        }
    }

    private data class StorageInfo(val availableBytes: Long, val totalBytes: Long)

    private fun readInternalStorage(): StorageInfo {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            StorageInfo(stat.availableBytes.coerceAtLeast(0L), stat.totalBytes.coerceAtLeast(0L))
        } catch (_: Exception) {
            StorageInfo(0L, 0L)
        }
    }

    private fun computeDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var sum = 0L
        dir.listFiles()?.forEach { sum += computeDirSize(it) }
        return sum
    }

    fun formatBytes(bytes: Long): String = when {
        bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}
