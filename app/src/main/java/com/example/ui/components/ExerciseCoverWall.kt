package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import kotlin.math.roundToInt

/**
 * Data representing a flowing exercise option card on the full-screen 3D perspective welcome wall.
 */
data class PerspectiveExerciseOption(
    val id: String,
    @DrawableRes val resId: Int,
    val title: String,
    val category: String,
    val prescription: String,
    val tint: Color,
    val colIndex: Int // -1 left, 0 center, +1 right
)

/**
 * Rich, color-varied deck of 18 exercise options (6 staggered rows × 3 columns)
 * flowing continuously downward from the top-center vanishing point.
 */
val OpeningExerciseOptionDeck = listOf(
    // Row 0
    PerspectiveExerciseOption("incline_press", R.drawable.ex_poster_incline_press, "INCLINE PRESS", "CHEST", "4 × 10 • DUMBBELL", Color(0xFFFF6D00), -1),
    PerspectiveExerciseOption("lat_pulldown", R.drawable.ex_poster_lat_pulldown, "LAT PULLDOWN", "BACK", "4 × 12 • CABLE", Color(0xFF1E88E5), 0),
    PerspectiveExerciseOption("walking_lunge", R.drawable.ex_poster_lunge, "POWER LUNGE", "LEGS", "3 × 12 • GLUTES", Color(0xFF2FB872), 1),

    // Row 1
    PerspectiveExerciseOption("bicep_curl", R.drawable.ex_poster_bicep_curl, "BICEP CURL", "ARMS", "3 × 15 • PEAK", Color(0xFFF5A623), -1),
    PerspectiveExerciseOption("barbell_squat", R.drawable.ex_poster_anime_intro, "BARBELL SQUAT", "STRENGTH", "5 × 5 • HEAVY", Color(0xFFE53935), 0),
    PerspectiveExerciseOption("shoulder_press", R.drawable.ex_poster_shoulder_press, "SHOULDER PRESS", "DELTS", "4 × 10 • PRESS", Color(0xFF00ACC1), 1),

    // Row 2
    PerspectiveExerciseOption("deadlift_pr", R.drawable.img_ironcore_hero_1798691487388, "DEADLIFT PR", "POWER", "5 × 3 • BARBELL", Color(0xFF8E24AA), -1),
    PerspectiveExerciseOption("core_flow", R.drawable.img_backdrop_glass_studio_1798837593193, "CORE PLANK", "ABS", "3 × 60s • HOLD", Color(0xFF00897B), 0),
    PerspectiveExerciseOption("chest_armor", R.drawable.ex_poster_incline_press, "BENCH PRESS", "PUSH DAY", "4 × 8 • BARBELL", Color(0xFFFF5252), 1),

    // Row 3
    PerspectiveExerciseOption("pullup_v", R.drawable.ex_poster_lat_pulldown, "WIDE PULL-UPS", "LATS", "4 × MAX • BODY", Color(0xFF3949AB), -1),
    PerspectiveExerciseOption("kettlebell", R.drawable.img_badge_trophy_1798691494448, "HIIT CIRCUIT", "CARDIO", "4 × 40s • BURN", Color(0xFFD81B60), 0),
    PerspectiveExerciseOption("hammer_curl", R.drawable.ex_poster_bicep_curl, "HAMMER CURL", "FOREARMS", "3 × 12 • TEMPO", Color(0xFFFFB300), 1),

    // Row 4
    PerspectiveExerciseOption("romanian_dl", R.drawable.ex_poster_lunge, "ROMANIAN DL", "HAMSTRINGS", "4 × 10 • HINGE", Color(0xFF43A047), -1),
    PerspectiveExerciseOption("arnold_press", R.drawable.ex_poster_shoulder_press, "ARNOLD PRESS", "SHOULDERS", "3 × 12 • ROTATE", Color(0xFF039BE5), 0),
    PerspectiveExerciseOption("box_jumps", R.drawable.ex_poster_anime_intro, "BOX JUMPS", "EXPLOSIVE", "4 × 8 • PLYO", Color(0xFFFB8C00), 1),

    // Row 5
    PerspectiveExerciseOption("cable_fly", R.drawable.ex_poster_incline_press, "CABLE FLYES", "UPPER CHEST", "3 × 15 • STRETCH", Color(0xFFEC407A), -1),
    PerspectiveExerciseOption("dumbbell_row", R.drawable.ex_poster_lat_pulldown, "DUMBBELL ROW", "MID BACK", "4 × 10 • UNILAT", Color(0xFF5E35B1), 0),
    PerspectiveExerciseOption("split_squat", R.drawable.ex_poster_lunge, "SPLIT SQUAT", "QUADS", "3 × 10 • EACH", Color(0xFF00C853), 1)
)

