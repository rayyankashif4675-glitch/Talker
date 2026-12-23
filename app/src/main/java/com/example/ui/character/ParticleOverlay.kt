package com.example.ui.character

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.GameParticle
import com.example.model.ParticleType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ParticleOverlay(
    particles: List<GameParticle>,
    modifier: Modifier = Modifier
) {
    if (particles.isEmpty()) return
    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in particles) {
            val px = p.x * size.width
            val py = p.y * size.height
            val a = p.alpha.coerceIn(0f, 1f)
            when (p.type) {
                ParticleType.HEART -> drawHeart(px, py, p.size, Color(0xFFFF4F8B).copy(alpha = a))
                ParticleType.STAR -> drawSimpleStar(px, py, p.size, Color(0xFFFFC83B).copy(alpha = a))
                ParticleType.BUBBLE -> {
                    drawCircle(Color.White.copy(alpha = a * 0.55f), radius = p.size, center = Offset(px, py))
                    drawCircle(Color(0xFF38B6FF).copy(alpha = a * 0.7f), radius = p.size, center = Offset(px, py), style = Stroke(3f))
                    drawCircle(Color.White.copy(alpha = a), radius = p.size * 0.25f, center = Offset(px - p.size * 0.3f, py - p.size * 0.3f))
                }
                ParticleType.COIN -> {
                    drawCircle(Color(0xFFFFC83B).copy(alpha = a), radius = p.size, center = Offset(px, py))
                    drawCircle(Color(0xFFD99A00).copy(alpha = a), radius = p.size * 0.7f, center = Offset(px, py), style = Stroke(3f))
                }
                ParticleType.CRUMB -> drawCircle(Color(0xFFD49A6A).copy(alpha = a), radius = p.size * 0.6f, center = Offset(px, py))
                ParticleType.SPARKLE -> drawSimpleStar(px, py, p.size * 0.85f, Color(0xFFFFFFFF).copy(alpha = a))
                ParticleType.WATER_DROP -> drawCircle(Color(0xFF40C4FF).copy(alpha = a), radius = p.size * 0.65f, center = Offset(px, py))
                ParticleType.FIRE -> drawCircle(Color(0xFFFF5722).copy(alpha = a), radius = p.size, center = Offset(px, py))
                ParticleType.SNOW -> drawCircle(Color(0xFFB3E5FC).copy(alpha = a), radius = p.size * 0.75f, center = Offset(px, py))
                ParticleType.CLOUD_PUFF -> drawCircle(Color(0xFF9BE788).copy(alpha = a * 0.7f), radius = p.size * 1.4f, center = Offset(px, py))
                ParticleType.NOTE -> {
                    drawCircle(Color(0xFF00B4A6).copy(alpha = a), radius = p.size * 0.55f, center = Offset(px, py))
                    drawLine(Color(0xFF00B4A6).copy(alpha = a), Offset(px + p.size * 0.45f, py), Offset(px + p.size * 0.45f, py - p.size * 1.5f), 4f)
                }
                ParticleType.SWEAT -> drawCircle(Color(0xFF38B6FF).copy(alpha = a), radius = p.size * 0.55f, center = Offset(px, py))
                ParticleType.ZZZ -> drawSimpleStar(px, py, p.size * 0.7f, Color(0xFFD1C4E9).copy(alpha = a))
            }
        }
    }
}

private fun DrawScope.drawHeart(cx: Float, cy: Float, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy + size * 0.55f)
        cubicTo(cx - size * 1.2f, cy - size * 0.1f, cx - size * 0.7f, cy - size * 1.0f, cx, cy - size * 0.35f)
        cubicTo(cx + size * 0.7f, cy - size * 1.0f, cx + size * 1.2f, cy - size * 0.1f, cx, cy + size * 0.55f)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawSimpleStar(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path()
    for (i in 0 until 8) {
        val rad = if (i % 2 == 0) r else r * 0.38f
        val ang = (-PI / 2.0) + i * (PI / 4.0)
        val x = cx + (cos(ang) * rad).toFloat()
        val y = cy + (sin(ang) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
