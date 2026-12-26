package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.CardNetwork
import com.example.ui.theme.AccentOrange
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class ScannedCardOcrData(
    val cardNumber: String,
    val expiryDate: String,
    val holderName: String,
    val network: CardNetwork,
    val isLuhnValid: Boolean = false
)

/**
 * Pure Kotlin parser for extracting card number (with Luhn validation), expiry date (MM/YY),
 * and cardholder name from on-device ML Kit OCR text lines.
 */
internal object CardOcrParser {
    private val EXPIRY_REGEX = Regex("""\b(0[1-9]|1[0-2])\s*[/\-]\s*(\d{4}|\d{2})\b""")
    private val CARD_NUMBER_CANDIDATE = Regex("""(?:[0-9OoIl|SsBbZzGg][\s\-]?){13,22}""")
    private val NAME_LINE_REGEX = Regex("""^[A-Z][A-Z .'\-]{3,32}$""")

    private val EXCLUDED_NAME_WORDS = setOf(
        "VISA", "MASTERCARD", "MASTER", "CARD", "RUPAY", "AMEX", "AMERICAN", "EXPRESS",
        "DISCOVER", "JCB", "UNIONPAY", "UNION", "MIR", "TROY", "EFTPOS", "DEBIT", "CREDIT",
        "PREPAID", "VIRTUAL", "VALID", "THRU", "THROUGH", "FROM", "EXP", "EXPIRES", "EXPIRY",
        "GOOD", "MEMBER", "SINCE", "BANK", "PLATINUM", "SIGNATURE", "GOLD", "INFINITE",
        "WORLD", "CLASSIC", "TITANIUM", "BUSINESS", "CORPORATE", "COMMERCIAL", "REWARDS",
        "CASHBACK", "INTERNATIONAL", "GLOBAL", "CONTACTLESS", "CVV", "CVC", "AUTHORIZED",
        "NUMBER", "NO", "SELECT", "EMERALD", "PRIORITY", "MILLENNIA", "REGALIA", "CORAL",
        "AMAZON", "FLIPKART", "PAY", "INDIA", "LIMITED", "LTD", "INC", "CORP", "PLC", "CO",
        "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "CITI", "CITIBANK", "HSBC", "CHASE",
        "CAPITAL", "ONE", "BARCLAYS", "INDUSIND", "IDFC", "FIRST", "YES", "FEDERAL", "PNB",
        "BOB", "CANARA", "BOI", "STATE", "OF", "THE", "NATIONAL", "CENTRAL", "SAVINGS",
        "PERSONAL", "PREFERRED", "PRIME", "ELITE", "SAPPHIRE", "FREEDOM", "MONEY", "FINANCE",
        "PAYMENTS", "SMALL", "DIGITAL", "ELECTRONIC", "USE", "ONLY", "NOT", "TRANSFERABLE",
        "CUSTOMER", "CARE", "HELP", "HOTLINE", "CHECK", "PASS", "PIN", "SECURITY", "CODE"
    )

    fun isValidLuhn(digits: String): Boolean {
        if (digits.length !in 13..19 || !digits.all { it.isDigit() }) return false
        var sum = 0
        var shouldDouble = false
        for (i in digits.lastIndex downTo 0) {
            var n = digits[i] - '0'
            if (shouldDouble) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            shouldDouble = !shouldDouble
        }
        return sum % 10 == 0
    }

