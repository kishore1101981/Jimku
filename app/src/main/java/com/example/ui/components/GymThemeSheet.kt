package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.GlassThemeVariation
import com.example.data.GymIconPackCatalog
import com.example.data.GymIconPackId
import com.example.data.GymIconPackSpec
import com.example.data.GymThemeCatalog
import com.example.data.GymThemeId
import com.example.data.GymThemeSpec
import com.example.data.LocalIconPack
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.LocalGymTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymThemeSheet(
    selectedThemeId: GymThemeId,
    onSelectTheme: (GymThemeId) -> Unit,
    selectedVariation: GlassThemeVariation = GlassThemeVariation.FOLLOW_SYSTEM,
    onSelectVariation: (GlassThemeVariation) -> Unit = {},
    selectedIconPackId: GymIconPackId = LocalIconPack.current,
    onSelectIconPack: (GymIconPackId) -> Unit = {},
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    val activeTheme = LocalGymTheme.current
    val activePackSpec = GymIconPackCatalog.findById(selectedIconPackId)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = activeTheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LiquidGlassSquircleIcon(
                        icon = Icons.Rounded.Palette,
                        contentDescription = "Themes and Icon Packs",
                        size = 44.dp,
                        iconSize = 22.dp,
                        cornerRadius = 14.dp,
                        tint = Color.White,
                        accentWash = activeTheme.primary,
                        iconPackOverride = selectedIconPackId
                    )
                    Column {
                        Text(
                            text = if (activeTab == 0) "Glass Themes" else "Glass Icon Packs",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeTab == 0) "ColorOS 17 glass presets & variations"
                            else "Choose Liquid Frost or ColorOS glass styles",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                GlassPillTag(
                    text = if (activeTab == 0) activeTheme.name else activePackSpec.name,
                    containerColor = activeTheme.primary,
                    contentColor = activeTheme.onPrimary
                )
            }

            TabRow(
                selectedTabIndex = activeTab,
                containerColor = activeTheme.surfaceContainer,
                contentColor = activeTheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Themes (${GymThemeCatalog.themes.size})", maxLines = 1) },
                    modifier = Modifier.testTag("sheet_tab_themes")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Icon Packs (${GymIconPackCatalog.packs.size})", maxLines = 1) },
                    modifier = Modifier.testTag("sheet_tab_icon_packs")
                )
            }

            if (activeTab == 0) {
                // Theme Variations (Follow System, Dark, White, OLED Black, Pitch Black)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Theme Variation",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassThemeVariation.entries.forEach { variation ->
                            val isSelected = variation == selectedVariation
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) activeTheme.primary.copy(alpha = 0.26f)
                                        else activeTheme.surfaceContainer.copy(alpha = 0.8f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) activeTheme.primary else FrostedBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectVariation(variation) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = variation.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                GymThemeCatalog.themes.forEach { spec ->
                    GymThemeOptionRow(
                        spec = spec,
                        selected = spec.id == selectedThemeId,
                        onClick = { onSelectTheme(spec.id) }
                    )
                }
            } else {
                GymIconPackCatalog.packs.forEach { pack ->
                    IconPackOptionRow(
                        spec = pack,
                        selected = pack.id == selectedIconPackId,
                        onClick = { onSelectIconPack(pack.id) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun IconPackOptionRow(
    spec: GymIconPackSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTheme = LocalGymTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) activeTheme.primary.copy(alpha = 0.16f)
                else activeTheme.surfaceContainer.copy(alpha = 0.80f)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) activeTheme.primary else FrostedBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("icon_pack_option_${spec.id.wireName}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    GlassPillTag(
                        text = spec.badgeLabel,
                        containerColor = activeTheme.primary.copy(alpha = 0.22f),
                        contentColor = activeTheme.primary
                    )
                }
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "${spec.name} selected",
                    tint = activeTheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassSquircleIcon(
                icon = Icons.Rounded.FitnessCenter,
                contentDescription = "Train icon preview",
                size = 46.dp,
                iconSize = 22.dp,
                accentWash = activeTheme.primary,
                iconPackOverride = spec.id,
                activeHighlight = true
            )
            LiquidGlassSquircleIcon(
                icon = Icons.Rounded.CameraAlt,
                contentDescription = "Macros icon preview",
                size = 46.dp,
                iconSize = 22.dp,
                accentWash = activeTheme.secondary,
                iconPackOverride = spec.id
            )
            LiquidGlassSquircleIcon(
                icon = Icons.Rounded.Groups,
                contentDescription = "Social icon preview",
                size = 46.dp,
                iconSize = 22.dp,
                accentWash = activeTheme.tertiary,
                badgeCount = 3,
                iconPackOverride = spec.id
            )
            LiquidGlassSquircleIcon(
                icon = Icons.Rounded.Widgets,
                contentDescription = "Widgets icon preview",
                size = 46.dp,
                iconSize = 22.dp,
                accentWash = activeTheme.primary,
                iconPackOverride = spec.id
            )
        }
    }
}

@Composable
fun GymThemeOptionRow(
    spec: GymThemeSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) painterResource(spec.pausedBackdropResId) else null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(
                        listOf(
                            spec.primary.copy(alpha = 0.22f),
                            spec.surfaceContainer.copy(alpha = 0.90f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            spec.surfaceContainer.copy(alpha = 0.72f),
                            spec.surface.copy(alpha = 0.80f)
                        )
                    )
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) spec.primary else FrostedBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("gym_theme_option_${spec.id.wireName}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(15.dp))
                .border(1.5.dp, spec.primary.copy(alpha = 0.76f), RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.BottomCenter
        ) {
            AsyncImage(
                model = spec.pausedBackdropResId,
                contentDescription = "${spec.name} studio preview",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to spec.backdropTopTint.copy(alpha = 0.36f),
                            1.0f to spec.background.copy(alpha = 0.72f)
                        )
                    )
            )
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(spec.primary)
                        .border(0.8.dp, Color.White, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(spec.secondary)
                        .border(0.8.dp, Color.White, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(spec.tertiary)
                        .border(0.8.dp, Color.White, CircleShape)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = spec.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                GlassPillTag(
                    text = spec.badgeLabel,
                    containerColor = spec.primary.copy(alpha = 0.22f),
                    contentColor = spec.primary
                )
            }
            Text(
                text = spec.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "${spec.name} selected",
                tint = spec.primary,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Spacer(Modifier.width(22.dp))
        }
    }
}
