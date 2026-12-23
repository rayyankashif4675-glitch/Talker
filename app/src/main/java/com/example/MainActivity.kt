package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.CharacterProfileEntity
import com.example.model.PitchMode
import com.example.model.Room
import com.example.ui.character.CharacterStageView
import com.example.ui.character.ParticleOverlay
import com.example.ui.components.FloatingRoomDock
import com.example.ui.components.TopHudOverlay
import com.example.ui.games.MiniGamesArcadeScreen
import com.example.ui.i18n.AppStrings
import com.example.ui.rooms.BathroomRoomControls
import com.example.ui.rooms.BedroomRoomControls
import com.example.ui.rooms.KitchenRoomControls
import com.example.ui.rooms.LivingRoomControls
import com.example.ui.studio.CustomCharacterStudioScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.MyTalkerTheme
import com.example.ui.theme.NeonMint
import com.example.ui.theme.TextPrimary
import com.example.ui.wardrobe.WardrobeScreen
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // REQUIRED: Configure Firebase App Check with launch intent before setContent, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyTalkerTheme {
                MyTalkerApp()
            }
        }
    }
}

@Composable
fun MyTalkerApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val characters by vm.characters.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val unlockedItemIds by vm.unlockedItemIds.collectAsStateWithLifecycle()
    val transform3DState by vm.transform3DState.collectAsStateWithLifecycle()
    val currentRoom by vm.currentRoom.collectAsStateWithLifecycle()
    val emotion by vm.emotion.collectAsStateWithLifecycle()
    val handWaveSide by vm.handWaveSide.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val voiceAmplitude by vm.voiceAmplitude.collectAsStateWithLifecycle()
    val isListening by vm.isListening.collectAsStateWithLifecycle()
    val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()
    val soapLevel by vm.soapLevel.collectAsStateWithLifecycle()
    val isShowering by vm.isShowering.collectAsStateWithLifecycle()
    val isLampOff by vm.isLampOff.collectAsStateWithLifecycle()
    val particles by vm.particles.collectAsStateWithLifecycle()
    val showStudio by vm.showStudio.collectAsStateWithLifecycle()
    val showWardrobe by vm.showWardrobe.collectAsStateWithLifecycle()
    val activeMiniGame by vm.activeMiniGame.collectAsStateWithLifecycle()

    var scrubMode by remember { mutableStateOf(false) }

    val strings = remember(progress.languageCode) { AppStrings.forLanguage(progress.languageCode) }
    val activeCharacter = remember(characters) {
        characters.firstOrNull { it.isActive } ?: characters.firstOrNull()
            ?: CharacterProfileEntity(name = "Nova", presetAssetKey = "cat_3d")
    }
    val currentPitch = remember(progress.pitchMode) {
        runCatching { PitchMode.valueOf(progress.pitchMode) }.getOrDefault(PitchMode.TOM)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.startVoiceListening()
        } else {
            vm.showBanner(strings.micDenied)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentRoom == Room.GAMES) {
            MiniGamesArcadeScreen(
                character = activeCharacter,
                progress = progress,
                activeMiniGame = activeMiniGame,
                strings = strings,
                onLaunchGame = vm::launchMiniGame,
                onCloseGame = vm::closeMiniGame,
                onGameFinished = vm::recordMiniGameResult,
                onPlayPop = vm.sfx::playPop,
                onPlayCoin = vm.sfx::playCoin,
                onPlayBonk = vm.sfx::playBonk,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // High-Tech Penthouse Living Room + sleek graded moody tints on other rooms
            Crossfade(
                targetState = currentRoom,
                label = "room_bg",
                modifier = Modifier.fillMaxSize()
            ) { room ->
                val bgRes = when (room) {
                    Room.LIVING -> R.drawable.img_room_hightech
                    Room.KITCHEN -> R.drawable.img_room_kitchen
                    Room.BATHROOM -> R.drawable.img_room_bathroom
                    Room.BEDROOM -> R.drawable.img_room_bedroom
                    Room.GAMES -> R.drawable.img_room_hightech
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = bgRes),
                        contentDescription = room.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle modern futuristic atmospheric tint for non-living rooms so all rooms match cohesively
                    if (room != Room.LIVING) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x660B0E1A),
                                            Color(0x33141A2E),
                                            Color(0x990B0E1A)
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            // Cozy dim night overlay when Bedroom lamp is off
            if (currentRoom == Room.BEDROOM && isLampOff) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xB8080A1A))
                )
            }

            // Center Full-Body 3D Character Stage
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 138.dp, bottom = 182.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                CharacterStageView(
                    character = activeCharacter,
                    emotion = emotion,
                    voiceAmplitude = voiceAmplitude,
                    hygiene = progress.hygiene,
                    soapLevel = soapLevel,
                    isShowering = isShowering,
                    handWaveSide = handWaveSide,
                    scrubMode = currentRoom == Room.BATHROOM && scrubMode,
                    contentDescriptionText = stringResource(R.string.cd_character_stage),
                    onTapHead = vm::onTapHead,
                    onTapHand = vm::onTapHand,
                    onTapBelly = vm::onTapBelly,
                    onTapFeet = vm::onTapFeet,
                    onDoubleTap = vm::onDoubleTap,
                    onPetHead = vm::onPetHead,
                    onScrubAt = { nx, ny -> vm.scrubSoap(nx, ny) },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Particle FX Overlay
            ParticleOverlay(particles = particles, modifier = Modifier.fillMaxSize())

            // Voice Listening / Speaking Live Pill
            AnimatedVisibility(
                visible = isListening || isSpeaking,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 148.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isListening) NeonMint else CyberCyan,
                    shadowElevation = 10.dp,
                    modifier = Modifier.border(1.5.dp, Color.White, RoundedCornerShape(22.dp))
                ) {
                    Text(
                        text = if (isListening) "MIC • ${strings.listening}" else "LIVE • ${strings.speaking}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF04101A),
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }

            // Floating Status Reaction Pill
            AnimatedVisibility(
                visible = statusBanner != null && !isListening && !isSpeaking,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 148.dp, start = 20.dp, end = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GlassPanel,
                    modifier = Modifier.border(1.dp, CyberCyan.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Room Controls above Floating Dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 86.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentRoom == Room.LIVING && !isListening && !isSpeaking) {
                    Text(
                        text = "${activeCharacter.name.uppercase()} • TAP OR SWIPE IN 3D",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = CyberCyan,
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPanel)
                            .border(1.dp, HyperViolet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                when (currentRoom) {
                    Room.LIVING -> LivingRoomControls(
                        strings = strings,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        voiceAmplitude = voiceAmplitude,
                        currentPitch = currentPitch,
                        onMicClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                vm.startVoiceListening()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        onSelectPitch = vm::setPitchMode,
                        onWave = vm::triggerActionWave,
                        onPrank = vm::triggerActionPrank,
                        onSneeze = vm::triggerActionSneeze,
                        onDance = vm::triggerActionDance
                    )
                    Room.KITCHEN -> KitchenRoomControls(
                        strings = strings,
                        coins = progress.coins,
                        onFeed = { food ->
                            vm.feedFood(
                                food = food,
                                fullMsg = strings.fullMsg,
                                spicyMsg = strings.spicyMsg,
                                freezeMsg = strings.freezeMsg,
                                needCoinsMsg = strings.needCoins
                            )
                        }
                    )
                    Room.BATHROOM -> BathroomRoomControls(
                        strings = strings,
                        scrubMode = scrubMode,
                        isShowering = isShowering,
                        onToggleScrub = {
                            scrubMode = !scrubMode
                            if (scrubMode) vm.showBanner(strings.bathHint)
                        },
                        onToggleShower = {
                            scrubMode = false
                            vm.toggleShower(strings.cleanMsg)
                        },
                        onUseToilet = {
                            scrubMode = false
                            vm.useToilet(strings.cleanMsg)
                        },
                        onUseBrush = {
                            scrubMode = false
                            vm.useToothbrush()
                        }
                    )
                    Room.BEDROOM -> BedroomRoomControls(
                        strings = strings,
                        isLampOff = isLampOff,
                        onToggleLamp = {
                            vm.toggleLamp(sleepMsg = strings.sleepMsg, wakeMsg = strings.wakeMsg)
                        }
                    )
                    Room.GAMES -> {}
                }
            }
        }

        if (activeMiniGame == null) {
            TopHudOverlay(
                progress = progress,
                strings = strings,
                activeRoom = currentRoom,
                onSelectRoom = { room ->
                    scrubMode = false
                    vm.selectRoom(room)
                },
                onOpenStudio = vm::openStudio,
                onOpenWardrobe = vm::openWardrobe,
                onToggleLanguage = vm::toggleLanguage,
                onToggleSound = vm::toggleSound,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        if (activeMiniGame == null) {
            FloatingRoomDock(
                currentRoom = currentRoom,
                strings = strings,
                onSelectRoom = { room ->
                    scrubMode = false
                    vm.selectRoom(room)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        AnimatedVisibility(
            visible = showStudio,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            CustomCharacterStudioScreen(
                characters = characters,
                activeCharacter = activeCharacter,
                transform3DState = transform3DState,
                strings = strings,
                onImportPhoto = vm::importPhoto,
                onGenerateAi3D = vm::generateAi3DFromPhoto,
                onResetTransformState = vm::resetTransform3DState,
                onSave = { updated -> vm.saveCharacter(updated, makeActive = true, savedToast = strings.savedToast) },
                onSelectExisting = vm::activateCharacter,
                onDeleteCharacter = vm::deleteCharacter,
                onClose = vm::closeStudio
            )
        }

        AnimatedVisibility(
            visible = showWardrobe,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            WardrobeScreen(
                character = activeCharacter,
                coins = progress.coins,
                unlockedItemIds = unlockedItemIds,
                strings = strings,
                onSelectItem = { item -> vm.equipOrBuyItem(item, activeCharacter, strings.needCoins) },
                onSelectOutfitColor = { hex -> vm.updateActiveOutfitColor(activeCharacter, hex) },
                onOpenStudio = vm::openStudio,
                onClose = vm::closeWardrobe
            )
        }
    }
}
