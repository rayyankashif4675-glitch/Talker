package com.example.ui.character

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.CharacterProfileEntity
import com.example.model.CharacterEmotion
import com.example.model.PhotoFrameStyle
import com.example.model.RenderMode
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PlasmaPink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CharacterStageView(
    character: CharacterProfileEntity,
    emotion: CharacterEmotion,
    voiceAmplitude: Float,
    hygiene: Int,
    soapLevel: Float,
    isShowering: Boolean,
    interactive: Boolean = true,
    showPedestal: Boolean = true,
    handWaveSide: Int = 0, // -1 left, 1 right, 0 default
    contentDescriptionText: String = "Interactive 3D talking character",
    onTapHead: () -> Unit = {},
    onTapHand: (side: Int) -> Unit = {},
    onTapBelly: () -> Unit = {},
    onTapFeet: () -> Unit = {},
    onDoubleTap: () -> Unit = {},
    onPetHead: () -> Unit = {},
    onScrubAt: (nx: Float, ny: Float) -> Unit = { _, _ -> },
    scrubMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "char_motion")
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (emotion == CharacterEmotion.SLEEPING) 3400 else 2200,
                easing = LinearEasing
            )
        ),
        label = "breath"
    )
    val spinPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = LinearEasing)),
        label = "spin"
    )
    val fastWobble by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )
    val limbBeat by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(290, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "limbBeat"
    )

    // Natural periodic eye blink (smooth close & reopen every ~2.8 - 4.8s)
    val blinkAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2600L, 4800L))
            blinkAnim.animateTo(1f, tween(80, easing = FastOutSlowInEasing))
            delay(45)
            blinkAnim.animateTo(0f, tween(110, easing = FastOutSlowInEasing))
        }
    }
    val blinkAmount = blinkAnim.value

    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }

    val targetTiltX by animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "tiltX"
    )
    val targetTiltY by animateFloatAsState(
        targetValue = dragTiltY,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "tiltY"
    )

    val jumpOffsetTarget = when (emotion) {
        CharacterEmotion.SURPRISED -> -48f
        CharacterEmotion.CELEBRATE -> -36f + limbBeat * -20f
        CharacterEmotion.SPICY -> -28f + limbBeat * -16f
        CharacterEmotion.HAPPY -> -14f
        CharacterEmotion.GIGGLING -> -10f + fastWobble * -6f
        CharacterEmotion.TALKING -> -voiceAmplitude * 14f
        else -> sin(breathPhase) * -4f
    }
    val jumpOffset by animateFloatAsState(
        targetValue = jumpOffsetTarget,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "jump"
    )

    val rotZTarget = when (emotion) {
        CharacterEmotion.DIZZY -> fastWobble * 6f
        CharacterEmotion.GIGGLING -> fastWobble * 3.5f
        CharacterEmotion.WAVE -> if (handWaveSide < 0) 4.5f else -4.5f
        CharacterEmotion.FREEZING -> fastWobble * 3.8f
        CharacterEmotion.PRANK -> fastWobble * 5f
        CharacterEmotion.CELEBRATE -> limbBeat * 5.5f
        CharacterEmotion.SHOWERING -> fastWobble * 2.5f
        else -> sin(breathPhase) * 1.1f
    }
    val rotZ by animateFloatAsState(
        targetValue = rotZTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "rotZ"
    )

    val celebrateSpin by animateFloatAsState(
        targetValue = if (emotion == CharacterEmotion.CELEBRATE) 14f * limbBeat else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "celebrateSpin"
    )

    val voiceBounce = if (emotion == CharacterEmotion.TALKING) voiceAmplitude * 0.065f else 0f
    val squashX = when (emotion) {
        CharacterEmotion.GIGGLING -> 1f + fastWobble * 0.038f
        CharacterEmotion.TALKING -> 1f + voiceBounce * 0.35f
        CharacterEmotion.EATING -> 1f + sin(breathPhase * 7f) * 0.03f
        CharacterEmotion.SURPRISED -> 0.96f
        else -> 1f - sin(breathPhase) * 0.012f
    }
    val squashY = when (emotion) {
        CharacterEmotion.SURPRISED, CharacterEmotion.CELEBRATE -> 1.045f
        CharacterEmotion.TALKING -> 1f + voiceBounce * 0.65f
        CharacterEmotion.SLEEPING -> 0.98f + sin(breathPhase) * 0.025f
        CharacterEmotion.DIZZY -> 0.97f
        else -> 1f + sin(breathPhase) * 0.018f
    }

    // === Articulated Hand / Foot / Head / Tail Target Angles ===
    val targetHeadRot = when (emotion) {
        CharacterEmotion.DIZZY -> fastWobble * 16f
        CharacterEmotion.LISTENING -> 11f + sin(breathPhase * 2f) * 2.5f
        CharacterEmotion.WAVE -> if (handWaveSide < 0) -10f else 10f
        CharacterEmotion.HAPPY -> sin(breathPhase * 3f) * 7f
        CharacterEmotion.GIGGLING -> fastWobble * 11f
        CharacterEmotion.CELEBRATE -> limbBeat * 10f
        CharacterEmotion.TALKING -> sin(breathPhase * 5f) * (5f + voiceAmplitude * 8f)
        CharacterEmotion.SURPRISED -> -9f
        CharacterEmotion.EATING -> sin(breathPhase * 8f) * 5.5f
        CharacterEmotion.SPICY -> fastWobble * 12f
        CharacterEmotion.FREEZING -> fastWobble * 7f
        CharacterEmotion.SLEEPING -> 14f + sin(breathPhase) * 3f
        CharacterEmotion.PRANK -> -8f + fastWobble * 5f
        else -> sin(breathPhase) * 2.4f
    }
    val targetHeadDropY = when (emotion) {
        CharacterEmotion.TALKING -> voiceAmplitude * -6f
        CharacterEmotion.EATING -> (sin(breathPhase * 8f) * 4f)
        CharacterEmotion.SLEEPING -> 5f
        CharacterEmotion.SURPRISED -> -8f
        else -> sin(breathPhase) * 2.2f
    }

    val targetLeftArmRot = when (emotion) {
        CharacterEmotion.WAVE -> if (handWaveSide <= -1) 54f + fastWobble * 22f else 8f + sin(breathPhase * 2f) * 4f
        CharacterEmotion.CELEBRATE -> 46f + limbBeat * 24f
        CharacterEmotion.SURPRISED -> 42f + fastWobble * 8f
        CharacterEmotion.GIGGLING -> -16f + fastWobble * 14f
        CharacterEmotion.DIZZY -> 22f + fastWobble * 18f
        CharacterEmotion.SPICY -> 38f + fastWobble * 20f
        CharacterEmotion.FREEZING -> -14f + fastWobble * 10f
        CharacterEmotion.TALKING -> 10f + voiceAmplitude * 24f + sin(breathPhase * 4f) * 6f
        CharacterEmotion.LISTENING -> 6f + sin(breathPhase) * 3f
        CharacterEmotion.PRANK -> 28f + limbBeat * 14f
        CharacterEmotion.SLEEPING -> -4f
        else -> sin(breathPhase) * 3.8f
    }
    val targetRightArmRot = when (emotion) {
        CharacterEmotion.WAVE -> if (handWaveSide >= 0) -54f - fastWobble * 22f else -8f - sin(breathPhase * 2f) * 4f
        CharacterEmotion.CELEBRATE -> -46f - limbBeat * 24f
        CharacterEmotion.SURPRISED -> -42f - fastWobble * 8f
        CharacterEmotion.EATING -> -34f + sin(breathPhase * 8f) * 18f
        CharacterEmotion.GIGGLING -> 16f - fastWobble * 14f
        CharacterEmotion.DIZZY -> -22f - fastWobble * 18f
        CharacterEmotion.SPICY -> -38f - fastWobble * 20f
        CharacterEmotion.FREEZING -> 14f - fastWobble * 10f
        CharacterEmotion.TALKING -> -10f - voiceAmplitude * 24f - sin(breathPhase * 4f) * 6f
        CharacterEmotion.PRANK -> -18f - limbBeat * 10f
        CharacterEmotion.SLEEPING -> 4f
        else -> -sin(breathPhase) * 3.8f
    }

    val targetLeftLegRot = when (emotion) {
        CharacterEmotion.CELEBRATE -> 16f * limbBeat + 4f
        CharacterEmotion.SURPRISED -> 20f
        CharacterEmotion.GIGGLING -> 12f * fastWobble + 6f
        CharacterEmotion.SPICY -> 16f * limbBeat + 8f
        CharacterEmotion.FREEZING -> fastWobble * 5.5f
        CharacterEmotion.PRANK -> 14f * (limbBeat.coerceAtLeast(0f))
        CharacterEmotion.DIZZY -> fastWobble * 8f
        CharacterEmotion.TALKING -> sin(breathPhase * 3f) * (3f + voiceAmplitude * 5f)
        CharacterEmotion.HAPPY, CharacterEmotion.WAVE -> 6f * limbBeat.coerceAtLeast(0f)
        else -> (sin(breathPhase * 1.5f).coerceAtLeast(0f)) * 2.6f
    }
    val targetRightLegRot = when (emotion) {
        CharacterEmotion.CELEBRATE -> -16f * limbBeat - 4f
        CharacterEmotion.SURPRISED -> -20f
        CharacterEmotion.GIGGLING -> -12f * fastWobble - 6f
        CharacterEmotion.SPICY -> -16f * limbBeat - 8f
        CharacterEmotion.FREEZING -> -fastWobble * 5.5f
        CharacterEmotion.PRANK -> -10f * ((-limbBeat).coerceAtLeast(0f))
        CharacterEmotion.DIZZY -> -fastWobble * 8f
        CharacterEmotion.TALKING -> -sin(breathPhase * 3f) * (3f + voiceAmplitude * 5f)
        CharacterEmotion.HAPPY, CharacterEmotion.WAVE -> -6f * ((-limbBeat).coerceAtLeast(0f))
        else -> (sin(breathPhase * 1.5f + PI.toFloat()).coerceAtLeast(0f)) * -2.6f
    }

    val targetTailWag = when (emotion) {
        CharacterEmotion.HAPPY, CharacterEmotion.WAVE, CharacterEmotion.CELEBRATE, CharacterEmotion.GIGGLING -> limbBeat * 15f
        CharacterEmotion.TALKING -> sin(breathPhase * 4f) * (8f + voiceAmplitude * 10f)
        CharacterEmotion.SPICY -> fastWobble * 18f
        CharacterEmotion.SLEEPING -> sin(breathPhase) * 2.5f
        else -> sin(breathPhase * 1.8f) * 6.5f
    }

    val headRot by animateFloatAsState(targetHeadRot, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow), label = "headRot")
    val headDropY by animateFloatAsState(targetHeadDropY, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium), label = "headDropY")
    val leftArmRot by animateFloatAsState(targetLeftArmRot, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium), label = "leftArmRot")
    val rightArmRot by animateFloatAsState(targetRightArmRot, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium), label = "rightArmRot")
    val leftLegRot by animateFloatAsState(targetLeftLegRot, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium), label = "leftLegRot")
    val rightLegRot by animateFloatAsState(targetRightLegRot, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium), label = "rightLegRot")
    val tailWag by animateFloatAsState(targetTailWag, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow), label = "tailWag")

    val auraColor = when (emotion) {
        CharacterEmotion.TALKING -> CyberCyan
        CharacterEmotion.LISTENING -> NeonMint
        CharacterEmotion.SPICY -> Color(0xFFFF453A)
        CharacterEmotion.FREEZING -> Color(0xFF4CC9F0)
        CharacterEmotion.SLEEPING -> HyperViolet
        CharacterEmotion.CELEBRATE, CharacterEmotion.HAPPY -> CyberGold
        CharacterEmotion.GIGGLING -> PlasmaPink
        else -> CyberCyan
    }

    val renderMode = runCatching { RenderMode.valueOf(character.renderMode) }.getOrDefault(RenderMode.PRESET_3D)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .semantics { contentDescription = contentDescriptionText }
            .then(
                if (interactive) {
                    Modifier
                        .pointerInput(scrubMode) {
                            detectTapGestures(
                                onDoubleTap = { onDoubleTap() },
                                onTap = { pos ->
                                    val nx = pos.x / size.width.coerceAtLeast(1)
                                    val ny = pos.y / size.height.coerceAtLeast(1)
                                    when {
                                        ny < 0.37f -> onTapHead()
                                        ny < 0.72f && nx < 0.33f -> onTapHand(-1)
                                        ny < 0.72f && nx > 0.67f -> onTapHand(1)
                                        ny < 0.72f -> onTapBelly()
                                        else -> onTapFeet()
                                    }
                                }
                            )
                        }
                        .pointerInput(scrubMode) {
                            detectDragGestures(
                                onDragEnd = {
                                    dragTiltX = 0f
                                    dragTiltY = 0f
                                },
                                onDragCancel = {
                                    dragTiltX = 0f
                                    dragTiltY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    if (scrubMode) {
                                        onScrubAt(nx, ny)
                                    } else {
                                        dragTiltY = (dragTiltY + dragAmount.x * 0.28f).coerceIn(-24f, 24f)
                                        dragTiltX = (dragTiltX - dragAmount.y * 0.16f).coerceIn(-16f, 16f)
                                        if (ny < 0.38f && kotlin.math.abs(dragAmount.x) > 4f) {
                                            onPetHead()
                                        }
                                    }
                                }
                            )
                        }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        val stageW = maxWidth
        val stageH = maxHeight
        val charSize = minOf(stageW * 0.94f, stageH * 0.95f)

        // Futuristic Animated Holographic Floor Pedestal
        if (showPedestal) {
            Canvas(
                modifier = Modifier
                    .size(width = charSize * 0.88f, height = charSize * 0.24f)
                    .offset(y = (-charSize * 0.01f))
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val pulse = 1f + sin(breathPhase) * 0.05f + voiceAmplitude * 0.14f

                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.48f), auraColor.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.width * 0.50f * pulse
                    ),
                    topLeft = Offset(cx - size.width * 0.48f * pulse, cy - size.height * 0.46f * pulse),
                    size = Size(size.width * 0.96f * pulse, size.height * 0.92f * pulse)
                )
                drawOval(
                    brush = Brush.sweepGradient(listOf(CyberCyan, HyperViolet, PlasmaPink, CyberCyan), center = Offset(cx, cy)),
                    topLeft = Offset(cx - size.width * 0.36f, cy - size.height * 0.28f),
                    size = Size(size.width * 0.72f, size.height * 0.56f),
                    style = Stroke(width = 4.5f)
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.85f),
                    startAngle = spinPhase,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cx - size.width * 0.41f, cy - size.height * 0.34f),
                    size = Size(size.width * 0.82f, size.height * 0.68f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = auraColor,
                    startAngle = spinPhase + 180f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cx - size.width * 0.41f, cy - size.height * 0.34f),
                    size = Size(size.width * 0.82f, size.height * 0.68f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
                val shadowScale = (1f + jumpOffset / 180f).coerceIn(0.45f, 1.05f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA02040A), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.width * 0.28f * shadowScale
                    ),
                    topLeft = Offset(cx - size.width * 0.26f * shadowScale, cy - size.height * 0.16f * shadowScale),
                    size = Size(size.width * 0.52f * shadowScale, size.height * 0.32f * shadowScale)
                )
            }
        }

        // Dynamic Voice / Listening Shockwave Rings Behind Character
        if (emotion == CharacterEmotion.TALKING || emotion == CharacterEmotion.LISTENING) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.44f)
                val baseR = size.minDimension * 0.28f
                for (i in 0..2) {
                    val waveR = baseR + i * 38f + voiceAmplitude * 68f + ((spinPhase / 360f) * 32f)
                    drawCircle(
                        color = auraColor.copy(alpha = (0.45f - i * 0.12f).coerceAtLeast(0.08f)),
                        radius = waveR,
                        center = center,
                        style = Stroke(width = 3.5f)
                    )
                }
            }
        }

        // 3D-Transformed Animated Character Container
        Box(
            modifier = Modifier
                .size(width = charSize, height = charSize * 1.06f)
                .offset(y = (jumpOffset - 18f).dp)
                .graphicsLayer {
                    scaleX = squashX
                    scaleY = squashY
                    rotationZ = rotZ
                    rotationY = targetTiltY + celebrateSpin
                    rotationX = targetTiltX
                    cameraDistance = 14f * density.density
                    transformOrigin = TransformOrigin(0.5f, 0.92f)
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            val tintMatrix = when (emotion) {
                CharacterEmotion.SPICY -> ColorMatrix().apply { setToScale(1.30f, 0.78f, 0.76f, 1f) }
                CharacterEmotion.FREEZING -> ColorMatrix().apply { setToScale(0.78f, 1.06f, 1.32f, 1f) }
                CharacterEmotion.SLEEPING -> ColorMatrix().apply { setToScale(0.68f, 0.66f, 0.88f, 1f) }
                else -> null
            }
            val tintFilter = tintMatrix?.let { ColorFilter.colorMatrix(it) }

            val aiBitmap by produceState<ImageBitmap?>(initialValue = null, character.photoPath, renderMode) {
                value = if (renderMode == RenderMode.AI_3D && !character.photoPath.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        val f = File(character.photoPath)
                        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                    }
                } else null
            }

            if (renderMode == RenderMode.PHOTO_FULL && !character.photoPath.isNullOrBlank()) {
                val file = remember(character.photoPath) { File(character.photoPath) }
                val frameStyle = runCatching { PhotoFrameStyle.valueOf(character.photoFrameStyle) }
                    .getOrDefault(PhotoFrameStyle.STANDEE_CARD)
                val shape = when (frameStyle) {
                    PhotoFrameStyle.STANDEE_CARD -> RoundedCornerShape(36.dp)
                    PhotoFrameStyle.SOFT_OVAL -> GenericShape { size, _ ->
                        addOval(Rect(0f, 0f, size.width, size.height))
                    }
                    PhotoFrameStyle.CIRCLE_BADGE -> CircleShape
                }
                if (file.exists()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.84f)
                            .align(Alignment.Center)
                            .shadow(20.dp, shape, ambientColor = auraColor, spotColor = auraColor)
                            .clip(shape)
                            .border(3.5.dp, Brush.linearGradient(listOf(auraColor, HyperViolet)), shape)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(file),
                            contentDescription = character.name,
                            contentScale = ContentScale.Crop,
                            colorFilter = tintFilter,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val z = character.photoZoom.coerceIn(0.8f, 2.2f)
                                    scaleX = z
                                    scaleY = z
                                    translationX = character.photoOffsetX * size.width * 0.35f
                                    translationY = character.photoOffsetY * size.height * 0.35f
                                }
                        )
                    }
                }
            } else {
                // === ARTICULATED 7-PART 3D RIG (PRESET_3D & AI_3D) ===
                val presetResId = when (character.presetAssetKey) {
                    "dog_3d" -> R.drawable.img_char_dog_3d
                    "fox_3d" -> R.drawable.img_char_fox_3d
                    else -> R.drawable.img_char_cat_3d
                }
                val presetBitmap = ImageBitmap.imageResource(id = presetResId)
                val useAi = renderMode == RenderMode.AI_3D && aiBitmap != null
                val bitmap = if (useAi) aiBitmap!! else presetBitmap
                val rig = remember(character.presetAssetKey, useAi) {
                    CharacterRigs.forPreset(character.presetAssetKey, isAi3D = useAi)
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padH = size.width * 0.04f
                    val padV = size.height * 0.02f
                    val availW = (size.width - padH * 2f).coerceAtLeast(1f)
                    val availH = (size.height - padV * 2f).coerceAtLeast(1f)
                    val imgAspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
                    val boxAspect = availW / availH

                    val fitW: Float
                    val fitH: Float
                    if (imgAspect > boxAspect) {
                        fitW = availW
                        fitH = availW / imgAspect
                    } else {
                        fitH = availH
                        fitW = availH * imgAspect
                    }
                    val zoom = if (useAi) character.photoZoom.coerceIn(0.85f, 1.5f) else 1f
                    val drawW = fitW * zoom
                    val drawH = fitH * zoom
                    val drawX = (size.width - drawW) * 0.5f + if (useAi) character.photoOffsetX * size.width * 0.16f else 0f
                    val drawY = size.height - padV - drawH + if (useAi) character.photoOffsetY * size.height * 0.16f else 0f
                    val dstOrigin = Offset(drawX, drawY)
                    val dstSize = Size(drawW, drawH)

                    val headPivotPx = Offset(drawX + rig.neckPivot.x * drawW, drawY + rig.neckPivot.y * drawH)
                    val leftShoulderPx = Offset(drawX + rig.leftShoulderPivot.x * drawW, drawY + rig.leftShoulderPivot.y * drawH)
                    val rightShoulderPx = Offset(drawX + rig.rightShoulderPivot.x * drawW, drawY + rig.rightShoulderPivot.y * drawH)
                    val leftHipPx = Offset(drawX + rig.leftHipPivot.x * drawW, drawY + rig.leftHipPivot.y * drawH)
                    val rightHipPx = Offset(drawX + rig.rightHipPivot.x * drawW, drawY + rig.rightHipPivot.y * drawH)
                    val tailPivotPx = Offset(drawX + rig.tailPivot.x * drawW, drawY + rig.tailPivot.y * drawH)

                    // 1. Tail (wagging back layer)
                    rig.tailRect?.let { tail ->
                        withTransform({
                            rotate(degrees = tailWag, pivot = tailPivotPx)
                        }) {
                            drawSubRegion(bitmap, tail, dstOrigin, dstSize, tintFilter)
                        }
                    }

                    // 2. Left & Right Legs + Feet (hip pivots with lift + stomp!)
                    val leftLegLift = when (emotion) {
                        CharacterEmotion.CELEBRATE -> -drawH * 0.022f * limbBeat.coerceAtLeast(0f)
                        CharacterEmotion.SURPRISED -> -drawH * 0.032f
                        CharacterEmotion.GIGGLING -> -drawH * 0.016f * fastWobble.coerceAtLeast(0f)
                        CharacterEmotion.SPICY -> -drawH * 0.026f * limbBeat.coerceAtLeast(0f)
                        CharacterEmotion.PRANK -> -drawH * 0.025f * limbBeat.coerceAtLeast(0f)
                        else -> 0f
                    }
                    val rightLegLift = when (emotion) {
                        CharacterEmotion.CELEBRATE -> -drawH * 0.022f * (-limbBeat).coerceAtLeast(0f)
                        CharacterEmotion.SURPRISED -> -drawH * 0.032f
                        CharacterEmotion.GIGGLING -> -drawH * 0.016f * (-fastWobble).coerceAtLeast(0f)
                        CharacterEmotion.SPICY -> -drawH * 0.026f * (-limbBeat).coerceAtLeast(0f)
                        else -> 0f
                    }

                    withTransform({
                        translate(top = leftLegLift)
                        rotate(degrees = leftLegRot, pivot = leftHipPx)
                    }) {
                        drawSubRegion(bitmap, rig.leftLegRect, dstOrigin, dstSize, tintFilter)
                    }
                    withTransform({
                        translate(top = rightLegLift)
                        rotate(degrees = rightLegRot, pivot = rightHipPx)
                    }) {
                        drawSubRegion(bitmap, rig.rightLegRect, dstOrigin, dstSize, tintFilter)
                    }

                    // 3. Torso (breathing center anchor)
                    val torsoBreathScale = 1f + sin(breathPhase) * 0.012f + (if (emotion == CharacterEmotion.TALKING) voiceAmplitude * 0.025f else 0f)
                    withTransform({
                        scale(
                            scaleX = torsoBreathScale,
                            scaleY = 1f + sin(breathPhase) * 0.016f,
                            pivot = Offset(drawX + rig.torsoRect.centerX * drawW, drawY + rig.torsoRect.bottom * drawH)
                        )
                    }) {
                        drawSubRegion(bitmap, rig.torsoRect, dstOrigin, dstSize, tintFilter)
                    }

                    // 4. Left & Right Arms / Hands (articulated shoulder pivots!)
                    val leftArmLift = when (emotion) {
                        CharacterEmotion.WAVE -> if (handWaveSide <= -1) -drawH * 0.025f else 0f
                        CharacterEmotion.CELEBRATE -> -drawH * 0.024f
                        CharacterEmotion.SURPRISED -> -drawH * 0.020f
                        else -> 0f
                    }
                    val rightArmLift = when (emotion) {
                        CharacterEmotion.WAVE -> if (handWaveSide >= 0) -drawH * 0.025f else 0f
                        CharacterEmotion.CELEBRATE -> -drawH * 0.024f
                        CharacterEmotion.SURPRISED -> -drawH * 0.020f
                        CharacterEmotion.EATING -> -drawH * 0.022f
                        else -> 0f
                    }

                    val armRotClamp = if (rig.pawsInFrontOfTorso) 0.42f else 1f
                    withTransform({
                        translate(top = leftArmLift)
                        rotate(degrees = leftArmRot * armRotClamp, pivot = leftShoulderPx)
                    }) {
                        drawSubRegionRounded(bitmap, rig.leftArmRect, dstOrigin, dstSize, tintFilter, softOval = rig.pawsInFrontOfTorso)
                    }
                    withTransform({
                        translate(top = rightArmLift)
                        rotate(degrees = rightArmRot * armRotClamp, pivot = rightShoulderPx)
                    }) {
                        drawSubRegionRounded(bitmap, rig.rightArmRect, dstOrigin, dstSize, tintFilter, softOval = rig.pawsInFrontOfTorso)
                    }

                    // 5. Head + Face Expressions + Hat + Glasses (all unified inside Head transform!)
                    withTransform({
                        translate(top = headDropY)
                        rotate(degrees = headRot, pivot = headPivotPx)
                    }) {
                        drawSubRegion(bitmap, rig.headRect, dstOrigin, dstSize, tintFilter)

                        drawFaceExpressionOverlay(
                            rig = rig,
                            dstOffset = dstOrigin,
                            dstSize = dstSize,
                            emotion = emotion,
                            voiceAmplitude = voiceAmplitude,
                            blinkAmount = blinkAmount,
                            breathPhase = breathPhase,
                            fastWobble = fastWobble,
                            spinPhase = spinPhase,
                            skipMouthMaskForAi = useAi
                        )

                        // Wearable Hat aligned right to the character's head crown
                        val hatX = drawX + rig.hatCenter.x * drawW
                        val hatY = drawY + (rig.hatCenter.y + character.accessoryOffsetY * 0.14f) * drawH
                        val headR = drawW * rig.hatWidthRatio
                        drawHat(character.hatId, hatX, hatY, headR, Color(character.outfitColorHex))

                        // Wearable Glasses aligned right to the character's eyes!
                        if (character.glassesId != "glasses_none") {
                            val gx = drawX + ((rig.leftEyeCenter.x + rig.rightEyeCenter.x) * 0.5f) * drawW
                            val gy = drawY + (rig.glassesCenterY + character.accessoryOffsetY * 0.14f) * drawH
                            drawGlasses(character.glassesId, gx, gy, drawW * rig.glassesWidthRatio)
                        }
                    }

                    // 6. Stage FX Overlays (Hygiene Dirt, Soap Foam, Shower, Dizzy Stars, Sleep Zzz)
                    val fxCx = drawX + rig.neckPivot.x * drawW
                    val fxHeadR = drawW * 0.22f

                    if (hygiene < 60) {
                        val dirtAlpha = ((60 - hygiene) / 50f).coerceIn(0.18f, 0.65f)
                        val mud = Color(0xFF5D4037).copy(alpha = dirtAlpha)
                        drawCircle(mud, fxHeadR * 0.16f, Offset(fxCx - fxHeadR * 0.48f, drawY + drawH * 0.48f))
                        drawCircle(mud, fxHeadR * 0.13f, Offset(fxCx + fxHeadR * 0.42f, drawY + drawH * 0.56f))
                        drawCircle(mud, fxHeadR * 0.18f, Offset(fxCx - fxHeadR * 0.14f, drawY + drawH * 0.68f))
                    }

                    if (soapLevel > 0.04f) {
                        val count = (soapLevel * 20).toInt().coerceAtLeast(3)
                        for (i in 0 until count) {
                            val angle = i * 2.39996f
                            val dist = fxHeadR * 1.35f * ((i % 5) / 5f + 0.18f)
                            val bx = fxCx + cos(angle) * dist
                            val by = drawY + drawH * 0.48f + sin(angle) * dist
                            val br = fxHeadR * (0.10f + (i % 3) * 0.045f)
                            drawCircle(Color.White.copy(alpha = 0.85f), radius = br, center = Offset(bx, by))
                            drawCircle(CyberCyan.copy(alpha = 0.65f), radius = br, center = Offset(bx, by), style = Stroke(2f))
                        }
                    }

                    if (isShowering) {
                        val offset = (spinPhase / 360f) * size.height
                        for (i in 0 until 16) {
                            val sx = size.width * (0.12f + i * 0.05f)
                            val sy = ((offset * 1.9f + i * 87f) % size.height)
                            drawLine(
                                color = Color(0xCC70E8FF),
                                start = Offset(sx, sy),
                                end = Offset(sx - 5f, sy + 44f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    if (emotion == CharacterEmotion.DIZZY) {
                        for (i in 0 until 3) {
                            val ang = (spinPhase + i * 120f) * (PI / 180.0)
                            val sx = fxCx + (cos(ang) * fxHeadR * 1.15f).toFloat()
                            val sy = drawY + drawH * 0.06f + (sin(ang) * fxHeadR * 0.24f).toFloat()
                            drawStarShape(sx, sy, 20f, CyberGold)
                        }
                    }

                    if (emotion == CharacterEmotion.SLEEPING) {
                        val drift = (sin(breathPhase) + 1f) / 2f
                        val c = Color(0xFFCBB2FF).copy(alpha = 0.92f)
                        for (i in 0..2) {
                            val zx = fxCx + fxHeadR * 0.8f + i * 24f
                            val zy = drawY + drawH * 0.16f - i * 30f - drift * 22f
                            val s = 14f + i * 6f
                            val p = Path().apply {
                                moveTo(zx, zy)
                                lineTo(zx + s, zy)
                                lineTo(zx, zy + s)
                                lineTo(zx + s, zy + s)
                            }
                            drawPath(p, color = c, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSubRegion(
    bitmap: ImageBitmap,
    region: NormRect,
    dstOrigin: Offset,
    dstSize: Size,
    colorFilter: ColorFilter?
) {
    val srcX = (region.left * bitmap.width).roundToInt().coerceIn(0, bitmap.width - 1)
    val srcY = (region.top * bitmap.height).roundToInt().coerceIn(0, bitmap.height - 1)
    val srcW = ((region.right - region.left) * bitmap.width).roundToInt().coerceIn(1, bitmap.width - srcX)
    val srcH = ((region.bottom - region.top) * bitmap.height).roundToInt().coerceIn(1, bitmap.height - srcY)

    val dstX = (dstOrigin.x + region.left * dstSize.width).roundToInt()
    val dstY = (dstOrigin.y + region.top * dstSize.height).roundToInt()
    val dstW = ((region.right - region.left) * dstSize.width).roundToInt().coerceAtLeast(1)
    val dstH = ((region.bottom - region.top) * dstSize.height).roundToInt().coerceAtLeast(1)

    drawImage(
        image = bitmap,
        srcOffset = IntOffset(srcX, srcY),
        srcSize = IntSize(srcW, srcH),
        dstOffset = IntOffset(dstX, dstY),
        dstSize = IntSize(dstW, dstH),
        colorFilter = colorFilter
    )
}

private fun DrawScope.drawSubRegionRounded(
    bitmap: ImageBitmap,
    region: NormRect,
    dstOrigin: Offset,
    dstSize: Size,
    colorFilter: ColorFilter?,
    softOval: Boolean
) {
    if (!softOval) {
        drawSubRegion(bitmap, region, dstOrigin, dstSize, colorFilter)
        return
    }
    val dstX = dstOrigin.x + region.left * dstSize.width
    val dstY = dstOrigin.y + region.top * dstSize.height
    val dstW = (region.right - region.left) * dstSize.width
    val dstH = (region.bottom - region.top) * dstSize.height
    val clip = Path().apply {
        addOval(Rect(dstX, dstY, dstX + dstW, dstY + dstH))
    }
    clipPath(clip) {
        drawSubRegion(bitmap, region, dstOrigin, dstSize, colorFilter)
    }
}

private fun DrawScope.drawHat(hatId: String, cx: Float, y: Float, headR: Float, accentColor: Color) {
    when (hatId) {
        "hat_cap" -> {
            drawArc(Color(0xFF00A8CC), 180f, 180f, true, Offset(cx - headR * 0.9f, y - headR * 0.4f), Size(headR * 1.8f, headR * 1.2f))
            drawRoundRect(Color(0xFF0F2547), Offset(cx - headR * 0.1f, y + headR * 0.1f), Size(headR * 1.15f, headR * 0.2f), CornerRadius(18f, 18f))
        }
        "hat_crown" -> {
            val crownPath = Path().apply {
                moveTo(cx - headR * 0.65f, y + headR * 0.15f)
                lineTo(cx - headR * 0.76f, y - headR * 0.56f)
                lineTo(cx - headR * 0.26f, y - headR * 0.18f)
                lineTo(cx, y - headR * 0.74f)
                lineTo(cx + headR * 0.26f, y - headR * 0.18f)
                lineTo(cx + headR * 0.76f, y - headR * 0.56f)
                lineTo(cx + headR * 0.65f, y + headR * 0.15f)
                close()
            }
            drawPath(crownPath, Brush.verticalGradient(listOf(Color(0xFFFFE566), Color(0xFFD99A00))))
            drawCircle(CyberCyan, radius = headR * 0.09f, center = Offset(cx, y - headR * 0.08f))
            drawCircle(PlasmaPink, radius = headR * 0.07f, center = Offset(cx - headR * 0.36f, y - headR * 0.06f))
            drawCircle(NeonMint, radius = headR * 0.07f, center = Offset(cx + headR * 0.36f, y - headR * 0.06f))
        }
        "hat_wizard" -> {
            val cone = Path().apply {
                moveTo(cx - headR * 0.78f, y + headR * 0.12f)
                lineTo(cx + headR * 0.12f, y - headR * 1.15f)
                lineTo(cx + headR * 0.78f, y + headR * 0.12f)
                close()
            }
            drawPath(cone, Brush.verticalGradient(listOf(HyperViolet, Color(0xFF2D1065))))
            drawOval(Color(0xFF4A1B9A), Offset(cx - headR * 1.04f, y - headR * 0.06f), Size(headR * 2.08f, headR * 0.34f))
            drawStarShape(cx + headR * 0.06f, y - headR * 0.42f, headR * 0.18f, CyberGold)
        }
        "hat_party" -> {
            val cone = Path().apply {
                moveTo(cx - headR * 0.46f, y + headR * 0.16f)
                lineTo(cx, y - headR * 0.88f)
                lineTo(cx + headR * 0.46f, y + headR * 0.16f)
                close()
            }
            drawPath(cone, Brush.verticalGradient(listOf(PlasmaPink, CyberGold)))
            drawCircle(CyberCyan, radius = headR * 0.14f, center = Offset(cx, y - headR * 0.90f))
        }
        "hat_beanie" -> {
            drawArc(accentColor, 180f, 180f, true, Offset(cx - headR * 0.92f, y - headR * 0.46f), Size(headR * 1.84f, headR * 1.28f))
            drawCircle(Color.White, radius = headR * 0.16f, center = Offset(cx, y - headR * 0.52f))
        }
    }
}

private fun DrawScope.drawGlasses(glassesId: String, cx: Float, cy: Float, headR: Float) {
    val lensW = headR * 0.56f
    val lensH = headR * 0.40f
    val gap = headR * 0.10f
    when (glassesId) {
        "glasses_shades" -> {
            drawRoundRect(Color(0xE80A0E17), Offset(cx - gap - lensW, cy - lensH / 2f), Size(lensW, lensH), CornerRadius(18f, 18f))
            drawRoundRect(Color(0xE80A0E17), Offset(cx + gap, cy - lensH / 2f), Size(lensW, lensH), CornerRadius(18f, 18f))
            drawRoundRect(CyberCyan.copy(alpha = 0.7f), Offset(cx - gap - lensW, cy - lensH / 2f), Size(lensW, lensH), CornerRadius(18f, 18f), style = Stroke(3f))
            drawRoundRect(CyberCyan.copy(alpha = 0.7f), Offset(cx + gap, cy - lensH / 2f), Size(lensW, lensH), CornerRadius(18f, 18f), style = Stroke(3f))
            drawLine(CyberCyan, Offset(cx - gap, cy - lensH * 0.15f), Offset(cx + gap, cy - lensH * 0.15f), 6f)
        }
        "glasses_round" -> {
            drawCircle(CyberGold, radius = headR * 0.27f, center = Offset(cx - headR * 0.35f, cy), style = Stroke(7f))
            drawCircle(CyberGold, radius = headR * 0.27f, center = Offset(cx + headR * 0.35f, cy), style = Stroke(7f))
            drawLine(CyberGold, Offset(cx - headR * 0.08f, cy), Offset(cx + headR * 0.08f, cy), 7f)
        }
        "glasses_star" -> {
            drawStarShape(cx - headR * 0.35f, cy, headR * 0.28f, PlasmaPink)
            drawStarShape(cx + headR * 0.35f, cy, headR * 0.28f, PlasmaPink)
            drawLine(CyberGold, Offset(cx - headR * 0.09f, cy), Offset(cx + headR * 0.09f, cy), 6f)
        }
        "glasses_vr" -> {
            drawRoundRect(
                Brush.horizontalGradient(listOf(CyberCyan, HyperViolet, PlasmaPink)),
                Offset(cx - headR * 0.78f, cy - lensH * 0.56f),
                Size(headR * 1.56f, lensH * 1.12f),
                CornerRadius(24f, 24f)
            )
            drawRoundRect(
                Color.White,
                Offset(cx - headR * 0.78f, cy - lensH * 0.56f),
                Size(headR * 1.56f, lensH * 1.12f),
                CornerRadius(24f, 24f),
                style = Stroke(5f)
            )
        }
    }
}

private fun DrawScope.drawStarShape(cx: Float, cy: Float, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.44f
        val ang = (-PI / 2.0) + i * (PI / 5.0)
        val px = cx + (cos(ang) * r).toFloat()
        val py = cy + (sin(ang) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}