/**
 * Clean bold diagonal fitness-bars emblem rendered in white on both the full-screen orange splash
 * and the rounded-square orange welcome badge — mirroring the sleek diagonal stripe mark motion.
 */
@Composable
fun JimkuDiagonalEmblem(
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barThick = w * 0.145f
        val radius = CornerRadius(barThick / 2f, barThick / 2f)

        rotate(degrees = -42f, pivot = Offset(w / 2f, h / 2f)) {
            val bars = listOf(
                Triple(0.18f, 0.34f, 0.30f),
                Triple(0.36f, 0.20f, 0.62f),
                Triple(0.54f, 0.16f, 0.72f),
                Triple(0.72f, 0.36f, 0.34f)
            )
            bars.forEach { (cxFrac, topFrac, lenFrac) ->
                val left = w * cxFrac - barThick / 2f
                val top = h * topFrac
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, top),
                    size = Size(barThick, h * lenFrac),
                    cornerRadius = radius
                )
            }
        }
    }
}

/**
 * Vibrant orange-to-red rounded-square app badge matching the splash landing slot.
 */
@Composable
fun JimkuOrangeBrandBadge(
    size: Dp = 74.dp,
    cornerRadius: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFF8F00),
                        Color(0xFFFF4D00),
                        Color(0xFFFF1200)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        JimkuDiagonalEmblem(
            modifier = Modifier.size(size * 0.62f),
            color = Color.White
        )
    }
}

/**
 * Pure black edge-to-edge welcome backdrop with a 3D pinhole-projected highway of
 * 18 distinct square exercise option cards continuously cascading downward from a
 * top-center vanishing point, fading seamlessly behind the centered orange badge and CTAs.
 */
