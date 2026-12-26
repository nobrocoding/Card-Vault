package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores user-picked custom card background images inside app-private internal storage
 * so cards remain 100% offline with zero storage permissions required.
 */
object CardImageStorage {
    private const val DIR_NAME = "card_backgrounds"
    private const val MAX_DIM_PX = 1280

    fun saveBackgroundFromUri(context: Context, uri: Uri): String? {
        return try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return null

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > MAX_DIM_PX || (bounds.outHeight / sampleSize) > MAX_DIM_PX) {
                sampleSize *= 2
            }

            var bitmap: Bitmap? = null
            var attempt = 0
            while (bitmap == null && attempt < 4) {
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                bitmap = try {
                    resolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    }
                } catch (_: OutOfMemoryError) {
                    sampleSize *= 2
                    null
                }
                attempt++
            }
            val safeBitmap = bitmap ?: return null

            val dir = File(context.filesDir, DIR_NAME).apply {
                if (!exists()) mkdirs()
            }
            val file = File(dir, "card_bg_${UUID.randomUUID()}.jpg")
            try {
                FileOutputStream(file).use { out ->
                    safeBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
                    out.flush()
                }
            } finally {
                if (!safeBitmap.isRecycled) safeBitmap.recycle()
            }
            file.absolutePath
        } catch (_: Throwable) {
            null
        }
    }

    fun loadBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        return try {
            val file = File(path)
            if (!file.exists() || !file.canRead()) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null
            var sampleSize = 1
            while ((srcW / sampleSize) > MAX_DIM_PX || (srcH / sampleSize) > MAX_DIM_PX) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
        } catch (_: Throwable) {
            null
        }
    }

    fun deleteImage(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Throwable) {
        }
    }
}
