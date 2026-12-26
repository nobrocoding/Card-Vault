package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.example.model.PassBarcodeFormat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.MultiFormatWriter
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

data class GeneratedBarcode(
    val bitmap: Bitmap,
    val effectiveFormat: PassBarcodeFormat,
    val usedFallback: Boolean
)

data class DecodedBarcodeResult(
    val payload: String,
    val format: PassBarcodeFormat,
    val originalFormatName: String,
    val wasMapped: Boolean
)

object PassBarcodeGenerator {
    private const val MAX_DECODE_DIMENSION = 1600

    /**
     * Generates a crisp black-on-white ARGB_8888 [Bitmap] 100% offline using ZXing.
     * QR codes use [ErrorCorrectionLevel.M] with zero internal margin so the surrounding
     * pure-white UI container provides exact, clean quiet-zone padding for scanners.
     * Falls back cleanly to CODE_128 if the user selects EAN_13 with non-EAN digits
     * or invalid check digit so the preview and scanner modal never crash or render blank.
     */
    fun generate(
        rawValue: String,
        format: PassBarcodeFormat,
        widthPx: Int? = null,
        heightPx: Int? = null
    ): GeneratedBarcode? {
        val content = rawValue.trim()
        if (content.isEmpty()) return null

        val targetFormat = when (format) {
            PassBarcodeFormat.QR_CODE -> BarcodeFormat.QR_CODE
            PassBarcodeFormat.CODE_128 -> BarcodeFormat.CODE_128
            PassBarcodeFormat.EAN_13 -> BarcodeFormat.EAN_13
            PassBarcodeFormat.PDF_417 -> BarcodeFormat.PDF_417
        }

        val defaultWidth = when (format) {
            PassBarcodeFormat.QR_CODE -> 640
            PassBarcodeFormat.CODE_128 -> 760
            PassBarcodeFormat.EAN_13 -> 640
            PassBarcodeFormat.PDF_417 -> 760
        }
        val defaultHeight = when (format) {
            PassBarcodeFormat.QR_CODE -> 640
            PassBarcodeFormat.CODE_128 -> 200
            PassBarcodeFormat.EAN_13 -> 220
            PassBarcodeFormat.PDF_417 -> 260
        }

        val w = (widthPx ?: defaultWidth).coerceAtLeast(120)
        val h = (heightPx ?: defaultHeight).coerceAtLeast(80)

        val eanNormalized = if (format == PassBarcodeFormat.EAN_13) normalizeEan13(content) else null
        if (format == PassBarcodeFormat.EAN_13 && eanNormalized != null) {
            val matrix = encodeSafely(eanNormalized, BarcodeFormat.EAN_13, w, h)
            if (matrix != null) {
                return GeneratedBarcode(
                    bitmap = matrixToBitmap(matrix),
                    effectiveFormat = PassBarcodeFormat.EAN_13,
                    usedFallback = false
                )
            }
        } else if (format != PassBarcodeFormat.EAN_13) {
            val matrix = encodeSafely(content, targetFormat, w, h)
            if (matrix != null) {
                return GeneratedBarcode(
                    bitmap = matrixToBitmap(matrix),
                    effectiveFormat = format,
                    usedFallback = false
                )
            }
        }

        // Graceful fallback to CODE_128 for invalid EAN-13 or unsupported characters in chosen format
        val fallbackWidth = widthPx ?: 760
        val fallbackHeight = heightPx ?: 200
        val fallbackMatrix = encodeSafely(content, BarcodeFormat.CODE_128, fallbackWidth, fallbackHeight)
            ?: return null
        return GeneratedBarcode(
            bitmap = matrixToBitmap(fallbackMatrix),
            effectiveFormat = PassBarcodeFormat.CODE_128,
            usedFallback = format != PassBarcodeFormat.CODE_128
        )
    }