    fun normalizeOcrDigits(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> sb.append(ch)
                'O', 'o', 'Q', 'D' -> sb.append('0')
                'I', 'i', 'l', '|', '!' -> sb.append('1')
                'Z', 'z' -> sb.append('2')
                'S', 's' -> sb.append('5')
                'G' -> sb.append('6')
                'B' -> sb.append('8')
                else -> Unit
            }
        }
        return sb.toString()
    }

    fun parseLines(rawLines: List<String>): ScannedCardOcrData? {
        val cleanedLines = rawLines
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.isNotEmpty() }
        if (cleanedLines.isEmpty()) return null

        val numberResult = extractBestCardNumber(cleanedLines)
        val expiry = extractExpiryDate(cleanedLines)
        val holderName = extractCardholderName(cleanedLines)

        if (numberResult == null && expiry.isBlank() && holderName.isBlank()) return null

        val pan = numberResult?.first ?: ""
        return ScannedCardOcrData(
            cardNumber = pan,
            expiryDate = expiry,
            holderName = holderName,
            network = if (pan.isNotBlank()) CardNetwork.detect(pan) else CardNetwork.VISA,
            isLuhnValid = numberResult?.second ?: false
        )
    }

    private fun extractBestCardNumber(lines: List<String>): Pair<String, Boolean>? {
        val candidates = mutableListOf<Pair<String, Boolean>>()

        for (line in lines) {
            // Check raw digit-grouped matches on each line
            CARD_NUMBER_CANDIDATE.findAll(line).forEach { match ->
                val digits = normalizeOcrDigits(match.value)
                if (digits.length in 13..19) {
                    candidates.add(digits to isValidLuhn(digits))
                }
            }
            // Also check full line stripped to digits if mostly numeric
            val nonSpace = line.replace(" ", "").replace("-", "")
            if (nonSpace.length in 13..22) {
                val digits = normalizeOcrDigits(nonSpace)
                val digitLikeRatio = nonSpace.count {
                    it.isDigit() || it in "OoIl|SsBbZzGg"
                }.toFloat() / nonSpace.length.coerceAtLeast(1)
                if (digitLikeRatio >= 0.85f && digits.length in 13..19) {
                    candidates.add(digits to isValidLuhn(digits))
                }
            }
        }

        if (candidates.isEmpty()) return null

        val distinct = candidates.distinctBy { it.first }
        // Prioritize: Luhn-valid + known network + standard 16/15 length
        return distinct.maxByOrNull { (digits, luhn) ->
            var score = 0
            if (luhn) score += 100
            if (CardNetwork.detectOrNull(digits) != null) score += 30
            if (digits.length == 16 || digits.length == 15) score += 15
            score
        }
    }

    private fun extractExpiryDate(lines: List<String>): String {
        val allDates = mutableListOf<Pair<String, Int>>() // (MM/YY, priority score)

        for (line in lines) {
            val upper = line.uppercase(Locale.ROOT)
            val isExplicitExpiry = upper.contains("VALID THRU") ||
                upper.contains("THRU") ||
                upper.contains("EXP") ||
                upper.contains("GOOD")
            val isValidFrom = upper.contains("VALID FROM") || upper.contains("SINCE")

            EXPIRY_REGEX.findAll(upper).forEach { match ->
                val mm = match.groupValues[1]
                val rawYear = match.groupValues[2]
                val yy = if (rawYear.length == 4) rawYear.takeLast(2) else rawYear
                val yyInt = yy.toIntOrNull() ?: return@forEach
                if (yyInt !in 0..99) return@forEach
                var score = yyInt // Later year wins if card shows both VALID FROM & VALID THRU
                if (isExplicitExpiry) score += 100
                if (isValidFrom) score -= 50
                allDates.add("$mm/$yy" to score)
            }
        }

        return allDates.maxByOrNull { it.second }?.first ?: ""
    }

    private fun extractCardholderName(lines: List<String>): String {
        for (line in lines) {
            val upper = line.uppercase(Locale.ROOT).trim()
            if (upper.any { it.isDigit() }) continue
            if (!NAME_LINE_REGEX.matches(upper)) continue

            val words = upper.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.size !in 2..4) continue
            if (words.any { it.length < 2 && !it.endsWith(".") }) continue
            if (words.any { it.trimEnd('.') in EXCLUDED_NAME_WORDS }) continue

            return words.joinToString(" ")
        }
        return ""
    }
}

