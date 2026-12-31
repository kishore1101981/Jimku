package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.IronCoreRepository
import com.example.data.MealLog
import com.example.ui.components.IronCard
import com.example.ui.components.MacroRings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.viewmodel.MealScanUiState

@Composable
fun MealsScannerScreen(
    meals: List<MealLog>,
    scanState: MealScanUiState,
    onScanBitmap: (Bitmap, String) -> Unit,
    onClearScan: () -> Unit,
    onSaveMeal: (String, Int, Double, Double, Double, Double, Boolean, String) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val context = LocalContext.current
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var extraHint by remember { mutableStateOf("") }
    var showManualDialog by remember { mutableStateOf(false) }

    val todayKey = remember { IronCoreRepository.todayDateKey() }
    val todayMeals = meals.filter { it.dateKey == todayKey }
    val totalCals = todayMeals.sumOf { it.calories }
    val totalP = todayMeals.sumOf { it.proteinG }
    val totalC = todayMeals.sumOf { it.carbsG }
    val totalF = todayMeals.sumOf { it.fatG }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                previewBitmap = bmp
                onScanBitmap(bmp, extraHint)
            } catch (_: Exception) {
                // Ignore decode failure gracefully
            }
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            previewBitmap = bmp
            onScanBitmap(bmp, extraHint)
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
                Column {
                    Text("AI MACRO SCANNER", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Snap or pick a meal photo to log macros automatically", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = { showManualDialog = true },
                    modifier = Modifier.testTag("add_manual_meal_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Manual meal entry", tint = NeonVolt)
                }
            }
        }

        // ---- Daily Macro Summary ----
        item {
            IronCard(borderColor = NeonVolt.copy(alpha = 0.3f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TODAY'S NUTRITION", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                    Text("$totalCals kcal", style = MaterialTheme.typography.displayMedium, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    MacroRings(proteinG = totalP, carbsG = totalC, fatG = totalF)
                }
            }
        }

        // ---- Scanner Action Card ----
        item {
            IronCard(borderColor = SteelCyan.copy(alpha = 0.35f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = extraHint,
                        onValueChange = { extraHint = it },
                        label = { Text("Optional hint (e.g., \"200g grilled salmon\")") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { cameraPreviewLauncher.launch(null) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("camera_scan_meal_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SNAP PHOTO", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pick_meal_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GALLERY", style = MaterialTheme.typography.labelLarge)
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
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = NeonVolt, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Analyzing meal macros with AI vision...", color = NeonVolt, style = MaterialTheme.typography.bodyMedium)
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
                                    TextButton(onClick = onClearScan) { Text("Dismiss") }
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
                                    "${est.calories} kcal  •  P ${est.proteinG.toInt()}g  •  C ${est.carbsG.toInt()}g  •  F ${est.fatG.toInt()}g  •  Fiber ${est.fiberG.toInt()}g",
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
                                                est.items.joinToString(", ")
                                            )
                                            previewBitmap = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("SAVE TO LOG", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                    }
                                    TextButton(onClick = {
                                        onClearScan()
                                        previewBitmap = null
                                    }, modifier = Modifier.height(48.dp)) { Text("Discard") }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- Logged Meals ----
        item {
            Text("LOGGED MEALS (${meals.size})", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }
        if (meals.isEmpty()) {
            item {
                IronCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No meals logged yet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Snap a meal photo above or tap + for manual entry.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(meals, key = { it.id }) { meal ->
                IronCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(meal.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (meal.aiAnalyzed) {
                                    Text("AI", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                                }
                            }
                            Text(meal.mealName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(
                                "${meal.calories} kcal • P ${meal.proteinG.toInt()}g • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmberAmber
                            )
                        }
                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete meal", tint = CoralPulse)
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        ManualMealDialog(
            onDismiss = { showManualDialog = false },
            onSave = { n, cal, p, c, f, fib ->
                onSaveMeal(n, cal, p, c, f, fib, false, "Manual log")
                showManualDialog = false
            }
        )
    }
}

@Composable
private fun ManualMealDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Double, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var cals by remember { mutableStateOf("500") }
    var p by remember { mutableStateOf("35") }
    var c by remember { mutableStateOf("45") }
    var f by remember { mutableStateOf("15") }
    var fib by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Meal Manually") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Meal Name") }, singleLine = true)
                OutlinedTextField(cals, { cals = it }, label = { Text("Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(p, { p = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(c, { c = it }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(f, { f = it }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(fib, { fib = it }, label = { Text("Fiber (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, cals.toIntOrNull() ?: 0, p.toDoubleOrNull() ?: 0.0, c.toDoubleOrNull() ?: 0.0, f.toDoubleOrNull() ?: 0.0, fib.toDoubleOrNull() ?: 0.0)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
