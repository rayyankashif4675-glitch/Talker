package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterProfileEntity
import com.example.data.GameProgressEntity
import com.example.model.CharacterEmotion
import com.example.model.MiniGameType
import com.example.ui.character.CharacterStageView
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.UrduFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun MiniGamesArcadeScreen(
    character: CharacterProfileEntity,
    progress: GameProgressEntity,
    activeMiniGame: MiniGameType?,
    strings: AppStrings,
    onLaunchGame: (MiniGameType) -> Unit,
    onCloseGame: () -> Unit,
    onGameFinished: (MiniGameType, Int, Int) -> Unit,
    onPlayPop: () -> Unit,
    onPlayCoin: () -> Unit,
    onPlayBonk: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeMiniGame != null) {
        BackHandler { onCloseGame() }
        when (activeMiniGame) {
            MiniGameType.CATCH_SNACKS -> CatchSnacksGame(
                character = character,
                highScore = progress.highScoreCatch,
                strings = strings,
                onBack = onCloseGame,
                onFinish = { score, coins -> onGameFinished(MiniGameType.CATCH_SNACKS, score, coins) },
                onPlayCoin = onPlayCoin,
                onPlayBonk = onPlayBonk,
                modifier = modifier
            )
            MiniGameType.BUBBLE_POP -> BubblePopGame(
                character = character,
                highScore = progress.highScoreBubble,
                strings = strings,
                onBack = onCloseGame,
                onFinish = { score, coins -> onGameFinished(MiniGameType.BUBBLE_POP, score, coins) },
                onPlayPop = onPlayPop,
                onPlayBonk = onPlayBonk,
                modifier = modifier
            )
            MiniGameType.HOP_JUMP -> SkyHopGame(
                character = character,
                highScore = progress.highScoreHop,
                strings = strings,
                onBack = onCloseGame,
                onFinish = { score, coins -> onGameFinished(MiniGameType.HOP_JUMP, score, coins) },
                onPlayCoin = onPlayCoin,
                onPlayBonk = onPlayBonk,
                modifier = modifier
            )
        }
    } else {
        MiniGamesHub(
            progress = progress,
            strings = strings,
            onLaunchGame = onLaunchGame,
            modifier = modifier
        )
    }
}

@Composable
private fun MiniGamesHub(
    progress: GameProgressEntity,
    strings: AppStrings,
    onLaunchGame: (MiniGameType) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0D1A), Color(0xFF1B1440), Color(0xFF0C273A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 180.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.gamesTitle,
                fontFamily = labelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            ArcadeCard(
                emoji = "🍕",
                title = strings.gameCatchTitle,
                desc = strings.gameCatchDesc,
                best = progress.highScoreCatch,
                accent = SunnyGold,
                strings = strings,
                labelFont = labelFont,
                testTag = "play_catch_snacks",
                onClick = { onLaunchGame(MiniGameType.CATCH_SNACKS) }
            )
            ArcadeCard(
                emoji = "🫧",
                title = strings.gameBubbleTitle,
                desc = strings.gameBubbleDesc,
                best = progress.highScoreBubble,
                accent = SkyBlue,
                strings = strings,
                labelFont = labelFont,
                testTag = "play_bubble_pop",
                onClick = { onLaunchGame(MiniGameType.BUBBLE_POP) }
            )
            ArcadeCard(
                emoji = "🚀",
                title = strings.gameHopTitle,
                desc = strings.gameHopDesc,
                best = progress.highScoreHop,
                accent = MintGreen,
                strings = strings,
                labelFont = labelFont,
                testTag = "play_sky_hop",
                onClick = { onLaunchGame(MiniGameType.HOP_JUMP) }
            )
        }
    }
}

@Composable
private fun ArcadeCard(
    emoji: String,
    title: String,
    desc: String,
    best: Int,
    accent: Color,
    strings: AppStrings,
    labelFont: androidx.compose.ui.text.font.FontFamily,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = Color(0xD8141A2E),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.8.dp, accent, RoundedCornerShape(28.dp))
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 36.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontFamily = labelFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
                Text(desc, fontFamily = labelFont, fontSize = 12.sp, color = Color(0xFFAAB4D0), lineHeight = 16.sp)
                Text("${strings.best}: $best", fontFamily = labelFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CoralPrimary)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = strings.playNow, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    }
}

// === Mini-Game 1: Catch The Snacks ===
private data class FallingItem(
    val id: Int,
    val x: Float,
    val y: Float,
    val speed: Float,
    val emoji: String,
    val isBomb: Boolean,
    val points: Int
)

