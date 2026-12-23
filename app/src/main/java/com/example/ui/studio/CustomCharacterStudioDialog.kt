package com.example.ui.studio

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.Style3DPreset
import com.example.ai.Transform3DState
import com.example.data.CharacterProfileEntity
import com.example.model.CharacterEmotion
import com.example.model.PhotoFrameStyle
import com.example.model.RenderMode
import com.example.ui.character.CharacterStageView
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun CustomCharacterStudioScreen(
    characters: List<CharacterProfileEntity>,
    activeCharacter: CharacterProfileEntity,
    transform3DState: Transform3DState,
    strings: AppStrings,
    onImportPhoto: suspend (Uri) -> String?,
    onGenerateAi3D: (sourcePhotoPath: String, style: Style3DPreset) -> Unit,
    onResetTransformState: () -> Unit,
    onSave: (CharacterProfileEntity) -> Unit,
    onSelectExisting: (Int) -> Unit,
    onDeleteCharacter: (CharacterProfileEntity) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val scope = rememberCoroutineScope()

    var draft by remember(activeCharacter.id) { mutableStateOf(activeCharacter) }
    var pickedRawPhotoPath by remember { mutableStateOf<String?>(activeCharacter.photoPath) }
    var selectedStyle by remember { mutableStateOf(Style3DPreset.PIXAR_TOY) }
    var previewEmotion by remember { mutableStateOf(CharacterEmotion.HAPPY) }

    LaunchedEffect(transform3DState) {
        if (transform3DState is Transform3DState.Success) {
            draft = draft.copy(
                id = if (draft.renderMode == RenderMode.PRESET_3D.name) 0 else draft.id,
                renderMode = RenderMode.AI_3D.name,
                photoPath = transform3DState.savedFilePath,
                name = if (draft.name in listOf("Nova", "Max", "Kairo")) "My 3D Hero" else draft.name
            )
            previewEmotion = CharacterEmotion.CELEBRATE
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportPhoto(uri)
                if (savedPath != null) {
                    pickedRawPhotoPath = savedPath
                    draft = draft.copy(
                        id = if (draft.renderMode == RenderMode.PRESET_3D.name) 0 else draft.id,
                        photoPath = savedPath,
                        renderMode = RenderMode.PHOTO_FULL.name
                    )
                    onResetTransformState()
                }
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "scan")
    val scanY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "scanY"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0E1428), ObsidianBg)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Futuristic Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("studio_close_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextPrimary)
            }
            Text(
                text = "3D CHARACTER STUDIO",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.sp,
                color = CyberCyan
            )
            if (characters.size > 1 && draft.id != 0) {
                IconButton(
                    onClick = {
                        onDeleteCharacter(draft)
                        onClose()
                    },
                    modifier = Modifier.testTag("studio_delete_button")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = PlasmaPink)
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        // Character Roster (Original 3D Animals + Custom AI 3D Characters)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(characters, key = { it.id }) { c ->
                val isSelected = c.id == draft.id
                val badge = when (c.renderMode) {
                    RenderMode.AI_3D.name -> "✨"
                    RenderMode.PHOTO_FULL.name -> "📸"
                    else -> when (c.presetAssetKey) {
                        "dog_3d" -> "🐶"
                        "fox_3d" -> "🦊"
                        else -> "🐱"
                    }
                }
                Surface(
                    onClick = {
                        draft = c
                        pickedRawPhotoPath = c.photoPath
                        onResetTransformState()
                        onSelectExisting(c.id)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) Color(0xFF1A2D4F) else SlateSurface,
                    modifier = Modifier
                        .height(48.dp)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            brush = Brush.linearGradient(
                                if (isSelected) listOf(CyberCyan, HyperViolet) else listOf(Color(0x33FFFFFF), Color(0x22FFFFFF))
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("saved_char_${c.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(badge, fontSize = 16.sp)
                        Text(
                            text = c.name,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isSelected) CyberCyan else TextPrimary
                        )
                    }
                }
            }
        }

        // Holographic Live 3D Character Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.radialGradient(listOf(Color(0xFF1C2747), Color(0xFF0A0E1B)))
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(CyberCyan.copy(alpha = 0.7f), HyperViolet.copy(alpha = 0.7f))),
                    shape = RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            CharacterStageView(
                character = draft,
                emotion = previewEmotion,
                voiceAmplitude = 0f,
                hygiene = 100,
                soapLevel = 0f,
                isShowering = false,
                onTapHead = { previewEmotion = CharacterEmotion.DIZZY },
                onTapBelly = { previewEmotion = CharacterEmotion.GIGGLING },
                onTapFeet = { previewEmotion = CharacterEmotion.SURPRISED },
                onDoubleTap = { previewEmotion = CharacterEmotion.CELEBRATE },
                modifier = Modifier.fillMaxSize()
            )

            // AI Holographic Scanning Laser Overlay while transforming photo -> 3D!
            if (transform3DState is Transform3DState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xB8060914)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * scanY
                        drawLine(
                            color = CyberCyan,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 6f
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        CircularProgressIndicator(color = CyberCyan, strokeWidth = 3.5.dp)
                        Text(
                            text = "Transforming to ${transform3DState.styleLabel}...",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CyberCyan
                        )
                        Text(
                            text = "Gemini AI is sculpting your full-body 3D character (30–60s)",
                            fontFamily = DisplayFontFamily,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Scrollable AI 3D Transformation & Framing Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // AI Photo-to-3D Hero Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SlateSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(CyberCyan.copy(alpha = 0.6f), HyperViolet.copy(alpha = 0.6f))),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                        Text(
                            text = "AI Photo → Full 3D Character",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                    }

                    // Pick Photo Button
                    Button(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateElevated),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                            .testTag("pick_photo_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = CyberCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (pickedRawPhotoPath.isNullOrBlank()) "Pick Any Photo from Gallery" else "Change Photo",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    // Style Preset Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Style3DPreset.entries) { st ->
                            val selected = st == selectedStyle
                            Surface(
                                onClick = { selectedStyle = st },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) HyperViolet else SlateElevated,
                                modifier = Modifier
                                    .height(40.dp)
                                    .border(1.dp, if (selected) CyberCyan else Color.Transparent, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(st.emoji, fontSize = 13.sp)
                                    Text(st.label, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                                }
                            }
                        }
                    }

                    // Hero Generate 3D Button
                    val canGenerate = !pickedRawPhotoPath.isNullOrBlank() && transform3DState !is Transform3DState.Loading
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (canGenerate) {
                                    Brush.horizontalGradient(listOf(CyberCyan, HyperViolet))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xFF283048), Color(0xFF283048)))
                                }
                            )
                            .clickable(enabled = canGenerate) {
                                pickedRawPhotoPath?.let { path ->
                                    onGenerateAi3D(path, selectedStyle)
                                }
                            }
                            .testTag("generate_ai_3d_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = if (canGenerate) Color(0xFF04101A) else TextSecondary)
                            Text(
                                text = "GENERATE FULL 3D CHARACTER",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 0.6.sp,
                                color = if (canGenerate) Color(0xFF04101A) else TextSecondary
                            )
                        }
                    }

                    // Real Status / Error Banner (no silent fallback!)
                    when (transform3DState) {
                        is Transform3DState.Success -> {
                            Text(
                                text = "3D transformation complete! Tap Save Character below to bring it alive.",
                                fontFamily = DisplayFontFamily,
                                fontSize = 12.sp,
                                color = NeonMint,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        is Transform3DState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0x33FF4D8D),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Error: ${transform3DState.message}",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 12.sp,
                                    color = PlasmaPink,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }

            // Character Name Input
            OutlinedTextField(
                value = draft.name,
                onValueChange = { if (it.length <= 18) draft = draft.copy(name = it) },
                label = { Text("Character Name", fontFamily = DisplayFontFamily) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = Color(0x44FFFFFF),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_name_input")
            )

            // Quick Framing Controls for Custom Photos / AI 3D
            if (draft.renderMode == RenderMode.PHOTO_FULL.name || draft.renderMode == RenderMode.AI_3D.name) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SlateSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (draft.renderMode == RenderMode.PHOTO_FULL.name) {
                            Text("Frame Style", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PhotoFrameStyle.entries.forEach { fs ->
                                    val selected = draft.photoFrameStyle == fs.name
                                    Surface(
                                        onClick = { draft = draft.copy(photoFrameStyle = fs.name) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) CyberCyan else SlateElevated,
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = fs.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                                                fontFamily = DisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (selected) Color(0xFF04101A) else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        CyberSlider("Scale / Zoom", draft.photoZoom, 0.8f..1.8f) {
                            draft = draft.copy(photoZoom = it)
                        }
                        CyberSlider("Hat Position", draft.accessoryOffsetY, -0.5f..0.5f) {
                            draft = draft.copy(accessoryOffsetY = it)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Sticky Save Character Action Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBg)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = {
                    val clean = draft.copy(name = draft.name.trim().ifEmpty { "My Hero" })
                    onSave(clean)
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonMint),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("studio_save_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFF051A10))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAVE & ACTIVATE CHARACTER",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF051A10)
                )
            }
        }
    }
}

@Composable
private fun CyberSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = DisplayFontFamily, fontSize = 12.sp, color = TextSecondary)
            Text(String.format("%.2fx", value), fontFamily = DisplayFontFamily, fontSize = 12.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CyberCyan,
                activeTrackColor = CyberCyan,
                inactiveTrackColor = SlateElevated
            )
        )
    }
}
