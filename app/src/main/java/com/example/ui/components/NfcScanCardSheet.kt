package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.util.NfcCardData
import com.example.util.NfcCardReader
import com.example.util.NfcReadResult
import com.example.util.NfcStatus
import kotlinx.coroutines.delay

private sealed class NfcSheetState {
    data object Scanning : NfcSheetState()
    data object Disabled : NfcSheetState()
    data object Unsupported : NfcSheetState()
    data class Success(val data: NfcCardData) : NfcSheetState()
    data class Error(val message: String) : NfcSheetState()
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Clean neo-brutalist "Hold Card Behind Phone" dialog that reads contactless EMV cards
 * 100% offline using NfcAdapter.enableReaderMode + IsoDep.
 */
@Composable
fun NfcScanCardSheet(
    onCardRead: (NfcCardData) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors

    var sheetState by remember { mutableStateOf<NfcSheetState>(NfcSheetState.Scanning) }
    var retryToken by remember { mutableIntStateOf(0) }

    // Re-check NFC state if user returns from system NFC Settings
    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && sheetState is NfcSheetState.Disabled) {
                val status = NfcCardReader.checkNfcStatus(context)
                if (status == NfcStatus.Ready) {
                    sheetState = NfcSheetState.Scanning
                    retryToken++
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Manage NFC reader mode lifecycle cleanly
    DisposableEffect(activity, retryToken) {
        if (activity == null) {
            sheetState = NfcSheetState.Unsupported
            return@DisposableEffect onDispose {}
        }

        val status = NfcCardReader.startReading(activity) { result ->
            when (result) {
                is NfcReadResult.Success -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    sheetState = NfcSheetState.Success(result.data)
                    NfcCardReader.stopReading(activity)
                }
                is NfcReadResult.Error -> {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    sheetState = NfcSheetState.Error(result.message)
                }
            }
        }

        sheetState = when (status) {
            NfcStatus.Ready -> NfcSheetState.Scanning
            NfcStatus.Disabled -> NfcSheetState.Disabled
            NfcStatus.Unsupported -> NfcSheetState.Unsupported
        }

        onDispose {
            NfcCardReader.stopReading(activity)
        }
    }

    // Auto-apply parsed card data shortly after showing the crisp confirmation badge
    val successState = sheetState as? NfcSheetState.Success
    LaunchedEffect(successState) {
        if (successState != null) {
            delay(650L)
            onCardRead(successState.data)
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
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp)
                .testTag("nfc_scan_sheet"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                // Hard neo-brutalist offset shadow
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(colors.shadow, RoundedCornerShape(24.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.surface)
                        .border(2.dp, colors.border, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% OFFLINE NFC",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = AccentOrange
                            )
                            Text(
                                text = when (sheetState) {
                                    is NfcSheetState.Success -> "Card Detected!"
                                    is NfcSheetState.Disabled -> "Turn On NFC"
                                    is NfcSheetState.Unsupported -> "NFC Unavailable"
                                    else -> "Hold Card Behind Phone"
                                },
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.textPrimary
                            )
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("nfc_scan_close_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant)
                                    .border(1.5.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close NFC scanner",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Center status illustration
                    when (val state = sheetState) {
                        is NfcSheetState.Scanning -> {
                            PulsingNfcBadge()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Rest your contactless card flat against the upper back of your phone until it buzzes.",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFDE68A))
                                    .border(1.2.dp, Color(0xFF111111), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "CVV is never stored on the chip — enter it manually after scanning.",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111111),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is NfcSheetState.Success -> {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981).copy(alpha = 0.16f))
                                    .border(2.dp, Color(0xFF111111), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Card scanned",
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            val last4 = state.data.cardNumber.takeLast(4)
                            Text(
                                text = "${state.data.network.displayName} •••• $last4",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.textPrimary
                            )
                            if (state.data.expiryDate.isNotBlank() || state.data.holderName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = listOfNotNull(
                                        state.data.holderName.takeIf { it.isNotBlank() },
                                        state.data.expiryDate.takeIf { it.isNotBlank() }?.let { "EXP $it" }
                                    ).joinToString(" • "),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        is NfcSheetState.Disabled -> {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(AccentOrange.copy(alpha = 0.14f))
                                    .border(2.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                ContactlessNfcIcon(
                                    tint = AccentOrange,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "NFC is currently turned off. Enable NFC in your device settings to scan a card.",
                                fontSize = 13.5.sp,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentOrange)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        try {
                                            context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                                        } catch (_: Exception) {
                                            try {
                                                context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                                            } catch (_: Exception) {
                                            }
                                        }
                                    }
                                    .testTag("open_nfc_settings_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Open NFC Settings",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        is NfcSheetState.Unsupported -> {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant)
                                    .border(2.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "NFC not supported",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "This device doesn't support NFC card reading. You can still enter your card details manually.",
                                fontSize = 13.5.sp,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }

                        is NfcSheetState.Error -> {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(colors.dangerBg)
                                    .border(2.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Scan error",
                                    tint = colors.danger,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = state.message,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentOrange)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sheetState = NfcSheetState.Scanning
                                        retryToken++
                                    }
                                    .testTag("nfc_retry_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Try Again",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Cancel / Close button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceVariant)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            }
                            .testTag("nfc_cancel_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (sheetState is NfcSheetState.Unsupported) "Close" else "Cancel",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulsingNfcBadge() {
    val infinite = rememberInfiniteTransition(label = "nfcWavePulse")
    val wave1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nfcWave1"
    )
    val wave2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 530, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nfcWave2"
    )

    Box(
        modifier = Modifier.size(132.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val baseR = maxR * 0.56f
            listOf(wave1, wave2).forEach { p ->
                val radius = baseR + (maxR - baseR) * p
                val alpha = (1f - p) * 0.55f
                drawCircle(
                    color = AccentOrange.copy(alpha = alpha),
                    radius = radius,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(76.dp)
                .offset(x = 3.dp, y = 3.dp)
                .background(Color(0xFF111111), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(AccentOrange)
                .border(2.dp, Color(0xFF111111), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            ContactlessNfcIcon(
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}
