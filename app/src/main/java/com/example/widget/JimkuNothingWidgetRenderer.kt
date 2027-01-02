package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.NothingWidgetSnapshot
import com.example.data.NothingWidgetThemeStyle
import java.util.Locale

/**
 * Renders pixel-accurate Nothing OS inspired home screen widgets (4x2 Hub & 2x2 Quick Workout)
 * with dot-matrix digits, MON-SUN 3-dot weekly workout columns, dotted pedometer step bar,
 * Signal Red circular HR badge, group challenge segmented dots, and Start/Resume pill button.
 */
object JimkuNothingWidgetRenderer {

    private const val NOTHING_RED = 0xFFD71920.toInt()
    private const val NOTHING_DARK_BG = 0xFF141517.toInt()
    private const val NOTHING_DARK_CARD = 0xFF1C1E22.toInt()
    private const val NOTHING_DARK_BORDER = 0xFF2E3136.toInt()
    private const val NOTHING_LIGHT_BG = 0xFFF4F4F6.toInt()
    private const val NOTHING_LIGHT_CARD = 0xFFE8E9EC.toInt()
    private const val NOTHING_LIGHT_BORDER = 0xFFD0D3D8.toInt()
    private const val GLASS_TOP_BG = 0xE6253042.toInt()
    private const val GLASS_BOT_BG = 0xE6141A24.toInt()
    private const val GLASS_CARD_BG = 0x38FFFFFF

    private data class Palette(
        val bg: Int,
        val bgBottom: Int,
        val cardBg: Int,
        val border: Int,
        val primaryText: Int,
        val secondaryText: Int,
        val inactiveDot: Int,
        val accentRed: Int
    )

    private fun paletteFor(style: NothingWidgetThemeStyle): Palette = when (style) {
        NothingWidgetThemeStyle.NOTHING_OBSIDIAN -> Palette(
            bg = NOTHING_DARK_BG,
            bgBottom = NOTHING_DARK_BG,
            cardBg = NOTHING_DARK_CARD,
            border = NOTHING_DARK_BORDER,
            primaryText = Color.WHITE,
            secondaryText = 0xFF9EA2AA.toInt(),
            inactiveDot = 0xFF33363C.toInt(),
            accentRed = NOTHING_RED
        )
        NothingWidgetThemeStyle.NOTHING_CERAMIC -> Palette(
            bg = NOTHING_LIGHT_BG,
            bgBottom = NOTHING_LIGHT_BG,
            cardBg = NOTHING_LIGHT_CARD,
            border = NOTHING_LIGHT_BORDER,
            primaryText = 0xFF121316.toInt(),
            secondaryText = 0xFF60656E.toInt(),
            inactiveDot = 0xFFC8CCD2.toInt(),
            accentRed = NOTHING_RED
        )
        NothingWidgetThemeStyle.COLOR_OS_GLASS -> Palette(
            bg = GLASS_TOP_BG,
            bgBottom = GLASS_BOT_BG,
            cardBg = GLASS_CARD_BG,
            border = 0x66FFFFFF,
            primaryText = Color.WHITE,
            secondaryText = 0xCCDFE6F0.toInt(),
            inactiveDot = 0x4DFFFFFF,
            accentRed = NOTHING_RED
        )
    }

