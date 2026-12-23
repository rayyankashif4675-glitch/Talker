package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {
    suspend fun copyPhotoToInternalStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val avatarsDir = File(context.filesDir, "avatars").apply { mkdirs() }
                val targetFile = File(avatarsDir, "char_${UUID.randomUUID()}.png")

                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, boundsOpts)
                }

                val maxDim = 960
                var sampleSize = 1
                while (boundsOpts.outWidth / sampleSize > maxDim ||
                    boundsOpts.outHeight / sampleSize > maxDim
                ) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@runCatching null

                val scale = minOf(
                    1f,
                    maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat()
                )
                val finalBitmap = if (scale < 0.99f) {
                    val m = Matrix().apply { postScale(scale, scale) }
                    Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, m, true)
                } else {
                    rawBitmap
                }

                FileOutputStream(targetFile).use { out ->
                    finalBitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
                }
                if (finalBitmap !== rawBitmap) {
                    rawBitmap.recycle()
                }
                finalBitmap.recycle()
                targetFile.absolutePath
            }.getOrNull()
        }
}
