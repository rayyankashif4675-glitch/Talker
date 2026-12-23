package com.example.ui.rooms

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FoodType
import com.example.model.PitchMode
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.UrduFontFamily

@Composable
fun LivingRoomControls(
    strings: AppStrings,
    isListening: Boolean,
    isSpeaking: Boolean,
    voiceAmplitude: Float,
    currentPitch: PitchMode,
    onMicClick: () -> Unit,
    onSelectPitch: (PitchMode) -> Unit,
    onWave: () -> Unit,
    onPrank: () -> Unit,
    onSneeze: () -> Unit,
    onDance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    val infinite = rememberInfiniteTransition(label = "mic_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Voice Pitch Selector Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PitchMode.entries.forEach { mode ->
                val selected = mode == currentPitch
                Surface(
                    onClick = { onSelectPitch(mode) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) CoralPrimary else GlassWhite,
                    shadowElevation = if (selected) 4.dp else 1.dp,
                    modifier = Modifier
                        .height(34.dp)
                        .border(1.dp, if (selected) Color.White else GlassBorder, RoundedCornerShape(16.dp))
                        .testTag("pitch_${mode.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (strings.isUrdu) mode.labelUr else mode.labelEn,
                            fontFamily = labelFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (selected) Color(0xFF04101A) else InkDark
                        )
                    }
                }
            }
        }

        // Main Action Row: Wave | Prank | BIG MIC | Sneeze | Dance
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionRoundButton(strings.wave, Icons.Filled.WavingHand, SkyBlue, labelFont, "action_wave", onWave)
            ActionRoundButton(strings.prank, Icons.Filled.SentimentVerySatisfied, SunnyGold, labelFont, "action_prank", onPrank)

            // Hero Talking Tom Mic Button
            Box(contentAlignment = Alignment.Center) {
                if (isListening || isSpeaking) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .scale(if (isListening) pulse else 1f + voiceAmplitude * 0.3f)
                            .clip(CircleShape)
                            .background(
                                (if (isListening) TealSecondary else CoralPrimary).copy(alpha = 0.35f)
                            )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                when {
                                    isListening -> listOf(TealSecondary, SkyBlue)
                                    isSpeaking -> listOf(BerryPink, CoralPrimary)
                                    else -> listOf(CoralPrimary, SunnyGold)
                                }
                            )
                        )
                        .border(3.dp, Color.White, CircleShape)
                        .clickable(onClick = onMicClick)
                        .testTag("mic_talk_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = stringResource(R.string.cd_mic_button),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            ActionRoundButton(strings.sneeze, Icons.Filled.Air, BerryPink, labelFont, "action_sneeze", onSneeze)
            ActionRoundButton(strings.dance, Icons.Filled.MusicNote, LavenderPurple, labelFont, "action_dance", onDance)
        }
    }
}

@Composable
fun KitchenRoomControls(
    strings: AppStrings,
    coins: Int,
    onFeed: (FoodType) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = strings.feedHint,
            fontFamily = labelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = InkDark,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(GlassWhite)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(FoodType.entries) { food ->
                val canAfford = food.cost == 0 || coins >= food.cost
                Surface(
                    onClick = { onFeed(food) },
                    shape = RoundedCornerShape(22.dp),
                    color = if (canAfford) GlassWhite else Color(0x99EEEEEE),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(78.dp)
                        .border(2.dp, if (food == FoodType.CHILI) CoralPrimary else Color.White, RoundedCornerShape(22.dp))
                        .testTag("food_${food.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Text(text = food.emoji, fontSize = 30.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (strings.isUrdu) food.nameUr else food.nameEn,
                            fontFamily = labelFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = InkDark,
                            maxLines = 1
                        )
                        if (food.cost > 0) {
                            Text(
                                text = "🪙${food.cost}",
                                fontFamily = DisplayFontFamily,
                                fontSize = 10.sp,
                                color = if (canAfford) Color(0xFFD99A00) else Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BathroomRoomControls(
    strings: AppStrings,
    scrubMode: Boolean,
    isShowering: Boolean,
    onToggleScrub: () -> Unit,
    onToggleShower: () -> Unit,
    onUseToilet: () -> Unit,
    onUseBrush: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = strings.bathHint,
            fontFamily = labelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = InkDark,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(GlassWhite)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BathToolButton(
                label = strings.sponge,
                icon = Icons.Filled.WaterDrop,
                color = if (scrubMode) CoralPrimary else SkyBlue,
                active = scrubMode,
                labelFont = labelFont,
                testTag = "bath_sponge_button",
                onClick = onToggleScrub
            )
            BathToolButton(
                label = strings.shower,
                icon = Icons.Filled.Shower,
                color = if (isShowering) TealSecondary else SkyBlue,
                active = isShowering,
                labelFont = labelFont,
                testTag = "bath_shower_button",
                onClick = onToggleShower
            )
            BathToolButton(
                label = strings.toilet,
                icon = Icons.Filled.Wc,
                color = LavenderPurple,
                active = false,
                labelFont = labelFont,
                testTag = "bath_toilet_button",
                onClick = onUseToilet
            )
            BathToolButton(
                label = strings.brush,
                icon = Icons.Filled.CleaningServices,
                color = MintGreen,
                active = false,
                labelFont = labelFont,
                testTag = "bath_brush_button",
                onClick = onUseBrush
            )
        }
    }
}

@Composable
fun BedroomRoomControls(
    strings: AppStrings,
    isLampOff: Boolean,
    onToggleLamp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = strings.sleepHint,
            fontFamily = labelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (isLampOff) Color.White else InkDark,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (isLampOff) Color(0x88201B3B) else GlassWhite)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Surface(
            onClick = onToggleLamp,
            shape = RoundedCornerShape(30.dp),
            color = if (isLampOff) SunnyGold else LavenderPurple,
            shadowElevation = 10.dp,
            modifier = Modifier
                .height(58.dp)
                .border(2.5.dp, Color.White, RoundedCornerShape(30.dp))
                .testTag("bedroom_lamp_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                    Icon(
                        imageVector = if (isLampOff) Icons.Filled.Lightbulb else Icons.Outlined.Lightbulb,
                        contentDescription = if (isLampOff) strings.lampOn else strings.lampOff,
                        tint = if (isLampOff) Color(0xFF141000) else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (isLampOff) strings.lampOn else strings.lampOff,
                        fontFamily = labelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isLampOff) Color(0xFF141000) else Color.White
                    )
            }
        }
    }
}

@Composable
private fun ActionRoundButton(
    label: String,
    icon: ImageVector,
    color: Color,
    labelFont: androidx.compose.ui.text.font.FontFamily,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(GlassWhite)
                .border(2.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = labelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = InkDark,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(GlassWhite.copy(alpha = 0.78f))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun BathToolButton(
    label: String,
    icon: ImageVector,
    color: Color,
    active: Boolean,
    labelFont: androidx.compose.ui.text.font.FontFamily,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (active) color else GlassWhite,
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(76.dp)
            .border(2.dp, if (active) Color.White else color, RoundedCornerShape(22.dp))
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else color,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                fontFamily = labelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (active) Color.White else InkDark,
                maxLines = 1
            )
        }
    }
}