@Composable
private fun CatchSnacksGame(
    character: CharacterProfileEntity,
    highScore: Int,
    strings: AppStrings,
    onBack: () -> Unit,
    onFinish: (Int, Int) -> Unit,
    onPlayCoin: () -> Unit,
    onPlayBonk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var gameOver by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<FallingItem>>(emptyList()) }
    var emotion by remember { mutableStateOf(CharacterEmotion.HAPPY) }
    var idSeq by remember { mutableIntStateOf(0) }
    var restartKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(restartKey) {
        score = 0
        timeLeft = 30
        gameOver = false
        items = emptyList()
        emotion = CharacterEmotion.HAPPY
    }

    LaunchedEffect(restartKey, gameOver) {
        if (gameOver) return@LaunchedEffect
        var tick = 0
        while (!gameOver) {
            delay(32)
            tick++
            if (tick % 31 == 0) {
                timeLeft--
                if (timeLeft <= 0) {
                    gameOver = true
                    onFinish(score, (score / 4).coerceAtLeast(5))
                    break
                }
            }
            if (tick % 16 == 0) {
                val bomb = Random.nextFloat() < 0.22f
                val pick = when {
                    bomb -> Triple("💣", true, -5)
                    Random.nextFloat() < 0.25f -> Triple("🪙", false, 10)
                    Random.nextFloat() < 0.5f -> Triple("🍕", false, 6)
                    else -> Triple("🍎", false, 5)
                }
                items = items + FallingItem(
                    id = ++idSeq,
                    x = Random.nextFloat() * 0.84f + 0.08f,
                    y = -0.04f,
                    speed = 0.013f + (score * 0.00018f).coerceAtMost(0.014f),
                    emoji = pick.first,
                    isBomb = pick.second,
                    points = pick.third
                )
            }
            val next = mutableListOf<FallingItem>()
            for (it in items) {
                val ny = it.y + it.speed
                if (ny in 0.72f..0.88f && abs(it.x - playerX) < 0.13f) {
                    if (it.isBomb) {
                        score = (score - 5).coerceAtLeast(0)
                        emotion = CharacterEmotion.DIZZY
                        onPlayBonk()
                    } else {
                        score += it.points
                        emotion = CharacterEmotion.EATING
                        onPlayCoin()
                    }
                } else if (ny < 1.05f) {
                    next.add(it.copy(y = ny))
                }
            }
            items = next
        }
    }

    GameShell(
        title = strings.gameCatchTitle,
        score = score,
        timeLeft = timeLeft,
        gameOver = gameOver,
        highScore = maxOf(highScore, score),
        coinsEarned = (score / 4).coerceAtLeast(5),
        strings = strings,
        labelFont = labelFont,
        bgColors = listOf(Color(0xFF4ECDC4), Color(0xFF556270)),
        onBack = onBack,
        onReplay = { restartKey++ },
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        playerX = (playerX + dragAmount.x / size.width.coerceAtLeast(1)).coerceIn(0.12f, 0.88f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        playerX = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.12f, 0.88f)
                    }
                }
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            items.forEach { it ->
                Text(
                    text = it.emoji,
                    fontSize = 36.sp,
                    modifier = Modifier.offset {
                        IntOffset((it.x * wPx - 32).roundToInt(), (it.y * hPx - 32).roundToInt())
                    }
                )
            }

            Box(
                modifier = Modifier
                    .size(116.dp)
                    .offset {
                        IntOffset((playerX * wPx - 140).roundToInt(), (hPx * 0.72f).roundToInt())
                    }
            ) {
                CharacterStageView(
                    character = character,
                    emotion = emotion,
                    voiceAmplitude = 0f,
                    hygiene = 100,
                    soapLevel = 0f,
                    isShowering = false,
                    interactive = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// === Mini-Game 2: Bubble Pop Rush ===
private data class PopBubble(
    val id: Int,
    val x: Float,
    val y: Float,
    val speed: Float,
    val isGold: Boolean,
    val isBomb: Boolean,
    val radiusDp: Float
)

@Composable
private fun BubblePopGame(
    character: CharacterProfileEntity,
    highScore: Int,
    strings: AppStrings,
    onBack: () -> Unit,
    onFinish: (Int, Int) -> Unit,
    onPlayPop: () -> Unit,
    onPlayBonk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var gameOver by remember { mutableStateOf(false) }
    var bubbles by remember { mutableStateOf<List<PopBubble>>(emptyList()) }
    var idSeq by remember { mutableIntStateOf(0) }
    var restartKey by remember { mutableIntStateOf(0) }
    var emotion by remember { mutableStateOf(CharacterEmotion.GIGGLING) }

    LaunchedEffect(restartKey) {
        score = 0
        timeLeft = 25
        gameOver = false
        bubbles = emptyList()
    }

    LaunchedEffect(restartKey, gameOver) {
        if (gameOver) return@LaunchedEffect
        var tick = 0
        while (!gameOver) {
            delay(32)
            tick++
            if (tick % 31 == 0) {
                timeLeft--
                if (timeLeft <= 0) {
                    gameOver = true
                    onFinish(score, (score / 3).coerceAtLeast(6))
                    break
                }
            }
            if (tick % 14 == 0 && bubbles.size < 14) {
                val r = Random.nextFloat()
                bubbles = bubbles + PopBubble(
                    id = ++idSeq,
                    x = Random.nextFloat() * 0.78f + 0.11f,
                    y = 1.04f,
                    speed = 0.008f + Random.nextFloat() * 0.009f,
                    isGold = r < 0.2f,
                    isBomb = r > 0.85f,
                    radiusDp = 56f + Random.nextFloat() * 20f
                )
            }
            bubbles = bubbles.mapNotNull { b ->
                val ny = b.y - b.speed
                if (ny < -0.1f) null else b.copy(y = ny)
            }
        }
    }

    GameShell(
        title = strings.gameBubbleTitle,
        score = score,
        timeLeft = timeLeft,
        gameOver = gameOver,
        highScore = maxOf(highScore, score),
        coinsEarned = (score / 3).coerceAtLeast(6),
        strings = strings,
        labelFont = labelFont,
        bgColors = listOf(Color(0xFF38B6FF), Color(0xFF8C52FF)),
        onBack = onBack,
        onReplay = { restartKey++ },
        modifier = modifier
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Custom character cheering in center background!
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(210.dp)
                    .padding(bottom = 12.dp)
            ) {
                CharacterStageView(
                    character = character,
                    emotion = emotion,
                    voiceAmplitude = 0f,
                    hygiene = 100,
                    soapLevel = 0.2f,
                    isShowering = false,
                    interactive = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            bubbles.forEach { b ->
                val bg = when {
                    b.isBomb -> Color(0xDDFF3B30)
                    b.isGold -> Color(0xEEFFC83B)
                    else -> Color(0x88FFFFFF)
                }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((b.x * wPx - b.radiusDp).roundToInt(), (b.y * hPx - b.radiusDp).roundToInt())
                        }
                        .size(b.radiusDp.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(2.5.dp, Color.White, CircleShape)
                        .clickable {
                            bubbles = bubbles.filterNot { it.id == b.id }
                            if (b.isBomb) {
                                timeLeft = (timeLeft - 2).coerceAtLeast(0)
                                emotion = CharacterEmotion.DIZZY
                                onPlayBonk()
                            } else {
                                score += if (b.isGold) 8 else 3
                                emotion = CharacterEmotion.CELEBRATE
                                onPlayPop()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            b.isBomb -> "💥"
                            b.isGold -> "⭐"
                            else -> "🫧"
                        },
                        fontSize = 26.sp
                    )
                }
            }
        }
    }
}

// === Mini-Game 3: Sky Hop ===
private data class HopPlatform(val id: Int, val x: Float, val y: Float, val width: Float = 0.24f, val hasCoin: Boolean = false)

@Composable
private fun SkyHopGame(
    character: CharacterProfileEntity,
    highScore: Int,
    strings: AppStrings,
    onBack: () -> Unit,
    onFinish: (Int, Int) -> Unit,
    onPlayCoin: () -> Unit,
    onPlayBonk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelFont = if (strings.isUrdu) UrduFontFamily else DisplayFontFamily
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.72f) }
    var vy by remember { mutableFloatStateOf(-0.032f) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }
    var restartKey by remember { mutableIntStateOf(0) }
    var platforms by remember { mutableStateOf<List<HopPlatform>>(emptyList()) }

    LaunchedEffect(restartKey) {
        playerX = 0.5f
        playerY = 0.72f
        vy = -0.032f
        score = 0
        gameOver = false
        platforms = List(7) { idx ->
            HopPlatform(
                id = idx,
                x = if (idx == 0) 0.5f else Random.nextFloat() * 0.7f + 0.15f,
                y = 0.88f - idx * 0.14f,
                hasCoin = idx > 0 && Random.nextFloat() < 0.55f
            )
        }
    }

    LaunchedEffect(restartKey, gameOver) {
        if (gameOver) return@LaunchedEffect
        var nextId = 20
        while (!gameOver) {
            delay(28)
            vy += 0.0016f
            playerY += vy

            // Platform bounce check when falling
            if (vy > 0f) {
                for (p in platforms) {
                    if (playerY in (p.y - 0.05f)..(p.y + 0.03f) && abs(playerX - p.x) < p.width * 0.72f) {
                        vy = -0.033f
                        if (p.hasCoin) {
                            score += 5
                            onPlayCoin()
                            platforms = platforms.map { if (it.id == p.id) it.copy(hasCoin = false) else it }
                        }
                    }
                }
            }

            // Camera scroll upward when player goes above midline
            if (playerY < 0.42f) {
                val shift = 0.42f - playerY
                playerY = 0.42f
                score += (shift * 40).toInt().coerceAtLeast(1)
                platforms = platforms.mapNotNull { p ->
                    val ny = p.y + shift
                    if (ny > 1.04f) null else p.copy(y = ny)
                }
                while (platforms.size < 7) {
                    val highest = platforms.minOfOrNull { it.y } ?: 0.5f
                    platforms = platforms + HopPlatform(
                        id = ++nextId,
                        x = Random.nextFloat() * 0.72f + 0.14f,
                        y = highest - 0.14f,
                        hasCoin = Random.nextFloat() < 0.6f
                    )
                }
            }

            if (playerY > 1.08f) {
                gameOver = true
                onPlayBonk()
                onFinish(score, (score / 8).coerceAtLeast(5))
            }
        }
    }

    GameShell(
        title = strings.gameHopTitle,
        score = score,
        timeLeft = null,
        gameOver = gameOver,
        highScore = maxOf(highScore, score),
        coinsEarned = (score / 8).coerceAtLeast(5),
        strings = strings,
        labelFont = labelFont,
        bgColors = listOf(Color(0xFF1B1464), Color(0xFF38B6FF)),
        onBack = onBack,
        onReplay = { restartKey++ },
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        playerX = (playerX + dragAmount.x / size.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        playerX = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (p in platforms) {
                    val pw = p.width * size.width
                    val px = p.x * size.width - pw / 2f
                    val py = p.y * size.height
                    drawRoundRect(
                        color = MintGreen,
                        topLeft = Offset(px, py),
                        size = Size(pw, 26f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.7f),
                        topLeft = Offset(px, py),
                        size = Size(pw, 26f),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(3f)
                    )
                    if (p.hasCoin) {
                        drawCircle(SunnyGold, radius = 16f, center = Offset(p.x * size.width, py - 24f))
                    }
                }
            }

            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .offset {
                        IntOffset((playerX * wPx - 110).roundToInt(), (playerY * hPx - 190).roundToInt())
                    }
            ) {
                CharacterStageView(
                    character = character,
                    emotion = if (vy < 0f) CharacterEmotion.CELEBRATE else CharacterEmotion.SURPRISED,
                    voiceAmplitude = 0f,
                    hygiene = 100,
                    soapLevel = 0f,
                    isShowering = false,
                    interactive = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun GameShell(
    title: String,
    score: Int,
    timeLeft: Int?,
    gameOver: Boolean,
    highScore: Int,
    coinsEarned: Int,
    strings: AppStrings,
    labelFont: androidx.compose.ui.text.font.FontFamily,
    bgColors: List<Color>,
    onBack: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
    ) {
        content()

        // Top Minimal Game Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 158.dp, start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xCC111629))
                    .border(1.dp, Color(0x6600E5FF), CircleShape)
                    .testTag("game_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToGames, tint = InkDark)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xCC111629),
                modifier = Modifier.border(1.dp, Color(0x6600E5FF), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "${strings.score}: $score",
                    fontFamily = labelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CoralPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            if (timeLeft != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC111629),
                    modifier = Modifier.border(1.dp, Color(0x6600E5FF), RoundedCornerShape(18.dp))
                ) {
                    Text(
                        text = "⏱ ${timeLeft}s",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (timeLeft <= 5) Color(0xFFFF3B30) else InkDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        // Game Over Card Overlay
        if (gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xF0141A2E),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0x8800E5FF), RoundedCornerShape(30.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("🏆", fontSize = 52.sp)
                        Text(strings.gameOver, fontFamily = labelFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = InkDark)
                        Text("$title • ${strings.score}: $score", fontFamily = labelFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CoralPrimary)
                        Text("${strings.best}: $highScore", fontFamily = labelFont, fontSize = 14.sp, color = Color.Gray)
                        Surface(shape = RoundedCornerShape(16.dp), color = SunnyGold.copy(alpha = 0.25f)) {
                            Text(
                                text = "${strings.coinsEarned}: +$coinsEarned 🪙",
                                fontFamily = labelFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onReplay,
                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("game_replay_button")
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.playAgain, fontFamily = labelFont, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = LavenderPurple),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(strings.backToGames, fontFamily = labelFont, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