    /**
     * Decodes a QR code or barcode from a user-selected image/screenshot [Uri]
     * using Android Photo Picker (zero storage or camera permission required) and ZXing.
     * Downsamples large images with adaptive `inSampleSize` retries so OOM or invalid URIs
     * never crash the app.
     */
    fun decodeFromUri(context: Context, uri: Uri): DecodedBarcodeResult? {
        return try {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            } ?: return null

            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            while ((srcW / sampleSize) > MAX_DECODE_DIMENSION || (srcH / sampleSize) > MAX_DECODE_DIMENSION) {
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

            try {
                val direct = decodeFromBitmap(safeBitmap)
                if (direct != null) return direct

                // Retry at a smaller scale in case dense screenshots blur or exceed module thresholds
                val maxDim = maxOf(safeBitmap.width, safeBitmap.height)
                if (maxDim > 900) {
                    val scale = 900f / maxDim.toFloat()
                    val scaled = try {
                        Bitmap.createScaledBitmap(
                            safeBitmap,
                            (safeBitmap.width * scale).toInt().coerceAtLeast(1),
                            (safeBitmap.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } catch (_: Throwable) {
                        null
                    }
                    if (scaled != null) {
                        try {
                            decodeFromBitmap(scaled)
                        } finally {
                            if (scaled !== safeBitmap) scaled.recycle()
                        }
                    } else {
                        null
                    }
                } else {
                    null
                }
            } finally {
                if (!safeBitmap.isRecycled) safeBitmap.recycle()
            }
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Decodes a QR code or barcode from an ARGB [Bitmap] fully offline.
     */
    fun decodeFromBitmap(bitmap: Bitmap): DecodedBarcodeResult? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            if (width <= 0 || height <= 0 || bitmap.isRecycled) return null
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            decodePixels(pixels, width, height)
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Automatically selects the best 1D / stacked barcode format for a raw pass payload.
     * Preserves [PassBarcodeFormat.PDF_417] when already scanned/saved as PDF417; otherwise
     * chooses [PassBarcodeFormat.EAN_13] for valid 12/13-digit EAN-13 payloads and
     * [PassBarcodeFormat.CODE_128] for everything else.
     */
    fun detectBarcodeFormat(
        rawValue: String,
        preferredFormat: PassBarcodeFormat? = null
    ): PassBarcodeFormat {
        val trimmed = rawValue.trim()
        if (preferredFormat == PassBarcodeFormat.PDF_417 && trimmed.isNotEmpty()) {
            return PassBarcodeFormat.PDF_417
        }
        return if (isValidEan13(trimmed)) {
            PassBarcodeFormat.EAN_13
        } else {
            PassBarcodeFormat.CODE_128
        }
    }

    /**
     * Pure-JVM ZXing pixel decoder (tries HybridBinarizer, GlobalHistogramBinarizer,
     * and inverted luminance for dark-theme tickets/screenshots).
     */
    fun decodePixels(
        pixels: IntArray,
        width: Int,
        height: Int
    ): DecodedBarcodeResult? {
        if (width <= 0 || height <= 0 || pixels.size < width * height) return null
        val source = RGBLuminanceSource(width, height, pixels)
        return decodeLuminanceSource(source)
    }

    /**
     * Fast offline ZXing decoder for raw CameraX `YUV_420_888` Y (luminance) planes.
     * Compacts padded rows when [rowStride] != [width] or [pixelStride] != 1 and also
     * retries rotated 90° so 1D barcodes scan cleanly in both portrait and landscape.
     */
    fun decodeFromLuminance(
        yPlane: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int = width,
        pixelStride: Int = 1,
        rotationDegrees: Int = 0
    ): DecodedBarcodeResult? {
        if (width <= 0 || height <= 0 || rowStride < width || pixelStride < 1) return null
        val tight = compactYPlane(yPlane, width, height, rowStride, pixelStride) ?: return null

        val normalizedRotation = ((rotationDegrees % 360) + 360) % 360
        val preferRotated = normalizedRotation == 90 || normalizedRotation == 270

        val primary = if (preferRotated) {
            val rotated = rotateYuv90(tight, width, height)
            PlanarYUVLuminanceSource(rotated, height, width, 0, 0, height, width, false)
        } else {
            PlanarYUVLuminanceSource(tight, width, height, 0, 0, width, height, false)
        }

        decodeLuminanceSource(primary)?.let { return it }

        // Retry alternate orientation for 1D barcodes held sideways relative to the sensor
        val fallback = if (preferRotated) {
            PlanarYUVLuminanceSource(tight, width, height, 0, 0, width, height, false)
        } else {
            val rotated = rotateYuv90(tight, width, height)
            PlanarYUVLuminanceSource(rotated, height, width, 0, 0, height, width, false)
        }
        return decodeLuminanceSource(fallback)
    }

    private fun compactYPlane(
        yPlane: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int
    ): ByteArray? {
        val lastRequiredIndex = (height - 1) * rowStride + (width - 1) * pixelStride
        if (lastRequiredIndex < 0 || lastRequiredIndex >= yPlane.size) return null

        if (rowStride == width && pixelStride == 1 && yPlane.size == width * height) {
            return yPlane
        }

        val out = ByteArray(width * height)
        var dst = 0
        for (row in 0 until height) {
            val rowOffset = row * rowStride
            if (pixelStride == 1) {
                System.arraycopy(yPlane, rowOffset, out, dst, width)
                dst += width
            } else {
                for (col in 0 until width) {
                    out[dst++] = yPlane[rowOffset + col * pixelStride]
                }
            }
        }
        return out
    }

    private fun rotateYuv90(data: ByteArray, width: Int, height: Int): ByteArray {
        val rotated = ByteArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                rotated[x * height + (height - y - 1)] = data[y * width + x]
            }
        }
        return rotated
    }

    private fun decodeLuminanceSource(source: LuminanceSource): DecodedBarcodeResult? {
        val hints = mapOf<DecodeHintType, Any>(
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.CHARACTER_SET to "UTF-8",
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.QR_CODE,
                BarcodeFormat.CODE_128,
                BarcodeFormat.EAN_13,
                BarcodeFormat.PDF_417,
                BarcodeFormat.AZTEC,
                BarcodeFormat.DATA_MATRIX,
                BarcodeFormat.CODE_39,
                BarcodeFormat.UPC_A
            )
        )

        val reader = MultiFormatReader()
        val candidates = listOf(
            BinaryBitmap(HybridBinarizer(source)),
            BinaryBitmap(GlobalHistogramBinarizer(source)),
            BinaryBitmap(HybridBinarizer(source.invert()))
        )

        for (candidate in candidates) {
            try {
                reader.setHints(hints)
                val result = reader.decodeWithState(candidate)
                val text = result.text?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    val (mappedFormat, wasMapped) = mapZxingFormat(result.barcodeFormat)
                    return DecodedBarcodeResult(
                        payload = text,
                        format = mappedFormat,
                        originalFormatName = result.barcodeFormat.name,
                        wasMapped = wasMapped
                    )
                }
            } catch (_: Throwable) {
                // Try next binarizer strategy
            } finally {
                reader.reset()
            }
        }
        return null
    }

