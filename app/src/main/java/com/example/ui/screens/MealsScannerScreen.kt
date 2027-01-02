package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.IronCoreRepository
import com.example.data.MealLog
import com.example.data.NutritionPrefs
import com.example.data.NutritionSettings
import com.example.ui.components.DailyIntakeSummaryCard
import com.example.ui.components.GlassPillTag
import com.example.ui.components.IronCard
import com.example.ui.components.MealEntryDialog
import com.example.ui.components.NutritionGoalsDialog
import com.example.ui.components.NutritionTrendsCard
import com.example.ui.components.formatFriendlyDateLabel
import com.example.ui.components.shiftDateKey
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.SteelCyan
import com.example.ui.viewmodel.MealScanUiState
import kotlinx.coroutines.launch

@Composable
fun MealsScannerScreen(
    meals: List<MealLog>,
    scanState: MealScanUiState,
    onScanBitmap: (Bitmap, String, Boolean, String) -> Unit,
    onClearScan: () -> Unit,
    onSaveMeal: (String, Int, Double, Double, Double, Double, Boolean, String, String) -> Unit,
    onUpdateMeal: (String, String, Int, Double, Double, Double, Double, String) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsFlow = remember(context) { NutritionPrefs.observe(context) }
    val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = NutritionSettings())

    val todayKey = remember { IronCoreRepository.todayDateKey() }
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var selectedRangeDays by remember { mutableIntStateOf(7) }
    var showAllHistory by remember { mutableStateOf(false) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var extraHint by remember { mutableStateOf("") }
    var showManualDialog by remember { mutableStateOf(false) }
    var editingMeal by remember { mutableStateOf<MealLog?>(null) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var pendingPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }

    val dayMeals = remember(meals, selectedDateKey) {
        meals.filter { it.dateKey == selectedDateKey }
    }
    val displayedMeals = remember(meals, dayMeals, showAllHistory) {
        if (showAllHistory) meals else dayMeals
    }
    val selectedDateLabel = formatFriendlyDateLabel(selectedDateKey, todayKey)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            cameraError = null
            val bmp = decodeMealBitmapSafely(context, uri)
            if (bmp != null) {
                previewBitmap = bmp
                onScanBitmap(bmp, extraHint, settings.autoLogEnabled, selectedDateKey)
            } else {
                cameraError = "Could not load that image. Please try another photo."
            }
        }
    }

    val cameraPreviewFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            cameraError = null
            previewBitmap = bmp
            onScanBitmap(bmp, extraHint, settings.autoLogEnabled, selectedDateKey)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved: Boolean ->
        val path = pendingPhotoPath
        pendingPhotoPath = null
        if (saved && !path.isNullOrBlank()) {
            val file = File(path)
            val uri = Uri.fromFile(file)
            val bmp = decodeMealBitmapSafely(context, uri)
            file.delete()
            if (bmp != null) {
                cameraError = null
                previewBitmap = bmp
                onScanBitmap(bmp, extraHint, settings.autoLogEnabled, selectedDateKey)
            } else {
                cameraError = "Captured photo could not be read. Please try again."
            }
        } else if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    fun launchCameraSafely() {
        cameraError = null
        try {
            val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
            val photoFile = File(dir, "meal_${System.currentTimeMillis()}.jpg")
            pendingPhotoPath = photoFile.absolutePath
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            takePictureLauncher.launch(contentUri)
        } catch (e: ActivityNotFoundException) {
            pendingPhotoPath = null
            cameraError = "No camera app found on this device. Use Gallery instead."
        } catch (e: SecurityException) {
            pendingPhotoPath = null
            cameraError = "Camera permission is required to snap meal photos."
        } catch (_: Exception) {
            pendingPhotoPath = null
            try {
                cameraPreviewFallbackLauncher.launch(null)
            } catch (_: Exception) {
                cameraError = "Could not open camera on this device. Use Gallery instead."
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            launchCameraSafely()
        } else {
            cameraError = "Camera permission denied. Allow camera access in Settings or pick a photo from Gallery."
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nutrition & Macros", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(
                        "Snap meals to auto-log macros & track trends",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showGoalsDialog = true },
                        modifier = Modifier.testTag("open_nutrition_goals_btn")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Nutrition goals", tint = SteelCyan)
                    }
                    IconButton(
                        onClick = { showManualDialog = true },
                        modifier = Modifier.testTag("add_manual_meal_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Manual meal entry", tint = Color.White)
                    }
                }
            }
        }

        // ---- Scanner Action Card ----
        item {
            IronCard(containerColor = Color(0x3625303A)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = extraHint,
                        onValueChange = { extraHint = it },
                        label = { Text("Optional hint (e.g., \"200g grilled salmon\")") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("meal_hint_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasCam = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) {
                                    launchCameraSafely()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("camera_scan_meal_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Snap Photo", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FrostedBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_meal_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-log scanned meals",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.White
                            )
                            Text(
                                text = if (settings.autoLogEnabled) {
                                    "Logs directly to $selectedDateLabel after analysis"
                                } else {
                                    "Review detected macros before saving"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.autoLogEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { NutritionPrefs.setAutoLogEnabled(context, enabled) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GlassEmerald,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("auto_log_toggle")
                        )
                    }

                    cameraError?.let { msg ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralPulse.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("meal_camera_error_banner")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg,
                                    color = CoralPulse,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { cameraError = null },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Dismiss", color = Color.White) }
                            }
                        }
                    }

                    previewBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected meal photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, NeonVolt.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        )
                    }

                    when (scanState) {
                        is MealScanUiState.Idle -> Unit
                        is MealScanUiState.Scanning -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = NeonVolt, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Analyzing meal macros with AI vision...", color = NeonVolt, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        is MealScanUiState.AutoLogged -> {
                            val est = scanState.estimate
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassEmerald.copy(alpha = 0.16f))
                                    .border(1.dp, GlassEmerald.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GlassEmerald, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Logged: ${est.mealName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                }
                                Text(
                                    "${est.calories} kcal • P ${est.proteinG.toInt()}g • C ${est.carbsG.toInt()}g • F ${est.fatG.toInt()}g • Fiber ${est.fiberG.toInt()}g",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassPearl
                                )
                                if (est.items.isNotEmpty()) {
                                    Text(est.items.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                                }
                                Text(est.confidenceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val loggedMeal = scanState.mealId?.let { id -> meals.firstOrNull { it.id == id } }
                                    if (loggedMeal != null) {
                                        TextButton(
                                            onClick = { editingMeal = loggedMeal },
                                            modifier = Modifier.height(48.dp).testTag("edit_auto_logged_btn")
                                        ) { Text("Edit", color = SteelCyan) }
                                    }
                                    if (scanState.mealId != null) {
                                        TextButton(
                                            onClick = {
                                                onDeleteMeal(scanState.mealId)
                                                previewBitmap = null
                                            },
                                            modifier = Modifier.height(48.dp).testTag("undo_auto_logged_btn")
                                        ) { Text("Undo", color = CoralPulse) }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    TextButton(
                                        onClick = {
                                            onClearScan()
                                            previewBitmap = null
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("Done", color = Color.White) }
                                }
                            }
                        }
                        is MealScanUiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CoralPulse.copy(alpha = 0.14f))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Analysis failed: ${scanState.message}", color = CoralPulse, style = MaterialTheme.typography.bodyMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        previewBitmap?.let { bmp ->
                                            TextButton(
                                                onClick = { onScanBitmap(bmp, extraHint, settings.autoLogEnabled, selectedDateKey) },
                                                modifier = Modifier.height(48.dp).testTag("retry_meal_scan_btn")
                                            ) { Text("Retry", color = Color.White) }
                                        }
                                        TextButton(
                                            onClick = onClearScan,
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Dismiss") }
                                    }
                                }
                            }
                        }
                        is MealScanUiState.Success -> {
                            val est = scanState.estimate
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NeonVolt.copy(alpha = 0.08f))
                                    .border(1.dp, NeonVolt.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(est.mealName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                }
                                Text(
                                    "${est.calories} kcal • P ${est.proteinG.toInt()}g • C ${est.carbsG.toInt()}g • F ${est.fatG.toInt()}g • Fiber ${est.fiberG.toInt()}g",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonVolt
                                )
                                if (est.items.isNotEmpty()) {
                                    Text(est.items.joinToString(" • "), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                                Text(est.confidenceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            onSaveMeal(
                                                est.mealName,
                                                est.calories,
                                                est.proteinG,
                                                est.carbsG,
                                                est.fatG,
                                                est.fiberG,
                                                true,
                                                est.items.joinToString(", "),
                                                selectedDateKey
                                            )
                                            previewBitmap = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(48.dp).testTag("save_scanned_meal_btn")
                                    ) {
                                        Text("Save to $selectedDateLabel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                    }
                                    TextButton(
                                        onClick = {
                                            onClearScan()
                                            previewBitmap = null
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("Discard") }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- Daily Macro Summary (Date-aware) ----
        item {
            DailyIntakeSummaryCard(
                selectedDateKey = selectedDateKey,
                todayKey = todayKey,
                dayMeals = dayMeals,
                settings = settings,
                onPreviousDay = { selectedDateKey = shiftDateKey(selectedDateKey, -1) },
                onNextDay = {
                    val next = shiftDateKey(selectedDateKey, 1)
                    if (next <= todayKey) selectedDateKey = next
                },
                onResetToToday = { selectedDateKey = todayKey },
                onEditGoals = { showGoalsDialog = true }
            )
        }

        // ---- Intake Over Time Chart ----
        item {
            NutritionTrendsCard(
                meals = meals,
                todayKey = todayKey,
                selectedDateKey = selectedDateKey,
                selectedRangeDays = selectedRangeDays,
                calorieGoal = settings.dailyCalorieGoal,
                onSelectRange = { selectedRangeDays = it },
                onSelectDate = {
                    selectedDateKey = it
                    showAllHistory = false
                }
            )
        }

        // ---- Logged Meals Section ----
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showAllHistory) "All Meals (${meals.size})" else "$selectedDateLabel (${dayMeals.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChipPill(
                        label = selectedDateLabel,
                        selected = !showAllHistory,
                        onClick = { showAllHistory = false },
                        testTag = "meals_filter_day"
                    )
                    FilterChipPill(
                        label = "All",
                        selected = showAllHistory,
                        onClick = { showAllHistory = true },
                        testTag = "meals_filter_all"
                    )
                }
            }
        }

        if (displayedMeals.isEmpty()) {
            item {
                IronCard(containerColor = Color(0x3225303A)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (showAllHistory) "No meals logged yet" else "No meals on $selectedDateLabel",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Snap a meal photo above or tap + for manual entry.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(displayedMeals, key = { it.id }) { meal ->
                IronCard(
                    modifier = Modifier.clickable { editingMeal = meal },
                    containerColor = Color(0x3625303A)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (meal.aiAnalyzed) {
                                    GlassPillTag("AI", GlassEmerald, Color.White)
                                }
                                GlassPillTag("${meal.calories} kcal", GlassPearl, OnGlassPearl)
                                GlassPillTag("P ${meal.proteinG.toInt()}g", GlassBlue, Color.White)
                            }
                            Text(meal.mealName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(
                                "${formatFriendlyDateLabel(meal.dateKey, todayKey)} • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g • Fiber ${meal.fiberG.toInt()}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (meal.notes.isNotBlank()) {
                                Text(
                                    text = meal.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 2
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteMeal(meal.id) },
                            modifier = Modifier.testTag("delete_meal_${meal.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete meal", tint = CoralPulse)
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        MealEntryDialog(
            targetDateLabel = selectedDateLabel,
            onDismiss = { showManualDialog = false },
            onSave = { n, cal, p, c, f, fib, note ->
                onSaveMeal(n, cal, p, c, f, fib, false, note.ifBlank { "Manual log" }, selectedDateKey)
                showManualDialog = false
            }
        )
    }

    editingMeal?.let { meal ->
        MealEntryDialog(
            initialMeal = meal,
            targetDateLabel = formatFriendlyDateLabel(meal.dateKey, todayKey),
            onDismiss = { editingMeal = null },
            onSave = { n, cal, p, c, f, fib, note ->
                onUpdateMeal(meal.id, n, cal, p, c, f, fib, note)
                editingMeal = null
            }
        )
    }

    if (showGoalsDialog) {
        NutritionGoalsDialog(
            current = settings,
            onDismiss = { showGoalsDialog = false },
            onSave = { cal, p, c, f, fib ->
                scope.launch { NutritionPrefs.updateGoals(context, cal, p, c, f, fib) }
                showGoalsDialog = false
            }
        )
    }
}

private fun decodeMealBitmapSafely(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
                val w = info.size.width
                val h = info.size.height
                val largest = maxOf(w, h)
                if (largest > maxDim && maxDim > 0) {
                    val sample = (largest / maxDim).coerceAtLeast(1)
                    decoder.setTargetSampleSize(sample)
                }
            }
        } else {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sample = 1
            val largest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            while (largest / sample > maxDim * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassBlue else Color.White.copy(alpha = 0.1f))
            .border(1.dp, if (selected) Color.White.copy(alpha = 0.35f) else FrostedBorder.copy(alpha = 0.25f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            color = Color.White
        )
    }
}
