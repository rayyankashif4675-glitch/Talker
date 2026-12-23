package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

private const val TAG = "Character3DGen"

enum class Style3DPreset(val label: String, val emoji: String, val promptDesc: String) {
    PIXAR_TOY(
        label = "Pixar 3D",
        emoji = "🎬",
        promptDesc = "high-end Pixar Unreal Engine 5 3D animated movie character, soft subsurface skin/fur shading, big expressive glossy eyes, stylish modern tech hoodie and sneakers"
    ),
    CYBER_NEON(
        label = "Cyber 3D",
        emoji = "⚡",
        promptDesc = "sleek futuristic cyberpunk 3D animated character with subtle glowing electric cyan and violet tech jacket trims, glowing sneakers, holographic visor detail, Unreal Engine 5 cinematic render"
    ),
    ANIMAL_HERO(
        label = "Animal 3D",
        emoji = "🐾",
        promptDesc = "cute original anthropomorphic 3D animated animal hero matching the subject's personality and colors, fluffy detailed Pixar fur, expressive smiling face, sleek streetwear outfit and sneakers"
    ),
    CHIBI_VINYL(
        label = "Vinyl 3D",
        emoji = "🧸",
        promptDesc = "premium collectible 3D vinyl toy figurine aesthetic (Pop Mart / Blind Box style), glossy studio finish, adorable stylized proportions, crisp rim lighting, modern outfit"
    )
}

sealed interface Transform3DState {
    data object Idle : Transform3DState
    data class Loading(val styleLabel: String) : Transform3DState
    data class Success(val savedFilePath: String) : Transform3DState
    data class Error(val message: String) : Transform3DState
}

class Character3DGenerator {
    private val imageModel by lazy {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = config
        )
    }

    suspend fun transformPhotoTo3D(
        context: Context,
        sourcePhotoPath: String,
        style: Style3DPreset
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputBitmap = loadScaledBitmap(sourcePhotoPath, maxDim = 896)
                ?: return@withContext Result.failure(IllegalStateException("Could not load selected photo."))

            val promptText = """
                Transform the subject in this photo into a FULL-BODY standing 3D animated character facing straight forward on two feet, head-to-toe clearly visible with generous margin around the whole body, arms relaxed slightly away from torso so both hands are clearly separated, legs slightly apart.
                Style: ${style.promptDesc}.
                Preserve the subject's recognizable likeness, hair/fur colors, and unique personality while making it look like a fully original, ultra-polished 3D mobile game mascot.
                Place the character cleanly centered on a completely flat, solid, uniform pure bright magenta (#FF00FF) studio background with NO floor shadow, NO reflections, NO props, NO text, and NO watermark.
            """.trimIndent()

            val generatedBitmap = withTimeout(60_000L) {
                val response = imageModel.generateContent(
                    content {
                        image(inputBitmap)
                        text(promptText)
                    }
                )
                val part = response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                part?.image
            }

            inputBitmap.recycle()

            if (generatedBitmap == null) {
                return@withContext Result.failure(IllegalStateException("No 3D image was returned by Gemini. Please try another photo."))
            }

            val cutoutBitmap = removeSolidCornerBackground(generatedBitmap)
            val savedPath = saveAvatarPng(context, cutoutBitmap)
            if (cutoutBitmap !== generatedBitmap) generatedBitmap.recycle()
            cutoutBitmap.recycle()

            Result.success(savedPath)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "3D character generation timed out", e)
            Result.failure(IllegalStateException("3D generation timed out after 60 seconds. Please try again."))
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "3D character generation quota exceeded", e)
            Result.failure(IllegalStateException("Image generation quota exceeded. Check Firebase Blaze plan or retry later."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "3D character generation failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Failed to generate 3D character."))
        }
    }

    private fun loadScaledBitmap(path: String, maxDim: Int): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
        val raw = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat())
        return if (scale < 0.98f) {
            val m = Matrix().apply { postScale(scale, scale) }
            val scaled = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
            raw.recycle()
            scaled
        } else raw
    }

    /**
     * Keys out the solid magenta (#FF00FF) studio background via BFS floodfill from borders
     * with a gentle rim despill so dark jackets/hair/shoes stay 100% intact.
     */
    private fun removeSolidCornerBackground(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val out = src.copy(Bitmap.Config.ARGB_8888, true)
        val pixels = IntArray(w * h)
        out.getPixels(pixels, 0, w, 0, 0, w, h)

        val bg = pixels[0]
        val bgR = (bg shr 16) and 0xFF
        val bgG = (bg shr 8) and 0xFF
        val bgB = bg and 0xFF
        val isMagentaKey = kotlin.math.min(bgR, bgB) - bgG > 80

        fun isBgLike(c: Int): Boolean {
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            if (isMagentaKey) {
                val magScore = kotlin.math.min(r, b) - g
                val dist = kotlin.math.abs(r - bgR) + kotlin.math.abs(g - bgG) + kotlin.math.abs(b - bgB)
                return (magScore > 75 && kotlin.math.abs(r - b) < 90) || dist < 110
            }
            val dist = kotlin.math.abs(r - bgR) + kotlin.math.abs(g - bgG) + kotlin.math.abs(b - bgB)
            return dist < 44
        }

        val visited = BooleanArray(w * h)
        val queue = IntArray(w * h)
        var head = 0
        var tail = 0

        fun enqueue(x: Int, y: Int) {
            if (x in 0 until w && y in 0 until h) {
                val idx = y * w + x
                if (!visited[idx] && isBgLike(pixels[idx])) {
                    visited[idx] = true
                    queue[tail++] = idx
                }
            }
        }

        for (x in 0 until w step 2) {
            enqueue(x, 0)
            enqueue(x, h - 1)
        }
        for (y in 0 until h step 2) {
            enqueue(0, y)
            enqueue(w - 1, y)
        }

        while (head < tail) {
            val idx = queue[head++]
            pixels[idx] = 0x00000000
            val x = idx % w
            val y = idx / w
            enqueue(x + 1, y)
            enqueue(x - 1, y)
            enqueue(x, y + 1)
            enqueue(x, y - 1)
        }

        // Mild magenta edge despill on remaining opaque pixels
        if (isMagentaKey) {
            for (i in pixels.indices) {
                val c = pixels[i]
                val a = (c ushr 24) and 0xFF
                if (a == 0) continue
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val minRB = kotlin.math.min(r, b)
                if (minRB - g > 65 && kotlin.math.abs(r - b) < 70) {
                    val spill = ((minRB - g) * 0.6f).toInt()
                    val nr = (r - spill).coerceAtLeast(0)
                    val nb = (b - spill).coerceAtLeast(0)
                    pixels[i] = (a shl 24) or (nr shl 16) or (g shl 8) or nb
                }
            }
        }

        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun saveAvatarPng(context: Context, bmp: Bitmap): String {
        val dir = File(context.filesDir, "avatars").apply { mkdirs() }
        val file = File(dir, "char3d_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return file.absolutePath
    }
}
