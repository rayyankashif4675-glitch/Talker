package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameProgressEntity
import com.example.model.Room
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorderCyan
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopHudOverlay(
    progress: GameProgressEntity,
    strings: AppStrings,
    activeRoom: Room,
    onSelectRoom: (Room) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Level Ring | Coins | Sound & Language toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GlassPanel,
                    modifier = Modifier.border(1.dp, HoloBorderCyan, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(CyberCyan, HyperViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${progress.level}",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF05111B),
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "LVL ${progress.level}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GlassPanel,
                    modifier = Modifier.border(1.dp, CyberGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "🪙", fontSize = 13.sp)
                        Text(
                            text = "${progress.coins}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CyberGold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                CyberIconButton(
                    icon = Icons.Filled.Translate,
                    tint = HyperViolet,
                    contentDescription = stringResource(R.string.cd_language_toggle),
                    testTag = "language_toggle_button",
                    onClick = onToggleLanguage
                )
                CyberIconButton(
                    icon = if (progress.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    tint = if (progress.soundEnabled) CyberCyan else TextSecondary,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    testTag = "sound_toggle_button",
                    onClick = onToggleSound
                )
            }
        }

        // Row 2: Sleek Radial Need Rings + Quick AI 3D Studio & Wardrobe Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RadialNeedRing(progress.happiness, PlasmaPink, Icons.Filled.SentimentSatisfiedAlt, activeRoom == Room.LIVING, "need_happy_chip") { onSelectRoom(Room.LIVING) }
                RadialNeedRing(progress.hunger, CyberGold, Icons.Filled.Restaurant, activeRoom == Room.KITCHEN, "need_hunger_chip") { onSelectRoom(Room.KITCHEN) }
                RadialNeedRing(progress.hygiene, SkyGlow, Icons.Filled.Bathtub, activeRoom == Room.BATHROOM, "need_hygiene_chip") { onSelectRoom(Room.BATHROOM) }
                RadialNeedRing(progress.toilet, NeonMint, Icons.Filled.Wc, false, "need_toilet_chip") { onSelectRoom(Room.BATHROOM) }
                RadialNeedRing(progress.energy, HyperViolet, Icons.Filled.Bedtime, activeRoom == Room.BEDROOM, "need_energy_chip") { onSelectRoom(Room.BEDROOM) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Hero AI 3D Studio Pill
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(Brush.linearGradient(listOf(CyberCyan, HyperViolet)))
                        .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                        .clickable(onClick = onOpenStudio)
                        .padding(horizontal = 12.dp)
                        .testTag("open_studio_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = stringResource(R.string.cd_studio_button), tint = Color(0xFF04101A), modifier = Modifier.size(16.dp))
                        Text("3D AI", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF04101A), fontSize = 11.sp)
                    }
                }

                // Wardrobe Pill
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GlassPanel)
                        .border(1.5.dp, HyperViolet.copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onOpenWardrobe)
                        .testTag("open_wardrobe_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Checkroom, contentDescription = stringResource(R.string.cd_wardrobe_button), tint = TextPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun CyberIconButton(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(testTag)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(GlassPanel)
                .border(1.dp, tint.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RadialNeedRing(
    value: Int,
    color: Color,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val activeColor = if (value < 35) Color(0xFFFF3B30) else color
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ring_scale"
    )
    Box(
        modifier = Modifier
            .scale(scale)
            .size(40.dp)
            .clip(CircleShape)
            .background(GlassPanel)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(38.dp)) {
            drawCircle(color = Color(0x28FFFFFF), style = Stroke(width = 4.5f))
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = (value / 100f).coerceIn(0.05f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
        }
        Icon(icon, contentDescription = null, tint = if (selected) activeColor else TextPrimary, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun FloatingRoomDock(
    currentRoom: Room,
    strings: AppStrings,
    onSelectRoom: (Room) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = GlassPanel,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(listOf(CyberCyan.copy(alpha = 0.65f), HyperViolet.copy(alpha = 0.65f))),
                    shape = RoundedCornerShape(30.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockItem("Talk", Icons.Filled.GraphicEq, CyberCyan, currentRoom == Room.LIVING, "nav_living") { onSelectRoom(Room.LIVING) }
                DockItem("Kitchen", Icons.Filled.Restaurant, CyberGold, currentRoom == Room.KITCHEN, "nav_kitchen") { onSelectRoom(Room.KITCHEN) }
                DockItem("Bath", Icons.Filled.Bathtub, SkyGlow, currentRoom == Room.BATHROOM, "nav_bathroom") { onSelectRoom(Room.BATHROOM) }
                DockItem("Sleep", Icons.Filled.Bedtime, HyperViolet, currentRoom == Room.BEDROOM, "nav_bedroom") { onSelectRoom(Room.BEDROOM) }
                DockItem("Games", Icons.Filled.SportsEsports, NeonMint, currentRoom == Room.GAMES, "nav_games") { onSelectRoom(Room.GAMES) }
            }
        }
    }
}

@Composable
private fun DockItem(
    label: String,
    icon: ImageVector,
    activeColor: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = 0.22f) else Color.Transparent,
        label = "dock_bg"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "dock_scale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .scale(scale)
            .height(54.dp)
            .width(62.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) activeColor else Color.Transparent,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else TextSecondary,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
