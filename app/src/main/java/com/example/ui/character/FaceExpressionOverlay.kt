package com.example.ui.character

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.CharacterEmotion
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PlasmaPink
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws animated, interaction-reactive facial expressions directly on top of the character's head
 * inside the Head transform so eyes, eyelids, eyebrows, blush cheeks, and lip-sync mouth always
 * move seamlessly with head tilts, nods, and wobbles.
 */
fun DrawScope.drawFaceExpressionOverlay(
    rig: CharacterRigSpec,
    dstOffset: Offset,
    dstSize: Size,
    emotion: CharacterEmotion,
    voiceAmplitude: Float,
    blinkAmount: Float,      // 0 = open, 1 = fully closed blink
    breathPhase: Float,
    fastWobble: Float,
    spinPhase: Float,
    skipMouthMaskForAi: Boolean = false
) {
    fun toStage(norm: Offset): Offset = Offset(
        x = dstOffset.x + norm.x * dstSize.width,
        y = dstOffset.y + norm.y * dstSize.height
    )

    val eyeL = toStage(rig.leftEyeCenter)
    val eyeR = toStage(rig.rightEyeCenter)
    val rx = rig.eyeRadiusX * dstSize.width
    val ry = rig.eyeRadiusY * dstSize.height
    val mouth = toStage(rig.mouthCenter)
    val mw = rig.mouthWidth * dstSize.width
    val mh = rig.mouthHeight * dstSize.height
    val cheekL = toStage(rig.leftCheek)
    val cheekR = toStage(rig.rightCheek)
    val cheekRSize = dstSize.width * 0.048f

    // 1. Cheeks Blush (scales with happy/giggling/spicy/eating/wave/celebrate/freezing)
    when (emotion) {
        CharacterEmotion.HAPPY,
        CharacterEmotion.GIGGLING,
        CharacterEmotion.CELEBRATE,
        CharacterEmotion.WAVE,
        CharacterEmotion.EATING -> {
            val pulse = 1f + sin(breathPhase * 3f) * 0.08f
            val blushColor = Color(0xFFFF6B9E).copy(alpha = 0.56f)
            drawBlushOval(cheekL, cheekRSize * pulse, blushColor)
            drawBlushOval(cheekR, cheekRSize * pulse, blushColor)
        }
        CharacterEmotion.SPICY -> {
            val pulse = 1.15f + fastWobble * 0.14f
            val hot = Color(0xFFFF3B30).copy(alpha = 0.72f)
            drawBlushOval(cheekL, cheekRSize * pulse, hot)
            drawBlushOval(cheekR, cheekRSize * pulse, hot)
        }
        CharacterEmotion.FREEZING -> {
            val cold = Color(0xFF4CC9F0).copy(alpha = 0.52f)
            drawBlushOval(cheekL, cheekRSize * 1.05f, cold)
            drawBlushOval(cheekR, cheekRSize * 1.05f, cold)
        }
        CharacterEmotion.FULL -> {
            val puff = Color(0xFFFF85A1).copy(alpha = 0.45f)
            drawBlushOval(cheekL, cheekRSize * 1.25f, puff)
            drawBlushOval(cheekR, cheekRSize * 1.25f, puff)
        }
        else -> Unit
    }

    // 2. Eyes & Eyebrows Expression Layer
    when (emotion) {
        CharacterEmotion.IDLE, CharacterEmotion.TOILET -> {
            // Natural smooth periodic blink!
            if (blinkAmount > 0.06f) {
                drawEyelidBlink(eyeL, rx, ry, blinkAmount, rig.eyelidColor)
                drawEyelidBlink(eyeR, rx, ry, blinkAmount, rig.eyelidColor)
            }
        }
        CharacterEmotion.LISTENING -> {
            // Attentive wide sparkling eyes + raised eyebrows + glowing mic wave arc near right ear
            drawRaisedBrow(eyeL, rx, ry, lift = -0.35f, tilt = -8f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.35f, tilt = 8f)
            drawCircle(Color.White.copy(alpha = 0.92f), rx * 0.24f, Offset(eyeL.x - rx * 0.28f, eyeL.y - ry * 0.30f))
            drawCircle(Color.White.copy(alpha = 0.92f), rx * 0.24f, Offset(eyeR.x - rx * 0.28f, eyeR.y - ry * 0.30f))
            // Animated mint listening arcs beside right cheek
            for (i in 0..2) {
                val r = dstSize.width * (0.055f + i * 0.032f) + ((spinPhase / 360f) * 8f)
                drawArc(
                    color = NeonMint.copy(alpha = (0.85f - i * 0.25f)),
                    startAngle = -38f,
                    sweepAngle = 76f,
                    useCenter = false,
                    topLeft = Offset(cheekR.x + rx * 0.95f - r, cheekR.y - ry * 0.8f - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = (dstSize.width * 0.011f).coerceAtLeast(3f), cap = StrokeCap.Round)
                )
            }
        }
        CharacterEmotion.TALKING -> {
            // Lively talking blink + bouncing happy brows synced to voiceAmplitude
            val browLift = -0.15f - voiceAmplitude * 0.35f
            drawRaisedBrow(eyeL, rx, ry, lift = browLift, tilt = -5f)
            drawRaisedBrow(eyeR, rx, ry, lift = browLift, tilt = 5f)
            if (blinkAmount > 0.2f) {
                drawEyelidBlink(eyeL, rx, ry, blinkAmount, rig.eyelidColor)
                drawEyelidBlink(eyeR, rx, ry, blinkAmount, rig.eyelidColor)
            }
        }
        CharacterEmotion.HAPPY, CharacterEmotion.WAVE -> {
            // Joyful smiling curved eyes (^ ^)
            drawClosedCover(eyeL, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawClosedCover(eyeR, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawHappyArcEye(eyeL, rx * 0.92f, ry * 0.88f, Color(0xFF1A2238))
            drawHappyArcEye(eyeR, rx * 0.92f, ry * 0.88f, Color(0xFF1A2238))
            drawRaisedBrow(eyeL, rx, ry, lift = -0.25f, tilt = -10f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.25f, tilt = 10f)
        }
        CharacterEmotion.GIGGLING, CharacterEmotion.SHOWERING -> {
            // Tightly squeezed laughing (> <) eyes
            drawClosedCover(eyeL, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawClosedCover(eyeR, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawSqueezedEye(eyeL, rx * 0.82f, ry * 0.72f, isLeft = true)
            drawSqueezedEye(eyeR, rx * 0.82f, ry * 0.72f, isLeft = false)
        }
        CharacterEmotion.SLEEPING -> {
            // Peaceful closed drooping sleepy eyelids with soft curved lashes
            drawClosedCover(eyeL, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawClosedCover(eyeR, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawSleepyEye(eyeL, rx * 0.92f, ry * 0.58f)
            drawSleepyEye(eyeR, rx * 0.92f, ry * 0.58f)
        }
        CharacterEmotion.DIZZY -> {
            // Spinning spiral cartoon dizzy eyes (@ @)
            drawSpiralEye(eyeL, rx * 1.05f, ry * 1.05f, spinPhase)
            drawSpiralEye(eyeR, rx * 1.05f, ry * 1.05f, -spinPhase)
            drawRaisedBrow(eyeL, rx, ry, lift = -0.1f, tilt = -22f + fastWobble * 6f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.1f, tilt = 22f - fastWobble * 6f)
        }
        CharacterEmotion.SURPRISED -> {
            // Huge startled cartoon eyes + pinpoint pupils + high raised brows
            drawWideStartledEye(eyeL, rx * 1.12f, ry * 1.18f, fastWobble)
            drawWideStartledEye(eyeR, rx * 1.12f, ry * 1.18f, fastWobble)
            drawRaisedBrow(eyeL, rx, ry, lift = -0.62f, tilt = -14f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.62f, tilt = 14f)
        }
        CharacterEmotion.CELEBRATE -> {
            // Gleaming spinning golden-cyan star eyes!
            drawClosedCover(eyeL, rx * 1.15f, ry * 1.15f, Color(0xFF141B36))
            drawClosedCover(eyeR, rx * 1.15f, ry * 1.15f, Color(0xFF141B36))
            withTransform({ rotate(spinPhase * 0.4f, eyeL) }) {
                drawExpressionStar(eyeL.x, eyeL.y, rx * 1.02f, CyberGold)
                drawExpressionStar(eyeL.x, eyeL.y, rx * 0.52f, Color.White)
            }
            withTransform({ rotate(-spinPhase * 0.4f, eyeR) }) {
                drawExpressionStar(eyeR.x, eyeR.y, rx * 1.02f, CyberGold)
                drawExpressionStar(eyeR.x, eyeR.y, rx * 0.52f, Color.White)
            }
            drawRaisedBrow(eyeL, rx, ry, lift = -0.40f, tilt = -10f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.40f, tilt = 10f)
        }
        CharacterEmotion.SPICY -> {
            // Fierce slanted fiery brows + glowing red-hot eyes
            drawWideStartledEye(eyeL, rx * 1.06f, ry * 1.02f, fastWobble * 1.4f, Color(0xFFFF453A))
            drawWideStartledEye(eyeR, rx * 1.06f, ry * 1.02f, fastWobble * 1.4f, Color(0xFFFF453A))
            drawRaisedBrow(eyeL, rx, ry, lift = -0.05f, tilt = 28f, color = Color(0xFF8B1A10))
            drawRaisedBrow(eyeR, rx, ry, lift = -0.05f, tilt = -28f, color = Color(0xFF8B1A10))
        }
        CharacterEmotion.FREEZING -> {
            // Shivering icy blue eyes
            val sx = fastWobble * dstSize.width * 0.008f
            drawWideStartledEye(Offset(eyeL.x + sx, eyeL.y), rx * 1.02f, ry * 0.96f, fastWobble, Color(0xFF00B4D8))
            drawWideStartledEye(Offset(eyeR.x + sx, eyeR.y), rx * 1.02f, ry * 0.96f, fastWobble, Color(0xFF00B4D8))
            drawRaisedBrow(Offset(eyeL.x + sx, eyeL.y), rx, ry, lift = -0.2f, tilt = -18f, color = Color(0xFF0077B6))
            drawRaisedBrow(Offset(eyeR.x + sx, eyeR.y), rx, ry, lift = -0.2f, tilt = 18f, color = Color(0xFF0077B6))
        }
        CharacterEmotion.PRANK -> {
            // Mischievous wink on left eye + wide cheeky sparkle on right eye!
            drawClosedCover(eyeL, rx * 1.18f, ry * 1.18f, rig.eyelidColor)
            drawSqueezedEye(eyeL, rx * 0.85f, ry * 0.72f, isLeft = true)
            drawRaisedBrow(eyeL, rx, ry, lift = -0.2f, tilt = -18f)
            drawRaisedBrow(eyeR, rx, ry, lift = -0.45f, tilt = 12f)
            drawCircle(Color.White, rx * 0.28f, Offset(eyeR.x - rx * 0.2f, eyeR.y - ry * 0.25f))
        }
        CharacterEmotion.EATING -> {
            // Happy yum squint cycle while chewing
            val chewSquint = (sin(breathPhase * 7f) + 1f) * 0.5f
            if (chewSquint > 0.35f) {
                drawClosedCover(eyeL, rx * 1.15f, ry * 1.15f, rig.eyelidColor)
                drawClosedCover(eyeR, rx * 1.15f, ry * 1.15f, rig.eyelidColor)
                drawHappyArcEye(eyeL, rx * 0.85f, ry * 0.75f, Color(0xFF1A2238))
                drawHappyArcEye(eyeR, rx * 0.85f, ry * 0.75f, Color(0xFF1A2238))
            }
        }
        CharacterEmotion.FULL -> {
            // Satisfied heavy half-lids
            drawEyelidBlink(eyeL, rx, ry, 0.58f, rig.eyelidColor)
            drawEyelidBlink(eyeR, rx, ry, 0.58f, rig.eyelidColor)
        }
        CharacterEmotion.SOAPY -> {
            if (blinkAmount > 0.2f) {
                drawEyelidBlink(eyeL, rx, ry, blinkAmount, rig.eyelidColor)
                drawEyelidBlink(eyeR, rx, ry, blinkAmount, rig.eyelidColor)
            }
        }
    }

    // 3. Animated Mouth Expression Layer (with smooth natural base blending)
    if (!skipMouthMaskForAi || emotion != CharacterEmotion.IDLE) {
        when (emotion) {
            CharacterEmotion.IDLE, CharacterEmotion.LISTENING -> {
                // Keep natural gorgeous 3D artwork mouth untouched when idle!
            }
            CharacterEmotion.TALKING -> {
                // Live amplitude-synced open mouth with cute pink tongue!
                val open = (0.28f + voiceAmplitude * 0.92f).coerceIn(0.28f, 1.25f)
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.05f, mh * 1.05f, rig.mouthMaskColor)
                }
                drawOpenSmileMouth(mouth, mw * 0.72f, mh * (0.65f + open * 0.72f), showTeeth = open > 0.55f)
            }
            CharacterEmotion.HAPPY, CharacterEmotion.WAVE, CharacterEmotion.CELEBRATE -> {
                if (!rig.hasOpenMouthArt || emotion == CharacterEmotion.CELEBRATE) {
                    val scale = if (emotion == CharacterEmotion.CELEBRATE) 1.15f else 0.88f
                    drawOpenSmileMouth(mouth, mw * 0.82f * scale, mh * 0.98f * scale, showTeeth = true)
                }
            }
            CharacterEmotion.GIGGLING, CharacterEmotion.SHOWERING -> {
                val bounce = 1f + fastWobble * 0.14f
                drawOpenSmileMouth(mouth, mw * 0.92f * bounce, mh * 1.16f * bounce, showTeeth = true)
            }
            CharacterEmotion.EATING -> {
                // Animated chewing open-close chomp!
                val chomp = ((sin(breathPhase * 9f) + 1f) * 0.5f)
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.02f, mh * 1.05f, rig.mouthMaskColor)
                }
                drawOpenSmileMouth(mouth, mw * (0.48f + chomp * 0.34f), mh * (0.28f + chomp * 0.92f), showTeeth = chomp > 0.45f)
            }
            CharacterEmotion.SURPRISED -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.08f, mh * 1.08f, rig.mouthMaskColor)
                }
                drawGaspedOMouth(mouth, mw * 0.46f, mh * 1.24f)
            }
            CharacterEmotion.DIZZY -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.06f, mh * 1.08f, rig.mouthMaskColor)
                }
                drawWavyDizzyMouth(mouth, mw * 0.68f, mh * 0.42f, fastWobble)
            }
            CharacterEmotion.SPICY -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.08f, mh * 1.08f, rig.mouthMaskColor)
                }
                drawOpenSmileMouth(mouth, mw * 0.84f, mh * 1.15f, showTeeth = true, tongueColor = Color(0xFFFF4D4D))
                // Mini flickering flame breath right in front of the mouth!
                val fx = mouth.x + sin(breathPhase * 12f) * mw * 0.08f
                val fy = mouth.y + mh * (0.4f + fastWobble * 0.08f)
                val flameR = mw * 0.28f
                drawCircle(Color(0xFFFF6B00).copy(alpha = 0.85f), flameR, Offset(fx, fy))
                drawCircle(Color(0xFFFFD166).copy(alpha = 0.92f), flameR * 0.56f, Offset(fx, fy + flameR * 0.1f))
            }
            CharacterEmotion.FREEZING -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.08f, mh * 1.08f, rig.mouthMaskColor)
                }
                drawChatteringTeethMouth(mouth, mw * 0.72f, mh * 0.62f, fastWobble)
            }
            CharacterEmotion.PRANK -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.06f, mh * 1.06f, rig.mouthMaskColor)
                }
                drawPlayfulTongueOut(mouth, mw * 0.78f, mh * 0.95f)
            }
            CharacterEmotion.SLEEPING -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.04f, mh * 1.04f, rig.mouthMaskColor)
                }
                val breathR = mh * (0.20f + (sin(breathPhase) + 1f) * 0.08f)
                drawOval(
                    color = Color(0xFF421C2A),
                    topLeft = Offset(mouth.x - breathR * 1.1f, mouth.y - breathR * 0.7f),
                    size = Size(breathR * 2.2f, breathR * 1.5f)
                )
            }
            CharacterEmotion.FULL -> {
                if (rig.hasOpenMouthArt) {
                    drawMouthBaseCover(mouth, mw * 1.04f, mh * 1.04f, rig.mouthMaskColor)
                }
                drawLine(
                    color = Color(0xFF2B1C24),
                    start = Offset(mouth.x - mw * 0.30f, mouth.y),
                    end = Offset(mouth.x + mw * 0.30f, mouth.y - mh * 0.08f),
                    strokeWidth = (dstSize.width * 0.012f).coerceAtLeast(3f),
                    cap = StrokeCap.Round
                )
            }
            CharacterEmotion.TOILET, CharacterEmotion.SOAPY -> Unit
        }
    }

    // 4. Crisp Comic Emotion Pop Badge near the top-right ear when interacting
    if (emotion != CharacterEmotion.IDLE) {
        val badgeCenter = Offset(
            x = dstOffset.x + (rig.rightEyeCenter.x + 0.19f).coerceAtMost(0.92f) * dstSize.width,
            y = dstOffset.y + (rig.headRect.top + 0.10f) * dstSize.height + sin(breathPhase * 4f) * dstSize.height * 0.01f
        )
        val br = dstSize.width * 0.056f
        when (emotion) {
            CharacterEmotion.SURPRISED -> {
                drawCircle(Color(0xFF14182E).copy(alpha = 0.85f), br * 1.05f, badgeCenter)
                drawCircle(CyberGold, br * 1.05f, badgeCenter, style = Stroke(3.5f))
                drawLine(CyberGold, Offset(badgeCenter.x, badgeCenter.y - br * 0.56f), Offset(badgeCenter.x, badgeCenter.y + br * 0.16f), strokeWidth = br * 0.30f, cap = StrokeCap.Round)
                drawCircle(CyberGold, br * 0.16f, Offset(badgeCenter.x, badgeCenter.y + br * 0.50f))
            }
            CharacterEmotion.HAPPY, CharacterEmotion.GIGGLING, CharacterEmotion.WAVE -> {
                drawMiniHeart(badgeCenter, br * 0.92f, PlasmaPink)
            }
            CharacterEmotion.CELEBRATE -> {
                drawExpressionStar(badgeCenter.x, badgeCenter.y, br * 1.15f, CyberGold)
            }
            CharacterEmotion.SPICY -> {
                drawCircle(Color(0xFFFF453A), br * 0.88f, badgeCenter)
                drawCircle(CyberGold, br * 0.48f, Offset(badgeCenter.x, badgeCenter.y + br * 0.12f))
            }
            CharacterEmotion.FREEZING -> {
                drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.88f), br * 0.86f, badgeCenter, style = Stroke(4f))
                drawLine(Color.White, Offset(badgeCenter.x - br * 0.5f, badgeCenter.y), Offset(badgeCenter.x + br * 0.5f, badgeCenter.y), 4f, StrokeCap.Round)
                drawLine(Color.White, Offset(badgeCenter.x, badgeCenter.y - br * 0.5f), Offset(badgeCenter.x, badgeCenter.y + br * 0.5f), 4f, StrokeCap.Round)
            }
            CharacterEmotion.LISTENING -> {
                drawCircle(NeonMint.copy(alpha = 0.9f), br * 0.85f, badgeCenter)
                drawCircle(Color.White, br * 0.42f, badgeCenter)
            }
            else -> Unit
        }
    }
}

