package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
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
import com.example.ui.theme.AccentOrange
import com.example.util.DecodedBarcodeResult
import com.example.util.PassBarcodeGenerator
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Full-screen 100% offline in-app CameraX + ZXing QR code and barcode scanner.
 * Auto-detects QR codes, Code 128, EAN-13, PDF417, Aztec, DataMatrix, Code 39, and UPC-A.
 */
@Composable
fun PassQrScannerSheet(
    onCodeScanned: (DecodedBarcodeResult) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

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

    val scanLineTransition = rememberInfiniteTransition(label = "scanner_line")
    val scanLineFraction by scanLineTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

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
            cameraError = "Camera permission is required to scan codes. Please grant camera access in Settings or import a screenshot instead."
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
            cameraError = "Unable to initialize camera preview on this device. You can import a screenshot instead."
            return@DisposableEffect onDispose {
                isDisposed.set(true)
                try {
                    analysisExecutor.shutdownNow()
                } catch (_: Exception) {
                }
            }
        }

        val mainExecutor = ContextCompat.getMainExecutor(context)
        var providerInstance: ProcessCameraProvider? = null
        val providerFuture = try {
            ProcessCameraProvider.getInstance(context)
        } catch (_: Exception) {
            cameraError = "Unable to start camera on this device. You can import a screenshot instead."
            null
        }

        if (providerFuture != null) {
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
                        cameraError = "No camera found on this device. You can import a screenshot instead."
                        return@Runnable
                    }

                    val preview = Preview.Builder()
                        .build()
                        .also { it.surfaceProvider = activePreviewView.surfaceProvider }

                    val analyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                        .build()

                    analyzer.setAnalyzer(analysisExecutor) { imageProxy ->
                        try {
                            if (isDisposed.get() || hasDeliveredResult.get()) return@setAnalyzer
                            val plane = imageProxy.planes.firstOrNull() ?: return@setAnalyzer
                            val buffer = plane.buffer
                            buffer.rewind()
                            val remaining = buffer.remaining()
                            if (remaining <= 0) return@setAnalyzer
                            val data = ByteArray(remaining)
                            buffer.get(data)

                            val decoded = PassBarcodeGenerator.decodeFromLuminance(
                                yPlane = data,
                                width = imageProxy.width,
                                height = imageProxy.height,
                                rowStride = plane.rowStride,
                                pixelStride = plane.pixelStride,
                                rotationDegrees = imageProxy.imageInfo.rotationDegrees
                            )

                            if (decoded != null && !isDisposed.get() && hasDeliveredResult.compareAndSet(false, true)) {
                                mainExecutor.execute {
                                    if (!isDisposed.get()) {
                                        try {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onCodeScanned(decoded)
                                        } catch (_: Exception) {
                                        }
                                    }
                                }
                            }
                        } catch (_: Throwable) {
                            // Ignore transient malformed frames or OOM spikes
                        } finally {
                            try {
                                imageProxy.close()
                            } catch (_: Exception) {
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
                    cameraError = "Unable to start camera on this device. You can import a screenshot instead."
                }
            }

            try {
                providerFuture.addListener(listener, mainExecutor)
            } catch (_: Exception) {
                cameraError = "Unable to start camera on this device. You can import a screenshot instead."
            }
        }

        onDispose {
            isDisposed.set(true)
            try {
                boundCamera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {
                // Ignore if camera already torn down
            }
            try {
                providerInstance?.unbindAll()
            } catch (_: Exception) {
                // Ignore cleanup exceptions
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
                .testTag("in_app_qr_scanner_dialog")
        ) {
            if (cameraError == null && previewView != null) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )

                // Neo-brutalist viewfinder cutout with animated scan line
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val frameSizeFraction = 0.72f
                    val scanRatio = scanLineFraction

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    ) {
                        val side = (minOf(size.width, size.height) * frameSizeFraction)
                            .coerceAtLeast(180f)
                        val left = (size.width - side) / 2f
                        val top = (size.height - side) / 2f - size.height * 0.03f
                        val corner = 24.dp.toPx()

                        // Dimmed surround
                        drawRect(color = Color.Black.copy(alpha = 0.62f))

                        // Clear viewfinder aperture
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = Size(side, side),
                            cornerRadius = CornerRadius(corner, corner),
                            blendMode = BlendMode.Clear
                        )

                        // Crisp white border
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(left, top),
                            size = Size(side, side),
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Bold accent corner brackets
                        val bracketLen = 30.dp.toPx()
                        val bracketStroke = Stroke(
                            width = 5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        val bracketColor = AccentOrange

                        // Top-left
                        drawLine(bracketColor, Offset(left, top + bracketLen), Offset(left, top + corner * 0.4f), bracketStroke.width, bracketStroke.cap)
                        drawLine(bracketColor, Offset(left + corner * 0.4f, top), Offset(left + bracketLen, top), bracketStroke.width, bracketStroke.cap)
                        // Top-right
                        drawLine(bracketColor, Offset(left + side - bracketLen, top), Offset(left + side - corner * 0.4f, top), bracketStroke.width, bracketStroke.cap)
                        drawLine(bracketColor, Offset(left + side, top + corner * 0.4f), Offset(left + side, top + bracketLen), bracketStroke.width, bracketStroke.cap)
                        // Bottom-left
                        drawLine(bracketColor, Offset(left, top + side - bracketLen), Offset(left, top + side - corner * 0.4f), bracketStroke.width, bracketStroke.cap)
                        drawLine(bracketColor, Offset(left + corner * 0.4f, top + side), Offset(left + bracketLen, top + side), bracketStroke.width, bracketStroke.cap)
                        // Bottom-right
                        drawLine(bracketColor, Offset(left + side - bracketLen, top + side), Offset(left + side - corner * 0.4f, top + side), bracketStroke.width, bracketStroke.cap)
                        drawLine(bracketColor, Offset(left + side, top + side - bracketLen), Offset(left + side, top + side - corner * 0.4f), bracketStroke.width, bracketStroke.cap)

                        // Animated scan line
                        val lineY = top + side * scanRatio
                        drawLine(
                            color = AccentOrange,
                            start = Offset(left + 16.dp.toPx(), lineY),
                            end = Offset(left + side - 16.dp.toPx(), lineY),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            } else {
                // Camera error / unavailable fallback
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF5F5F3))
                        .border(2.dp, Color(0xFF111111), RoundedCornerShape(18.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDE68A))
                            .border(1.5.dp, Color(0xFF111111), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideocamOff,
                            contentDescription = null,
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Camera Unavailable",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF111111)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = cameraError.orEmpty(),
                        fontSize = 13.sp,
                        color = Color(0xFF444444),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "Close Scanner",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Top bar overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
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
                        .testTag("scanner_close_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF5F5F3))
                            .border(2.dp, Color(0xFF111111), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close scanner",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(modifier = Modifier) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 2.dp, y = 2.dp)
                            .background(Color(0xFF111111), RoundedCornerShape(12.dp))
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDE68A))
                            .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SCAN CODE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF111111)
                        )
                    }
                }

                if (hasFlash && cameraError == null) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = !isTorchEnabled
                            try {
                                boundCamera?.cameraControl?.enableTorch(next)
                                isTorchEnabled = next
                            } catch (_: Throwable) {
                                // Ignore torch failures
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("scanner_torch_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isTorchEnabled) AccentOrange else Color(0xFFF5F5F3))
                                .border(2.dp, Color(0xFF111111), CircleShape),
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

            // Bottom neo-brutalist instructions card
            if (cameraError == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 3.dp, y = 3.dp)
                            .background(Color(0xFF000000), RoundedCornerShape(16.dp))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF5F5F3))
                            .border(2.dp, Color(0xFF111111), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Point camera at any QR code or barcode",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF111111),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "100% offline • Auto-detects QR, Code 128, EAN-13 & PDF417",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF555555),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