    /**
     * Maps a decoded ZXing [BarcodeFormat] to CardVault's supported [PassBarcodeFormat].
     * Returns `(mappedFormat, wasMapped)`.
     */
    fun mapZxingFormat(format: BarcodeFormat): Pair<PassBarcodeFormat, Boolean> = when (format) {
        BarcodeFormat.QR_CODE -> PassBarcodeFormat.QR_CODE to false
        BarcodeFormat.CODE_128 -> PassBarcodeFormat.CODE_128 to false
        BarcodeFormat.EAN_13 -> PassBarcodeFormat.EAN_13 to false
        BarcodeFormat.PDF_417 -> PassBarcodeFormat.PDF_417 to false
        BarcodeFormat.AZTEC, BarcodeFormat.DATA_MATRIX -> PassBarcodeFormat.QR_CODE to true
        else -> PassBarcodeFormat.CODE_128 to true
    }

    /**
     * Checks whether [rawValue] is a valid 12-digit (auto-checksum) or 13-digit EAN-13 string.
     */
    fun isValidEan13(rawValue: String): Boolean = normalizeEan13(rawValue) != null

    /**
     * Normalizes a 12-digit string by appending its EAN-13 checksum digit, or validates
     * a 13-digit string's checksum digit. Returns null if invalid.
     */
    fun normalizeEan13(rawValue: String): String? {
        val digits = rawValue.filter { it.isDigit() }
        if (digits.length != rawValue.trim().length) return null
        return when (digits.length) {
            12 -> digits + computeEan13Checksum(digits)
            13 -> {
                val expected = computeEan13Checksum(digits.substring(0, 12))
                if (digits[12].digitToInt() == expected) digits else null
            }
            else -> null
        }
    }

    private fun computeEan13Checksum(first12: String): Int {
        var sum = 0
        for (i in 0 until 12) {
            val d = first12[i].digitToInt()
            sum += if (i % 2 == 0) d else d * 3
        }
        return (10 - (sum % 10)) % 10
    }

    private fun encodeSafely(
        content: String,
        format: BarcodeFormat,
        width: Int,
        height: Int
    ): BitMatrix? {
        return try {
            val hints = mutableMapOf<EncodeHintType, Any>(
                EncodeHintType.MARGIN to if (format == BarcodeFormat.QR_CODE) 0 else 1
            )
            if (format == BarcodeFormat.QR_CODE) {
                hints[EncodeHintType.ERROR_CORRECTION] = ErrorCorrectionLevel.M
                hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            }
            MultiFormatWriter().encode(content, format, width, height, hints)
        } catch (_: Throwable) {
            null
        }
    }

    private fun matrixToBitmap(matrix: BitMatrix): Bitmap {
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap
    }
}
