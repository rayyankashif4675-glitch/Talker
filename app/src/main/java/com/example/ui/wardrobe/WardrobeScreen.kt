package com.example.ui.wardrobe

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterProfileEntity
import com.example.model.CharacterEmotion
import com.example.model.GameCatalog
import com.example.model.WardrobeCategory
import com.example.model.WardrobeItem
import com.example.ui.character.CharacterStageView
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SoftPeachSurface
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.UrduFontFamily

@Composable
fun WardrobeScreen(
    character: CharacterProfileEntity,
    coins: Int,
    unlockedItemIds: Set<String>,
    strings: AppStrings,
    onSelectItem: (WardrobeItem) -> Unit,
    onSelectOutfitColor: (Long) -> Unit,
    onOpenStudio: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    var selectedCategory by remember { mutableStateOf(WardrobeCategory.OUTFIT) }
    val itemsInCategory = remember(selectedCategory) {
        GameCatalog.wardrobeItems.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10172D), CreamSurface)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("wardrobe_close_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = InkDark)
            }
            Text(
                text = strings.wardrobe,
                fontFamily = labelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = InkDark
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1A223A),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("🪙", fontSize = 14.sp)
                    Text(
                        text = "$coins",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SunnyGold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Character Live Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF1D284A), Color(0xFF0A0E1B))))
                .border(1.5.dp, Color(0x6600E5FF), RoundedCornerShape(30.dp))
        ) {
            CharacterStageView(
                character = character,
                emotion = CharacterEmotion.HAPPY,
                voiceAmplitude = 0f,
                hygiene = 100,
                soapLevel = 0f,
                isShowering = false,
                interactive = false,
                modifier = Modifier.fillMaxSize()
            )
            // Quick button to jump to Custom Photo/3D Studio
            Surface(
                onClick = {
                    onClose()
                    onOpenStudio()
                },
                shape = RoundedCornerShape(18.dp),
                color = CoralPrimary,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .height(48.dp)
                    .testTag("wardrobe_open_studio_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.FaceRetouchingNatural, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(strings.studio, color = Color.White, fontFamily = labelFont, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WardrobeCategory.entries) { cat ->
                val selected = cat == selectedCategory
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) TealSecondary else Color(0xFF1A223A),
                    shadowElevation = if (selected) 5.dp else 1.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wardrobe_cat_${cat.name.lowercase()}")
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (strings.isUrdu) cat.nameUr else cat.nameEn,
                            fontFamily = labelFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) Color.White else InkDark
                        )
                    }
                }
            }
        }

        // Outfit Color Swatches when Outfit tab is active
        if (selectedCategory == WardrobeCategory.OUTFIT) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(GameCatalog.outfitSwatches) { hex ->
                    val selected = hex == character.outfitColorHex
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selected) 3.5.dp else 1.5.dp,
                                color = if (selected) InkDark else Color.White,
                                shape = CircleShape
                            )
                            .clickable { onSelectOutfitColor(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Item Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(itemsInCategory, key = { it.id }) { item ->
                val unlocked = unlockedItemIds.contains(item.id) || item.price == 0
                val equipped = when (item.category) {
                    WardrobeCategory.OUTFIT -> character.outfitId == item.id
                    WardrobeCategory.HAT -> character.hatId == item.id
                    WardrobeCategory.GLASSES -> character.glassesId == item.id
                    WardrobeCategory.NECKWEAR -> character.neckwearId == item.id
                }
                Surface(
                    onClick = { onSelectItem(item) },
                    shape = RoundedCornerShape(22.dp),
                    color = if (equipped) Color(0xFF103830) else Color(0xFF151C32),
                    shadowElevation = if (equipped) 6.dp else 2.dp,
                    modifier = Modifier
                        .border(
                            width = if (equipped) 2.dp else 1.dp,
                            color = if (equipped) MintGreen else Color(0x28FFFFFF),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .testTag("wardrobe_item_${item.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(item.accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = item.emoji, fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (strings.isUrdu) item.nameUr else item.nameEn,
                            fontFamily = labelFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = InkDark,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        when {
                            equipped -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = MintGreen, modifier = Modifier.size(14.dp))
                                    Text(strings.equipped, fontFamily = labelFont, fontSize = 10.sp, color = MintGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                            !unlocked -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SunnyGold.copy(alpha = 0.25f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFFB57B00), modifier = Modifier.size(11.dp))
                                    Text("🪙${item.price}", fontFamily = DisplayFontFamily, fontSize = 10.sp, color = InkDark, fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                Text(strings.equip, fontFamily = labelFont, fontSize = 10.sp, color = TealSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