    fun renderDashboardWidget(snapshot: NothingWidgetSnapshot): Bitmap {
        val w = 960
        val h = 440
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val pal = paletteFor(snapshot.style)

        // Outer Nothing OS rounded shell
        val bgRect = RectF(6f, 6f, w - 6f, h - 6f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (pal.bg != pal.bgBottom) {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), pal.bg, pal.bgBottom, Shader.TileMode.CLAMP)
            } else {
                color = pal.bg
            }
        }
        canvas.drawRoundRect(bgRect, 54f, 54f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = pal.border
        }
        canvas.drawRoundRect(bgRect, 54f, 54f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.primaryText
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.secondaryText
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            letterSpacing = 0.05f
        }
        val redFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.accentRed }

        // ---- Row 1: Top Header Strip (Brand Dot-Glyph + Daily Summary + Circular HR Badge + Steps) ----
        canvas.drawCircle(46f, 48f, 8f, redFill)
        canvas.drawText("JIMKU", 64f, 56f, titlePaint)

        val dailySummary = if (snapshot.dailyWorkoutsCount > 0) {
            "TODAY ${snapshot.dailyWorkoutsCount} • ${snapshot.dailySetsCount} SETS"
        } else {
            "DAILY READY • ${snapshot.dailySetsCount} SETS"
        }
        canvas.drawText(dailySummary, 194f, 55f, labelPaint)

        if (snapshot.showSensors) {
            // Circular Nothing Signal Red HR Badge on Top-Right
            val hrCircleR = 26f
            val hrCenterX = w - 216f
            val hrCenterY = 48f
            canvas.drawCircle(hrCenterX, hrCenterY, hrCircleR, redFill)
            val hrTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 20f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val hrVal = if (snapshot.heartRateBpm > 0L) "${snapshot.heartRateBpm}" else "--"
            canvas.drawText(hrVal, hrCenterX, hrCenterY + 2f, hrTextPaint)
            hrTextPaint.textSize = 11f
            canvas.drawText("BPM", hrCenterX, hrCenterY + 15f, hrTextPaint)

            // Steps Pill on Top-Right
            val stepsPill = RectF(w - 178f, 22f, w - 28f, 74f)
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.cardBg }
            canvas.drawRoundRect(stepsPill, 26f, 26f, pillPaint)
            val stepsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.primaryText
                textSize = 19f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val stepsLabel = formatStepsShort(snapshot.stepsToday)
            canvas.drawText("$stepsLabel STP", stepsPill.centerX(), stepsPill.centerY() + 7f, stepsPaint)
        }

        // ---- Row 2 Left: Weekly Workout 3-Dot Columns (MON - SUN) ----
        val weeklyBox = RectF(26f, 92f, 520f, 302f)
        val subCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.cardBg }
        canvas.drawRoundRect(weeklyBox, 36f, 36f, subCardPaint)

        canvas.drawText("WEEKLY WORKOUT", weeklyBox.left + 22f, weeklyBox.top + 32f, labelPaint)
        val wkValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.primaryText
            textSize = 22f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val volText = "${snapshot.weeklyWorkoutsCount}D • ${snapshot.weeklyVolumeKg} KG"
        canvas.drawText(volText, weeklyBox.right - 22f, weeklyBox.top + 32f, wkValPaint)

        // Draw 7 columns of 3 horizontal/vertical dots inspired by Nothing OS chart screenshot
        val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        val colStartX = weeklyBox.left + 52f
        val colSpan = (weeklyBox.width() - 104f) / 6f
        val bottomY = weeklyBox.bottom - 44f
        val levelGap = 32f
        val dayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        days.forEachIndexed { idx, day ->
            val cx = colStartX + idx * colSpan
            val level = snapshot.weeklyDayDots.getOrElse(idx) { 0 }.coerceIn(0, 3)
            val isToday = idx == snapshot.todayDayIndex

            // Draw a trio of mini dots at the earned level (just like the Nothing OS dot chart)
            for (tier in 1..3) {
                val y = bottomY - (tier - 1) * levelGap
                val active = tier <= level || (isToday && tier == 1)
                val dotColor = when {
                    isToday && active -> pal.accentRed
                    active -> pal.primaryText
                    else -> pal.inactiveDot
                }
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
                // Each bar tier is a crisp 3-dot micro-cluster
                canvas.drawCircle(cx - 10f, y, 4.5f, dotPaint)
                canvas.drawCircle(cx, y, 4.5f, dotPaint)
                canvas.drawCircle(cx + 10f, y, 4.5f, dotPaint)
            }

            dayTextPaint.color = if (isToday) pal.primaryText else pal.secondaryText
            canvas.drawText(day, cx, weeklyBox.bottom - 14f, dayTextPaint)
        }

        // ---- Row 2 Right: Group Challenge + Steps Dotted Progress ----
        val chalBox = RectF(536f, 92f, w - 26f, 224f)
        canvas.drawRoundRect(chalBox, 32f, 32f, subCardPaint)
        canvas.drawText("GROUP CHALLENGE", chalBox.left + 20f, chalBox.top + 30f, labelPaint)

        val chalTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.primaryText
            textSize = 23f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val clippedTitle = clipText(snapshot.challengeTitle, 19)
        canvas.drawText(clippedTitle, chalBox.left + 20f, chalBox.top + 62f, chalTitlePaint)

        val done = snapshot.challengeDoneCount.coerceAtLeast(0)
        val total = snapshot.challengeTotalCount.coerceAtLeast(1)
        val chalPct = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        drawSegmentedDotBar(
            canvas = canvas,
            left = chalBox.left + 20f,
            top = chalBox.top + 78f,
            width = chalBox.width() - 40f,
            segments = 14,
            progress = chalPct,
            activeColor = pal.accentRed,
            inactiveColor = pal.inactiveDot
        )
        val chalMeta = if (snapshot.challengeTotalCount > 0) {
            "$done/${snapshot.challengeTotalCount} TASKS • ${snapshot.challengeDaysLeft}D LEFT"
        } else {
            "${snapshot.challengeDaysLeft}D • TAP TO JOIN"
        }
        canvas.drawText(chalMeta, chalBox.left + 20f, chalBox.bottom - 14f, labelPaint)

        // Dotted Pedometer Progress Strip between Challenge and Bottom Bar
        val stepTrackBox = RectF(536f, 236f, w - 26f, 302f)
        canvas.drawRoundRect(stepTrackBox, 28f, 28f, subCardPaint)
        val stepPct = (snapshot.stepsToday.toFloat() / snapshot.stepGoal.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        canvas.drawText(
            "STEPS ${formatStepsShort(snapshot.stepsToday)}/${formatStepsShort(snapshot.stepGoal)}",
            stepTrackBox.left + 18f,
            stepTrackBox.top + 25f,
            labelPaint
        )
        drawSegmentedDotBar(
            canvas = canvas,
            left = stepTrackBox.left + 18f,
            top = stepTrackBox.top + 38f,
            width = stepTrackBox.width() - 36f,
            segments = 16,
            progress = stepPct,
            activeColor = pal.primaryText,
            inactiveColor = pal.inactiveDot
        )

        // ---- Row 3: Bottom Active / Quick Workout Bar + Signal Red START Pill ----
        val bottomBox = RectF(26f, 318f, w - 26f, h - 22f)
        canvas.drawRoundRect(bottomBox, 36f, 36f, subCardPaint)

        // Dot-matrix indicator glyph on left of workout bar
        drawDotMatrixNumber(
            canvas = canvas,
            text = if (snapshot.isWorkoutActive) {
                String.format(Locale.US, "%02d", snapshot.currentWorkoutDoneSets.coerceAtMost(99))
            } else {
                String.format(Locale.US, "%02d", snapshot.dailyWorkoutsCount.coerceAtMost(99))
            },
            startX = bottomBox.left + 24f,
            startY = bottomBox.top + 22f,
            dotRadius = 3.2f,
            spacing = 8.5f,
            color = if (snapshot.isWorkoutActive) pal.accentRed else pal.primaryText
        )

        val workoutHeading = if (snapshot.isWorkoutActive) "ACTIVE WORKOUT" else "QUICK WORKOUT"
        canvas.drawText(workoutHeading, bottomBox.left + 126f, bottomBox.top + 34f, labelPaint)
        val workoutTitle = clipText(
            if (snapshot.isWorkoutActive) {
                "${snapshot.currentWorkoutTitle} (${snapshot.currentWorkoutDoneSets}/${snapshot.currentWorkoutTotalSets})"
            } else {
                snapshot.currentWorkoutTitle
            },
            26
        )
        val wNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.primaryText
            textSize = 25f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(workoutTitle, bottomBox.left + 126f, bottomBox.top + 70f, wNamePaint)

        // Signal Red START / RESUME capsule button aligned with @id/widget_start_workout_tap
        val btnRect = RectF(bottomBox.right - 228f, bottomBox.top + 14f, bottomBox.right - 14f, bottomBox.bottom - 14f)
        canvas.drawRoundRect(btnRect, 36f, 36f, redFill)
        val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val ctaLabel = if (snapshot.isWorkoutActive) "▶ RESUME" else "▶ START"
        canvas.drawText(ctaLabel, btnRect.centerX(), btnRect.centerY() + 8f, btnPaint)

        return bitmap
    }

    fun renderCompactWidget(snapshot: NothingWidgetSnapshot): Bitmap {
        val size = 480
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val pal = paletteFor(snapshot.style)

        val bgRect = RectF(6f, 6f, size - 6f, size - 6f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (pal.bg != pal.bgBottom) {
                shader = LinearGradient(0f, 0f, size.toFloat(), size.toFloat(), pal.bg, pal.bgBottom, Shader.TileMode.CLAMP)
            } else {
                color = pal.bg
            }
        }
        canvas.drawRoundRect(bgRect, 58f, 58f, bgPaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = pal.border
        }
        canvas.drawRoundRect(bgRect, 58f, 58f, borderPaint)

        val redFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.accentRed }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.secondaryText
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val primaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.primaryText
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        // Top Left: Dot-matrix daily sets / workout number
        val heroNum = String.format(Locale.US, "%02d", snapshot.dailySetsCount.coerceAtMost(99))
        drawDotMatrixNumber(
            canvas = canvas,
            text = heroNum,
            startX = 32f,
            startY = 34f,
            dotRadius = 4.6f,
            spacing = 12.2f,
            color = pal.primaryText
        )
        canvas.drawText("SETS TODAY", 32f, 146f, labelPaint)

        // Top Right: Circular Signal Red HR Badge
        val hrCx = size - 80f
        val hrCy = 78f
        canvas.drawCircle(hrCx, hrCy, 44f, redFill)
        val hrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(if (snapshot.heartRateBpm > 0L) "${snapshot.heartRateBpm}" else "--", hrCx, hrCy + 4f, hrPaint)
        hrPaint.textSize = 14f
        canvas.drawText("BPM", hrCx, hrCy + 24f, hrPaint)

        // Middle Card: MON-SUN Mini Dot Strip + Steps + Challenge Dots
        val midBox = RectF(26f, 168f, size - 26f, 344f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.cardBg }
        canvas.drawRoundRect(midBox, 32f, 32f, cardPaint)

        val stepsStr = "${formatStepsShort(snapshot.stepsToday)} STEPS"
        canvas.drawText(stepsStr, midBox.left + 20f, midBox.top + 34f, labelPaint)

        // 7-day dots along top-right of middle card
        val dotGap = 24f
        val startDotX = midBox.right - 26f - 6f * dotGap
        for (idx in 0..6) {
            val active = (snapshot.weeklyDayDots.getOrElse(idx) { 0 } > 0) || idx == snapshot.todayDayIndex
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    idx == snapshot.todayDayIndex -> pal.accentRed
                    active -> pal.primaryText
                    else -> pal.inactiveDot
                }
            }
            canvas.drawCircle(startDotX + idx * dotGap, midBox.top + 27f, 6.5f, p)
        }

        // Challenge & Workout Name
        canvas.drawText(clipText(snapshot.currentWorkoutTitle, 20), midBox.left + 20f, midBox.top + 86f, primaryPaint)
        val chalRatio = if (snapshot.challengeTotalCount > 0) {
            "${snapshot.challengeDoneCount}/${snapshot.challengeTotalCount} • ${clipText(snapshot.challengeTitle, 14)}"
        } else {
            "${snapshot.weeklyWorkoutsCount} WORKOUTS THIS WK"
        }
        canvas.drawText(chalRatio, midBox.left + 20f, midBox.top + 124f, labelPaint)
        drawSegmentedDotBar(
            canvas = canvas,
            left = midBox.left + 20f,
            top = midBox.bottom - 28f,
            width = midBox.width() - 40f,
            segments = 12,
            progress = if (snapshot.challengeTotalCount > 0) {
                (snapshot.challengeDoneCount.toFloat() / snapshot.challengeTotalCount.toFloat()).coerceIn(0f, 1f)
            } else {
                (snapshot.weeklyWorkoutsCount.toFloat() / 5f).coerceIn(0f, 1f)
            },
            activeColor = pal.accentRed,
            inactiveColor = pal.inactiveDot
        )

        // Bottom Full-Width Signal Red START Pill
        val startRect = RectF(26f, size - 112f, size - 26f, size - 24f)
        canvas.drawRoundRect(startRect, 44f, 44f, redFill)
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val cta = if (snapshot.isWorkoutActive) "▶ RESUME WORKOUT" else "▶ START WORKOUT"
        canvas.drawText(cta, startRect.centerX(), startRect.centerY() + 9f, ctaPaint)

        return bitmap
    }

    private fun drawSegmentedDotBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        segments: Int,
        progress: Float,
        activeColor: Int,
        inactiveColor: Int
    ) {
        val step = width / segments.coerceAtLeast(1)
        val filledCount = (segments * progress).toInt()
        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = activeColor }
        val idlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = inactiveColor }
        for (i in 0 until segments) {
            val p = if (i < filledCount) activePaint else idlePaint
            val x = left + i * step
            canvas.drawRoundRect(RectF(x, top, x + step * 0.65f, top + 12f), 6f, 6f, p)
        }
    }

    private fun drawDotMatrixNumber(
        canvas: Canvas,
        text: String,
        startX: Float,
        startY: Float,
        dotRadius: Float,
        spacing: Float,
        color: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        var cursorX = startX
        text.forEach { ch ->
            val matrix = DOT_GLYPHS[ch] ?: DOT_GLYPHS['0']!!
            for (r in matrix.indices) {
                val rowBits = matrix[r]
                for (c in 0 until 5) {
                    if (rowBits[c] == '1') {
                        canvas.drawCircle(
                            cursorX + c * spacing,
                            startY + r * spacing,
                            dotRadius,
                            paint
                        )
                    }
                }
            }
            cursorX += spacing * 6.0f
        }
    }

    private fun formatStepsShort(steps: Long): String = when {
        steps >= 10_000L -> String.format(Locale.US, "%.1fk", steps / 1000.0)
        else -> steps.toString()
    }

    private fun clipText(raw: String, maxChars: Int): String =
        if (raw.length <= maxChars) raw else raw.take(maxChars - 1).trimEnd() + "…"

    private val DOT_GLYPHS: Map<Char, List<String>> = mapOf(
        '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
        '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
        '3' to listOf("01110", "10001", "00001", "00110", "00001", "10001", "01110"),
        '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
        '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
        '6' to listOf("01110", "10000", "11110", "10001", "10001", "10001", "01110"),
        '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to listOf("01110", "10001", "10001", "01111", "00001", "00010", "01100")
    )
}
