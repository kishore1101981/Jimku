package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppDiagnostics
import com.example.data.DiagnosticCheckItem
import com.example.data.DiagnosticReport
import com.example.data.HealthStatus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDiagnosticsSheet(
    githubRepo: String = "",
    onOpenAppUpdates: () -> Unit = {},
    onMessage: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var report by remember { mutableStateOf<DiagnosticReport?>(null) }
    var isRunning by remember { mutableStateOf(true) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    fun runChecks() {
        isRunning = true
        statusNotice = null
        scope.launch {
            report = AppDiagnostics.runFullHealthCheck(context, githubRepo)
            isRunning = false
        }
    }

    LaunchedEffect(Unit) {
        runChecks()
    }

    fun copyReport(r: DiagnosticReport) {
        val text = AppDiagnostics.buildShareableReport(r)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Jimku Polam Diagnostics", text))
        val msg = "Diagnostic report copied to clipboard"
        statusNotice = msg
        onMessage(msg)
    }

    fun shareReport(r: DiagnosticReport) {
        val text = AppDiagnostics.buildShareableReport(r)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Jimku Polam Health & Diagnostics")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Share Diagnostics Report"))
        }
    }

    fun openSystemAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IronObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.HealthAndSafety,
                        contentDescription = "App health and diagnostics",
                        tint = NeonVolt,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "APP HEALTH",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Live diagnostics • Zero secrets shared",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Summary Score Card
            val currentReport = report
            if (isRunning && currentReport == null) {
                IronCard(borderColor = SteelCyan.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NeonVolt,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                "Running Live Health Checks...",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                "Verifying Sign-In, Firebase, network, storage, alerts & Wear OS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (currentReport != null) {
                val accent = currentReport.overallStatus.color()
                val label = when (currentReport.overallStatus) {
                    HealthStatus.PASS -> "ALL SYSTEMS HEALTHY"
                    HealthStatus.WARN -> "MINOR ATTENTION NEEDED"
                    HealthStatus.FAIL -> "ISSUES DETECTED"
                }
                val timeStr = remember(currentReport.checkedAtEpochMs) {
                    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(currentReport.checkedAtEpochMs))
                }

                IronCard(borderColor = accent.copy(alpha = 0.65f)) {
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Health Score: ${currentReport.scorePercent}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "Checked $timeStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            progress = { currentReport.scorePercent / 100f },
                            color = accent,
                            trackColor = IronSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HealthCountPill("PASS", currentReport.passCount, NeonVolt, Modifier.weight(1f))
                            HealthCountPill("WARN", currentReport.warnCount, EmberAmber, Modifier.weight(1f))
                            HealthCountPill("FAIL", currentReport.failCount, CoralPulse, Modifier.weight(1f))
                        }
                    }
                }

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { runChecks() },
                        enabled = !isRunning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonVolt,
                            contentColor = OnNeonVolt
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("diagnostics_rerun_btn")
                    ) {
                        if (isRunning) {
                            CircularProgressIndicator(
                                color = OnNeonVolt,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RE-RUN", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = { copyReport(currentReport) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("diagnostics_copy_btn")
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "Copy diagnostic report",
                            tint = SteelCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { shareReport(currentReport) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("diagnostics_share_btn")
                    ) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = "Share diagnostic report",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                statusNotice?.let { notice ->
                    Text(
                        text = notice,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonVolt,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // Quick Repair Shortcuts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val freed = withContext(Dispatchers.IO) { CacheManager.clearAppCache(context) }
                                val msg = if (freed > 0L) "Cleared ${CacheManager.formatBytes(freed)}" else "Cache already clean"
                                statusNotice = msg
                                onMessage(msg)
                                runChecks()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("diagnostics_clear_cache_btn")
                    ) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("CLEAR CACHE", color = CoralPulse, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenAppUpdates()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("diagnostics_open_updates_btn")
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("UPDATE HUB", color = SteelCyan, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                // Grouped Diagnostic Checks
                currentReport.checks.groupBy { it.category }.forEach { (category, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = category.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )
                        IronCard(borderColor = IronOutline) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                items.forEachIndexed { idx, item ->
                                    DiagnosticCheckRow(
                                        item = item,
                                        onOpenSettings = if (item.id == "notifications" && item.status != HealthStatus.PASS) {
                                            { openSystemAppSettings() }
                                        } else null
                                    )
                                    if (idx < items.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(IronSurfaceHigh)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun HealthCountPill(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun DiagnosticCheckRow(
    item: DiagnosticCheckItem,
    onOpenSettings: (() -> Unit)? = null
) {
    val color = item.status.color()
    val icon = when (item.status) {
        HealthStatus.PASS -> Icons.Rounded.CheckCircle
        HealthStatus.WARN -> Icons.Rounded.WarningAmber
        HealthStatus.FAIL -> Icons.Rounded.ErrorOutline
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.status.name,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = item.value,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = item.detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 26.dp)
        )
        item.fixHint?.let { hint ->
            Text(
                text = "Tip: $hint",
                style = MaterialTheme.typography.labelSmall,
                color = EmberAmber,
                modifier = Modifier.padding(start = 26.dp)
            )
        }
        if (onOpenSettings != null) {
            OutlinedButton(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .padding(start = 26.dp, top = 4.dp)
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("OPEN APP SETTINGS", color = NeonVolt, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun HealthStatus.color(): Color = when (this) {
    HealthStatus.PASS -> NeonVolt
    HealthStatus.WARN -> EmberAmber
    HealthStatus.FAIL -> CoralPulse
}