@Composable
fun ExerciseCoverWall(
    modifier: Modifier = Modifier,
    isRevealed: Boolean = true,
    scrollingEnabled: Boolean = true,
    onExerciseSelected: ((PerspectiveExerciseOption) -> Unit)? = null
) {
    val revealProgress by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "cover_highway_reveal"
    )

    val infinite = rememberInfiniteTransition(label = "cover_highway_loop")
    val scrollPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "highway_scroll_phase"
    )

    val activePhase = if (scrollingEnabled) scrollPhase else 0.18f
    val deckRows = 6
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("exercise_cover_wall")
    ) {
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val centerX = screenW / 2f

        // Bold square card footprint right behind the orange badge
        val baseCardSizeDp = (maxWidth * 0.34f).coerceIn(110.dp, 152.dp)
        val baseCardSizePx = with(density) { baseCardSizeDp.toPx() }
        val columnSpacingFactor = 1.12f

        // Perspective corridor flows cleanly from top edge down behind the badge (~64% screen height)
        val horizonTopY = -screenH * 0.01f
        val corridorBottomY = screenH * 0.65f
        val corridorSpanY = corridorBottomY - horizonTopY

        // Sharp 3D pinhole projection constants matching the dramatic reference funnel
        val zFar = 5.4f
        val zNear = 0.78f
        val invZFar = 1f / zFar
        val invZRange = (1f / zNear) - invZFar

        val cardsToRender = List(OpeningExerciseOptionDeck.size) { idx ->
            val card = OpeningExerciseOptionDeck[idx]
            val rowIdx = idx / 3
            val rawT = ((rowIdx.toFloat() / deckRows.toFloat()) + activePhase) % 1f
            val z = zFar - (zFar - zNear) * rawT
            val u = ((1f / z) - invZFar) / invZRange // 0.0 at horizon, 1.0 nearest
            Triple(card, rawT, u)
        }.sortedBy { it.third } // painter's algorithm: far horizon first, near cards on top

        cardsToRender.forEach { (card, rawT, u) ->
            val cardScale = (0.18f + 0.94f * u) * (0.55f + 0.45f * revealProgress)
            val xSpreadPx = card.colIndex * baseCardSizePx * columnSpacingFactor * cardScale
            val yTravelPx = horizonTopY + (u * corridorSpanY)

            val fadeInTop = (rawT / 0.10f).coerceIn(0f, 1f)
            val fadeOutBottom = ((1f - rawT) / 0.14f).coerceIn(0f, 1f)
            val tileAlpha = (fadeInTop * fadeOutBottom * revealProgress).coerceIn(0f, 1f)

            val centerOffsetX = (centerX + xSpreadPx - baseCardSizePx / 2f).roundToInt()
            val centerOffsetY = (yTravelPx - baseCardSizePx / 2f).roundToInt()

            if (tileAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(centerOffsetX, centerOffsetY) }
                        .size(baseCardSizeDp)
                        .zIndex(u * 10f)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = tileAlpha
                            cameraDistance = 12f * density.density
                            rotationX = (1f - u) * 26f + 6f
                        }
                        .then(
                            if (onExerciseSelected != null && u > 0.25f) {
                                Modifier.clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { onExerciseSelected(card) }
                            } else {
                                Modifier
                            }
                        )
                        .testTag("cover_card_${card.id}")
                ) {
                    SquareExerciseCoverTile(card = card)
                }
            }
        }

        // Top horizon fade so cards emerge organically out of pitch-black
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.08f to Color.Black.copy(alpha = 0.56f),
                        0.22f to Color.Transparent,
                        0.48f to Color.Transparent,
                        0.60f to Color.Black.copy(alpha = 0.86f),
                        0.68f to Color.Black,
                        1.0f to Color.Black
                    )
                )
        )

        // Subtle side vignette framing the symmetrical perspective corridor
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Black.copy(alpha = 0.62f),
                        0.20f to Color.Transparent,
                        0.80f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.62f)
                    )
                )
        )

        // Warm subtle orange glow right behind the centered orange badge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF5E00).copy(alpha = 0.26f * revealProgress),
                            Color.Transparent
                        ),
                        center = Offset(centerX, screenH * 0.63f),
                        radius = screenW * 0.52f
                    )
                )
        )
    }
}

@Composable
private fun SquareExerciseCoverTile(card: PerspectiveExerciseOption) {
    val contrastFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(1.18f) }
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF141414))
            .border(1.4.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = card.resId),
            contentDescription = "${card.title} - ${card.category}",
            contentScale = ContentScale.Crop,
            colorFilter = contrastFilter,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to card.tint.copy(alpha = 0.28f),
                        0.45f to Color.Black.copy(alpha = 0.14f),
                        1.0f to Color.Black.copy(alpha = 0.92f)
                    )
                )
        )
        // Top-right category tag dot for quick scanning
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(7.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(card.tint.copy(alpha = 0.92f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                text = card.category,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White,
                maxLines = 1
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.2.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.prescription,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 7.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                ),
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive preview card shown when a user taps one of the flowing exercise option cards.
 */
@Composable
fun ExerciseFlowPreviewPill(
    option: PerspectiveExerciseOption,
    ctaLabel: String = "Try this workout",
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xEE161616))
            .border(1.dp, option.tint.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, option.tint.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
        ) {
            Image(
                painter = painterResource(id = option.resId),
                contentDescription = option.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.category,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = option.tint
            )
            Text(
                text = option.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = option.prescription,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFB8B8B8),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(6.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = option.tint,
                contentColor = Color.White
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
                .height(48.dp)
                .padding(vertical = 4.dp)
                .testTag("cover_preview_action_btn")
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(2.dp))
            Text(
                text = ctaLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close exercise preview",
                tint = Color(0xFFB8B8B8),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
