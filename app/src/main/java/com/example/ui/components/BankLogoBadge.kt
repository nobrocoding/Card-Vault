package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BankEntry
import com.example.ui.theme.VaultTheme
import java.util.Locale

private data class ProcessedBankLogo(
    val bitmap: ImageBitmap,
    val hasTransparentBackdrop: Boolean,
    val isMostlyDarkInk: Boolean
)

private object BankLogoCache {
    private val cache = LruCache<String, ProcessedBankLogo>(48)

    fun load(context: Context, @DrawableRes resId: Int): ProcessedBankLogo? {
        val key = "${context.packageName}:$resId"
        cache.get(key)?.let { return it }

        val processed = decodeAndTrim(context, resId) ?: return null
        cache.put(key, processed)
        return processed
    }

    private fun decodeAndTrim(context: Context, @DrawableRes resId: Int): ProcessedBankLogo? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            while ((srcW / sampleSize) > 512 || (srcH / sampleSize) > 512) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
            val w = decoded.width
            val h = decoded.height
            val pixels = IntArray(w * h)
            decoded.getPixels(pixels, 0, w, 0, 0, w, h)

            val corners = intArrayOf(
                pixels[0],
                pixels[w - 1],
                pixels[(h - 1) * w],
                pixels[(h - 1) * w + (w - 1)]
            )
            val hasTransparentBackdrop = corners.count { AndroidColor.alpha(it) < 20 } >= 3
            val hasWhiteBackdrop = !hasTransparentBackdrop && corners.count { c ->
                AndroidColor.alpha(c) >= 240 &&
                    AndroidColor.red(c) >= 245 &&
                    AndroidColor.green(c) >= 245 &&
                    AndroidColor.blue(c) >= 245
            } >= 3

            fun isBackgroundPixel(color: Int): Boolean {
                val a = AndroidColor.alpha(color)
                if (hasTransparentBackdrop) return a < 16
                if (hasWhiteBackdrop) {
                    return a < 16 || (
                        AndroidColor.red(color) >= 246 &&
                            AndroidColor.green(color) >= 246 &&
                            AndroidColor.blue(color) >= 246
                        )
                }
                return false
            }

            var minX = w
            var minY = h
            var maxX = -1
            var maxY = -1
            var luminanceSum = 0.0
            var opaqueCount = 0

            for (y in 0 until h) {
                val rowOffset = y * w
                for (x in 0 until w) {
                    val c = pixels[rowOffset + x]
                    if (!isBackgroundPixel(c)) {
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                        val lum = (0.299 * AndroidColor.red(c) +
                            0.587 * AndroidColor.green(c) +
                            0.114 * AndroidColor.blue(c)) / 255.0
                        luminanceSum += lum
                        opaqueCount++
                    }
                }
            }

            val trimmedBitmap = if (maxX >= minX && maxY >= minY) {
                val pad = 2
                val left = (minX - pad).coerceAtLeast(0)
                val top = (minY - pad).coerceAtLeast(0)
                val right = (maxX + pad).coerceAtMost(w - 1)
                val bottom = (maxY + pad).coerceAtMost(h - 1)
                val cropW = (right - left + 1).coerceAtLeast(1)
                val cropH = (bottom - top + 1).coerceAtLeast(1)
                if (cropW < w || cropH < h) {
                    val cropped = Bitmap.createBitmap(decoded, left, top, cropW, cropH)
                    if (cropped !== decoded) decoded.recycle()
                    cropped
                } else {
                    decoded
                }
            } else {
                decoded
            }

            val avgLuminance = if (opaqueCount > 0) luminanceSum / opaqueCount else 1.0
            ProcessedBankLogo(
                bitmap = trimmedBitmap.asImageBitmap(),
                hasTransparentBackdrop = hasTransparentBackdrop,
                isMostlyDarkInk = avgLuminance < 0.48
            )
        } catch (_: Throwable) {
            null
        }
    }
}

@SuppressLint("DiscouragedApi")
@Composable
fun BankLogoBadge(
    bank: BankEntry,
    size: Dp = 26.dp,
    fontSize: TextUnit = if (bank.monogram.length >= 3) 7.5.sp else 9.sp,
    cornerRadius: Dp = 6.dp,
    borderColor: Color = Color(0xFF111111),
    isDarkCard: Boolean = VaultTheme.colors.isDark,
    logoHeight: Dp = 26.dp,
    maxLogoWidth: Dp = 100.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val logoResId = remember(bank.id, context.packageName) {
        val resourceName = "bank_${bank.id.trim().lowercase(Locale.ROOT)}"
        context.resources.getIdentifier(resourceName, "drawable", context.packageName)
    }

    if (logoResId != 0) {
        val processedLogo = remember(logoResId) {
            BankLogoCache.load(context, logoResId)
        }
        val needsContrastBacking = isDarkCard &&
            (processedLogo == null || (processedLogo.hasTransparentBackdrop && processedLogo.isMostlyDarkInk))
        val pillShape = RoundedCornerShape(cornerRadius)

        Box(
            modifier = modifier
                .then(
                    if (needsContrastBacking) {
                        Modifier
                            .clip(pillShape)
                            .background(Color.White.copy(alpha = 0.88f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    } else {
                        Modifier
                    }
                )
                .testTag("bank_logo_${bank.id}"),
            contentAlignment = Alignment.CenterStart
        ) {
            val imageModifier = Modifier
                .height(logoHeight)
                .widthIn(min = logoHeight, max = maxLogoWidth)

            if (processedLogo != null) {
                Image(
                    bitmap = processedLogo.bitmap,
                    contentDescription = bank.name,
                    contentScale = ContentScale.Fit,
                    modifier = imageModifier
                )
            } else {
                Image(
                    painter = painterResource(id = logoResId),
                    contentDescription = bank.name,
                    contentScale = ContentScale.Fit,
                    modifier = imageModifier
                )
            }
        }
    } else {
        val shape = RoundedCornerShape(cornerRadius)
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(bank.brandPrimaryColor)
                .border(1.dp, borderColor, shape)
                .semantics { contentDescription = "${bank.name} logo" }
                .testTag("bank_logo_${bank.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bank.monogram,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = if (bank.monogram.length >= 3) (-0.3).sp else 0.sp,
                color = bank.brandTextColor,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    lineHeight = fontSize,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}