private fun DrawScope.drawBlushOval(center: Offset, radius: Float, color: Color) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0.0f)),
            center = center,
            radius = radius * 1.4f
        ),
        topLeft = Offset(center.x - radius * 1.35f, center.y - radius * 0.78f),
        size = Size(radius * 2.7f, radius * 1.56f)
    )
}

private fun DrawScope.drawClosedCover(center: Offset, rx: Float, ry: Float, color: Color) {
    drawOval(
        color = color.copy(alpha = 0.92f),
        topLeft = Offset(center.x - rx, center.y - ry * 0.86f),
        size = Size(rx * 2f, ry * 1.72f)
    )
}

private fun DrawScope.drawEyelidBlink(center: Offset, rx: Float, ry: Float, amount: Float, lidColor: Color) {
    val coverH = ry * 2.15f * amount.coerceIn(0f, 1f)
    drawOval(
        color = lidColor,
        topLeft = Offset(center.x - rx * 1.14f, center.y - ry * 1.10f),
        size = Size(rx * 2.28f, coverH)
    )
    if (amount > 0.65f) {
        drawArc(
            color = Color(0xFF1A2238),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - rx * 0.92f, center.y - ry * 0.42f),
            size = Size(rx * 1.84f, ry * 0.96f),
            style = Stroke(width = (rx * 0.22f).coerceAtLeast(3.5f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawHappyArcEye(center: Offset, rx: Float, ry: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x - rx, center.y + ry * 0.28f)
        quadraticTo(center.x, center.y - ry * 1.15f, center.x + rx, center.y + ry * 0.28f)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = (rx * 0.30f).coerceAtLeast(5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSqueezedEye(center: Offset, rx: Float, ry: Float, isLeft: Boolean) {
    val path = Path().apply {
        if (isLeft) {
            moveTo(center.x - rx, center.y - ry * 0.7f)
            lineTo(center.x + rx * 0.75f, center.y)
            lineTo(center.x - rx, center.y + ry * 0.7f)
        } else {
            moveTo(center.x + rx, center.y - ry * 0.7f)
            lineTo(center.x - rx * 0.75f, center.y)
            lineTo(center.x + rx, center.y + ry * 0.7f)
        }
    }
    drawPath(
        path = path,
        color = Color(0xFF1A2238),
        style = Stroke(width = (rx * 0.30f).coerceAtLeast(5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSleepyEye(center: Offset, rx: Float, ry: Float) {
    drawArc(
        color = Color(0xFF1C1F38),
        startAngle = 12f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(center.x - rx, center.y - ry * 0.7f),
        size = Size(rx * 2f, ry * 1.45f),
        style = Stroke(width = (rx * 0.24f).coerceAtLeast(4.5f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSpiralEye(center: Offset, rx: Float, ry: Float, spinPhase: Float) {
    drawOval(
        color = Color(0xFFF6F9FF),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = Color(0xFF1A2238),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 3.5f)
    )
    val path = Path()
    val maxR = minOf(rx, ry) * 0.85f
    val rotOffset = spinPhase * (PI / 180.0)
    for (i in 0..42) {
        val t = i / 42f
        val angle = rotOffset + t * 4.5 * PI
        val r = t * maxR
        val px = center.x + (cos(angle) * r).toFloat()
        val py = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, HyperViolet, style = Stroke(width = (rx * 0.16f).coerceAtLeast(3.5f), cap = StrokeCap.Round))
}

private fun DrawScope.drawWideStartledEye(
    center: Offset,
    rx: Float,
    ry: Float,
    wobble: Float,
    ringColor: Color = Color(0xFF1A2238)
) {
    drawOval(
        color = Color.White,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = ringColor,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = (rx * 0.14f).coerceAtLeast(3.5f))
    )
    val pupilOffset = wobble * rx * 0.12f
    drawCircle(ringColor, radius = rx * 0.30f, center = Offset(center.x + pupilOffset, center.y))
    drawCircle(Color.White, radius = rx * 0.11f, center = Offset(center.x + pupilOffset - rx * 0.1f, center.y - ry * 0.14f))
}

private fun DrawScope.drawRaisedBrow(
    eyeCenter: Offset,
    rx: Float,
    ry: Float,
    lift: Float,
    tilt: Float,
    color: Color = Color(0xFF28344B)
) {
    val cy = eyeCenter.y - ry * (1.28f - lift)
    withTransform({ rotate(tilt, Offset(eyeCenter.x, cy)) }) {
        drawLine(
            color = color.copy(alpha = 0.88f),
            start = Offset(eyeCenter.x - rx * 0.85f, cy),
            end = Offset(eyeCenter.x + rx * 0.85f, cy),
            strokeWidth = (rx * 0.24f).coerceAtLeast(4.5f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMouthBaseCover(center: Offset, w: Float, h: Float, maskColor: Color) {
    drawOval(
        color = maskColor.copy(alpha = 0.90f),
        topLeft = Offset(center.x - w * 0.56f, center.y - h * 0.52f),
        size = Size(w * 1.12f, h * 1.04f)
    )
}

private fun DrawScope.drawOpenSmileMouth(
    center: Offset,
    w: Float,
    h: Float,
    showTeeth: Boolean,
    tongueColor: Color = Color(0xFFFF6E91)
) {
    val rect = Rect(center.x - w / 2f, center.y - h * 0.42f, center.x + w / 2f, center.y + h * 0.58f)
    val path = Path().apply {
        addArc(rect, 0f, 180f)
        close()
    }
    // Deep warm interior
    drawPath(path, Color(0xFF3E0F21))
    // Cute tongue
    drawOval(
        color = tongueColor,
        topLeft = Offset(center.x - w * 0.28f, center.y + h * 0.08f),
        size = Size(w * 0.56f, h * 0.48f)
    )
    // Bright top teeth strip
    if (showTeeth) {
        drawRoundRect(
            color = Color(0xFFFDFDFF),
            topLeft = Offset(center.x - w * 0.34f, center.y + h * 0.01f),
            size = Size(w * 0.68f, h * 0.19f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
    drawPath(path, Color(0xFF280814), style = Stroke(width = (w * 0.06f).coerceAtLeast(3f), join = StrokeJoin.Round))
}

private fun DrawScope.drawGaspedOMouth(center: Offset, w: Float, h: Float) {
    drawOval(
        color = Color(0xFF3B0E20),
        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
        size = Size(w, h)
    )
    drawOval(
        color = Color(0xFFFF6E91),
        topLeft = Offset(center.x - w * 0.26f, center.y + h * 0.08f),
        size = Size(w * 0.52f, h * 0.32f)
    )
    drawOval(
        color = Color(0xFF1F0812),
        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
        size = Size(w, h),
        style = Stroke(width = (w * 0.10f).coerceAtLeast(3.5f))
    )
}

private fun DrawScope.drawWavyDizzyMouth(center: Offset, w: Float, h: Float, wobble: Float) {
    val path = Path().apply {
        val steps = 16
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = center.x - w / 2f + w * t
            val y = center.y + sin(t * 3f * PI + wobble * 1.4f).toFloat() * h * 0.45f
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(path, Color(0xFF2E1226), style = Stroke(width = (w * 0.10f).coerceAtLeast(4f), cap = StrokeCap.Round))
}

private fun DrawScope.drawChatteringTeethMouth(center: Offset, w: Float, h: Float, wobble: Float) {
    val top = center.y - h / 2f
    drawRoundRect(
        color = Color(0xFFF6FCFF),
        topLeft = Offset(center.x - w / 2f, top),
        size = Size(w, h + wobble * 2f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFF1B3A4B),
        topLeft = Offset(center.x - w / 2f, top),
        size = Size(w, h + wobble * 2f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 3.5f)
    )
    // Zigzag chatter divider
    val midY = center.y
    drawLine(Color(0xFF1B3A4B), Offset(center.x - w / 2f, midY), Offset(center.x + w / 2f, midY), 3f)
    for (i in 1..3) {
        val x = center.x - w / 2f + (w * i / 4f)
        drawLine(Color(0xFF1B3A4B), Offset(x, top), Offset(x, top + h), 2.5f)
    }
}

private fun DrawScope.drawPlayfulTongueOut(center: Offset, w: Float, h: Float) {
    drawArc(
        color = Color(0xFF240F1B),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - w / 2f, center.y - h * 0.42f),
        size = Size(w, h * 0.56f),
        style = Stroke(width = (w * 0.08f).coerceAtLeast(4f), cap = StrokeCap.Round)
    )
    // Cheeky pink tongue sticking down on the right
    val tx = center.x + w * 0.12f
    drawRoundRect(
        color = Color(0xFFFF5E8E),
        topLeft = Offset(tx - w * 0.22f, center.y - h * 0.02f),
        size = Size(w * 0.44f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
    )
    drawLine(
        color = Color(0xFFC22D5B),
        start = Offset(tx, center.y + h * 0.08f),
        end = Offset(tx, center.y + h * 0.50f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawExpressionStar(cx: Float, cy: Float, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.36f
        val ang = (-PI / 2.0) + i * (PI / 4.0)
        val px = cx + (cos(ang) * r).toFloat()
        val py = cy + (sin(ang) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawMiniHeart(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y + r * 0.85f)
        cubicTo(
            center.x - r * 1.45f, center.y + r * 0.1f,
            center.x - r * 1.1f, center.y - r * 1.1f,
            center.x, center.y - r * 0.22f
        )
        cubicTo(
            center.x + r * 1.1f, center.y - r * 1.1f,
            center.x + r * 1.45f, center.y + r * 0.1f,
            center.x, center.y + r * 0.85f
        )
        close()
    }
    drawPath(p, color = color)
}
