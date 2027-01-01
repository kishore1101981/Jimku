package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedSurface
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurface
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlin.random.Random

data class GymGreeting(
    val language: String,
    val nativeText: String,
    val transliteration: String? = null,
    val englishMeaning: String = "Let's go to the Gym!"
)

object JimkuMeaningCatalog {
    val greetings: List<GymGreeting> = listOf(
        GymGreeting("English", "Let's go to the Gym!"),
        GymGreeting("Telugu", "జిమ్‌కు పోదాం!", "Jimku Podam!"),
        GymGreeting("Hindi", "चलो जिम चलें!", "Chalo Jim Chalein!"),
        GymGreeting("Tamil", "ஜிம்மிற்கு போவோம்!", "Jimmirku Pōvōm!"),
        GymGreeting("Kannada", "ಜಿಮ್‌ಗೆ ಹೋಗೋಣ!", "Jimge Hōgōṇa!"),
        GymGreeting("Malayalam", "ജിമ്മിലേക്ക് പോകാം!", "Jimmilēkku Pōkām!"),
        GymGreeting("Spanish", "¡Vamos al gimnasio!"),
        GymGreeting("French", "Allons à la salle !"),
        GymGreeting("German", "Ab ins Fitnessstudio!"),
        GymGreeting("Portuguese", "Vamos para a academia!"),
        GymGreeting("Italian", "Andiamo in palestra!"),
        GymGreeting("Japanese", "ジムに行こう！", "Jimu ni ikō!"),
        GymGreeting("Korean", "헬스장에 가자!", "Helseujange gaja!"),
        GymGreeting("Chinese", "我们去健身房吧！", "Wǒmen qù jiànshēnfáng ba!"),
        GymGreeting("Arabic", "هيا نذهب إلى النادي!", "Haya nadhhab ila an-nadi!"),
        GymGreeting("Russian", "Пойдём в зал!", "Poydyom v zal!"),
        GymGreeting("Turkish", "Spor salonuna gidelim!"),
        GymGreeting("Swahili", "Twende gym!")
    )

    fun randomGreeting(excludeLanguage: String? = null): GymGreeting {
        val pool = if (excludeLanguage != null && greetings.size > 1) {
            greetings.filterNot { it.language == excludeLanguage }
        } else {
            greetings
        }
        return pool[Random.nextInt(pool.size)]
    }
}

@Composable
fun JimkuMeaningEasterEggDialog(
    greeting: GymGreeting,
    onNextLanguage: () -> Unit,
    onDismiss: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "easter_egg_glow")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val iconScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(IronSurface, IronObsidian, IronSurface)
                    )
                )
                .border(
                    width = 2.dp,
                    color = NeonVolt.copy(alpha = 0.55f + 0.45f * glowAlpha),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(22.dp)
                .testTag("jimku_easter_egg_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Easter egg pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(EmberAmber.copy(alpha = 0.16f))
                    .border(1.dp, EmberAmber.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = EmberAmber,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "EASTER EGG UNLOCKED",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = EmberAmber,
                    fontWeight = FontWeight.Bold
                )
            }

            // Glowing icon
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                FrostedWhite.copy(alpha = 0.38f * glowAlpha),
                                FrostedWhite.copy(alpha = 0.10f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(iconScale)
                        .clip(CircleShape)
                        .background(FrostedSurface)
                        .border(1.5.dp, FrostedBorder.copy(alpha = 0.45f + 0.4f * glowAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = R.drawable.ic_frosted_gym_icon_1798794750398,
                        contentDescription = "Jimku Polam frosted icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Text(
                text = "\"Jimku Polam\" means",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IronObsidian.copy(alpha = 0.9f))
                    .border(1.dp, NeonVolt.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SteelCyan.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = SteelCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = greeting.language,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = greeting.nativeText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = NeonVolt,
                    textAlign = TextAlign.Center
                )

                greeting.transliteration?.let { trans ->
                    Text(
                        text = trans,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                if (greeting.language != "English") {
                    Text(
                        text = "(\"${greeting.englishMeaning}\")",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNextLanguage,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("easter_egg_shuffle_btn")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("RANDOM", color = SteelCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("easter_egg_close_btn")
                ) {
                    Text("LET'S LIFT!", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