/**
 * Full-screen 100% offline CameraX + Google ML Kit on-device Card OCR Scanner.
 * Features a neo-brutalist 1.58:1 card alignment frame, Luhn-validated auto-fill,
 * torch toggle, and a manual Capture / Use button.
 */
@OptIn(ExperimentalGetImage::class)
@Composable
fun CardOcrScannerSheet(
    onCardScanned: (ScannedCardOcrData) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    // Accumulate best partial reads across live frames for smoother capture
    var bestPan by remember { mutableStateOf("") }
    var bestPanLuhnValid by remember { mutableStateOf(false) }
    var bestExpiry by remember { mutableStateOf("") }
    var bestHolder by remember { mutableStateOf("") }

    val hasDeliveredResult = remember { AtomicBoolean(false) }
    val isDisposed = remember { AtomicBoolean(false) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        try {
            PreviewView(context).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        } catch (_: Exception) {
            null
        }
    }

    val scanLineTransition = rememberInfiniteTransition(label = "ocr_scan_line")
    val scanLineFraction by scanLineTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ocr_scan_y"
    )

    fun deliverData(data: ScannedCardOcrData) {
        if (hasDeliveredResult.compareAndSet(false, true)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onCardScanned(data)
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val hasCameraPermission = try {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }

        if (!hasCameraPermission) {
            cameraError = "Camera permission is required to scan your card. Please allow camera access in Settings or enter details manually."
            return@DisposableEffect onDispose {
                isDisposed.set(true)
                try {
                    analysisExecutor.shutdownNow()
                } catch (_: Exception) {
                }
            }
        }

        val activePreviewView = previewView
        if (activePreviewView == null) {
            cameraError = "Unable to initialize camera preview on this device. You can enter card details manually."
            return@DisposableEffect onDispose {
                isDisposed.set(true)
                try {
                    analysisExecutor.shutdownNow()
                } catch (_: Exception) {
                }
            }
        }

        val recognizer = try {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        } catch (_: Exception) {
            cameraError = "Unable to start on-device text recognition. You can enter card details manually."
            null
        }

        val mainExecutor = ContextCompat.getMainExecutor(context)
        var providerInstance: ProcessCameraProvider? = null
        val providerFuture = if (recognizer != null) {
            try {
                ProcessCameraProvider.getInstance(context)
            } catch (_: Exception) {
                cameraError = "Unable to start camera on this device. You can enter card details manually."
                null
            }
        } else {
            null
        }

        if (providerFuture != null && recognizer != null) {
            val listener = Runnable {
                if (isDisposed.get()) return@Runnable
                try {
                    val cameraProvider = providerFuture.get()
                    if (isDisposed.get()) return@Runnable
                    providerInstance = cameraProvider

                    val selector = when {
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                            CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }
                    if (selector == null) {
                        cameraError = "No camera found on this device. You can enter card details manually."
                        return@Runnable
                    }

                    val preview = Preview.Builder()
                        .build()
                        .also { it.surfaceProvider = activePreviewView.surfaceProvider }

                    val analyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    analyzer.setAnalyzer(analysisExecutor) { imageProxy ->
                        var delegatedClose = false
                        try {
                            if (isDisposed.get() || hasDeliveredResult.get()) return@setAnalyzer
                            val mediaImage = imageProxy.image ?: return@setAnalyzer
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            delegatedClose = true
                            recognizer.process(inputImage)
                                .addOnSuccessListener { visionText ->
                                    if (isDisposed.get() || hasDeliveredResult.get()) return@addOnSuccessListener
                                    try {
                                        val lines = visionText.textBlocks.flatMap { block ->
                                            block.lines.map { it.text }
                                        }
                                        val parsed = CardOcrParser.parseLines(lines) ?: return@addOnSuccessListener
                                        mainExecutor.execute {
                                            if (isDisposed.get() || hasDeliveredResult.get()) return@execute
                                            if (parsed.expiryDate.isNotBlank() && bestExpiry.isBlank()) {
                                                bestExpiry = parsed.expiryDate
                                            }
                                            if (parsed.holderName.isNotBlank() && bestHolder.isBlank()) {
                                                bestHolder = parsed.holderName
                                            }
                                            if (parsed.cardNumber.isNotBlank()) {
                                                val shouldReplace = bestPan.isBlank() ||
                                                    (parsed.isLuhnValid && !bestPanLuhnValid)
                                                if (shouldReplace) {
                                                    bestPan = parsed.cardNumber
                                                    bestPanLuhnValid = parsed.isLuhnValid
                                                }
                                            }

                                            // Auto-complete immediately when a Luhn-valid card number is detected
                                            if (parsed.cardNumber.isNotBlank() && parsed.isLuhnValid) {
                                                deliverData(
                                                    ScannedCardOcrData(
                                                        cardNumber = parsed.cardNumber,
                                                        expiryDate = bestExpiry.ifBlank { parsed.expiryDate },
                                                        holderName = bestHolder.ifBlank { parsed.holderName },
                                                        network = CardNetwork.detect(parsed.cardNumber),
                                                        isLuhnValid = true
                                                    )
                                                )
                                            }
                                        }
                                    } catch (_: Exception) {
                                    }
                                }
                                .addOnCompleteListener {
                                    try {
                                        imageProxy.close()
                                    } catch (_: Exception) {
                                    }
                                }
                        } catch (_: Throwable) {
                            // Ignore transient frame processing errors
                        } finally {
                            if (!delegatedClose) {
                                try {
                                    imageProxy.close()
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }

                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        analyzer
                    )
                    boundCamera = camera
                    hasFlash = camera.cameraInfo.hasFlashUnit()
                    cameraError = null
                } catch (_: Exception) {
                    cameraError = "Unable to start camera on this device. You can enter card details manually."
                }
            }

            try {
                providerFuture.addListener(listener, mainExecutor)
            } catch (_: Exception) {
                cameraError = "Unable to start camera on this device. You can enter card details manually."
            }
        }

        onDispose {
            isDisposed.set(true)
            try {
                boundCamera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {
            }
            try {
                providerInstance?.unbindAll()
            } catch (_: Exception) {
            }
            try {
                recognizer?.close()
            } catch (_: Exception) {
            }
            try {
                analysisExecutor.shutdownNow()
            } catch (_: Exception) {
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
                .testTag("card_ocr_scanner_dialog")
        ) {
            if (cameraError == null && previewView != null) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )

                // Neo-brutalist 1.58:1 card alignment cutout frame
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val scanRatio = scanLineFraction
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    ) {
                        val cardWidth = (size.width * 0.88f).coerceAtLeast(240f)
                        val cardHeight = cardWidth / 1.58f
                        val left = (size.width - cardWidth) / 2f
                        val top = (size.height - cardHeight) / 2f - size.height * 0.04f
                        val corner = 18.dp.toPx()

                        // Dimmed surround
                        drawRect(color = Color.Black.copy(alpha = 0.64f))

                        // Clear 1.58:1 card window
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = Size(cardWidth, cardHeight),
                            cornerRadius = CornerRadius(corner, corner),
                            blendMode = BlendMode.Clear
                        )

                        // Subtle white frame border
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.88f),
                            topLeft = Offset(left, top),
                            size = Size(cardWidth, cardHeight),
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Bold orange neo-brutalist corner brackets
                        val bracketLen = 28.dp.toPx()
                        val bracketStroke = 4.5.dp.toPx()
                        val corners = listOf(
                            Offset(left, top) to Pair(Offset(1f, 0f), Offset(0f, 1f)),
                            Offset(left + cardWidth, top) to Pair(Offset(-1f, 0f), Offset(0f, 1f)),
                            Offset(left, top + cardHeight) to Pair(Offset(1f, 0f), Offset(0f, -1f)),
                            Offset(left + cardWidth, top + cardHeight) to Pair(Offset(-1f, 0f), Offset(0f, -1f))
                        )
                        corners.forEach { (pt, dirs) ->
                            drawLine(
                                color = AccentOrange,
                                start = pt,
                                end = pt + dirs.first * bracketLen,
                                strokeWidth = bracketStroke,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = AccentOrange,
                                start = pt,
                                end = pt + dirs.second * bracketLen,
                                strokeWidth = bracketStroke,
                                cap = StrokeCap.Round
                            )
                        }

                        // Sweeping orange OCR scan line inside the frame
                        val lineY = top + cardHeight * scanRatio
                        drawLine(
                            color = AccentOrange.copy(alpha = 0.90f),
                            start = Offset(left + 16.dp.toPx(), lineY),
                            end = Offset(left + cardWidth - 16.dp.toPx(), lineY),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            } else {
                // Friendly fallback when camera permission is denied or unavailable
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 4.dp, y = 4.dp)
                                .background(Color.Black, RoundedCornerShape(20.dp))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF5F5F3))
                                .border(2.dp, Color(0xFF111111), RoundedCornerShape(20.dp))
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideocamOff,
                                contentDescription = "Camera unavailable",
                                tint = AccentOrange,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Camera Unavailable",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF111111)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = cameraError ?: "Unable to start camera.",
                                fontSize = 13.5.sp,
                                color = Color(0xFF4B5563),
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentOrange,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                            ) {
                                Text("Back to Form", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            // Top header bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("card_ocr_close_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF5F5F3))
                            .border(1.5.dp, Color(0xFF111111), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close camera scanner",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF111111).copy(alpha = 0.85f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "OFFLINE CARD OCR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }

                if (hasFlash && cameraError == null) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = !isTorchEnabled
                            isTorchEnabled = next
                            try {
                                boundCamera?.cameraControl?.enableTorch(next)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("card_ocr_torch_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isTorchEnabled) AccentOrange else Color(0xFFF5F5F3))
                                .border(1.5.dp, Color(0xFF111111), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = if (isTorchEnabled) "Turn off flash" else "Turn on flash",
                                tint = if (isTorchEnabled) Color.White else Color(0xFF111111),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // Bottom live detection status + manual Capture / Use button
            if (cameraError == null) {
                val hasAnyDetected = bestPan.isNotBlank() || bestExpiry.isNotBlank() || bestHolder.isNotBlank()
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live preview chip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF111111).copy(alpha = 0.88f))
                            .border(
                                1.5.dp,
                                if (hasAnyDetected) AccentOrange else Color.White.copy(alpha = 0.28f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        if (hasAnyDetected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Detected card fields",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = listOfNotNull(
                                        bestPan.takeIf { it.isNotBlank() }?.let { "•••• ${it.takeLast(4)}" },
                                        bestExpiry.takeIf { it.isNotBlank() }?.let { "EXP $it" },
                                        bestHolder.takeIf { it.isNotBlank() }
                                    ).joinToString(" • "),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(
                                text = "Align your card inside the 1.58:1 frame. CVV is left blank for manual entry.",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Capture / Use button (lets user accept detected fields immediately)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 3.dp, y = 3.dp)
                                .background(Color.Black, RoundedCornerShape(14.dp))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (hasAnyDetected) AccentOrange else Color(0xFFF5F5F3))
                                .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(14.dp))
                                .clickable(enabled = hasAnyDetected) {
                                    deliverData(
                                        ScannedCardOcrData(
                                            cardNumber = bestPan,
                                            expiryDate = bestExpiry,
                                            holderName = bestHolder,
                                            network = if (bestPan.isNotBlank()) CardNetwork.detect(bestPan) else CardNetwork.VISA,
                                            isLuhnValid = bestPanLuhnValid
                                        )
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("card_ocr_capture_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = if (hasAnyDetected) Color.White else Color(0xFF6B7280),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasAnyDetected) "Capture / Use Details" else "Scanning Card…",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (hasAnyDetected) Color.White else Color(0xFF6B7280)
                            )
                        }
                    }
                }
            }
        }
    }
}
