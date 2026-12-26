package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PassBarcodeFormat
import com.example.model.VaultPass
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.util.PassBarcodeGenerator
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ExpandedPassModal(
    pass: VaultPass?,
    onCopyCode: (VaultPass) -> Unit,
    onTogglePin: (VaultPass) -> Unit,
    onEditPass: (VaultPass) -> Unit,
    onDeletePass: (VaultPass) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pass == null) return

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val colors = VaultTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    var showMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isMaxBrightness by remember { mutableStateOf(false) }
    var sheetHeightPx by remember { mutableIntStateOf(0) }
    val dragOffsetY = remember { Animatable(0f) }

    // Capture the window's original screenBrightness once before enabling Max Brightness,
    // restore immediately when toggled OFF, and always restore on modal close/dispose.
    val originalBrightness = remember(activity) {
        activity?.window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }

    LaunchedEffect(activity, isMaxBrightness, originalBrightness) {
        val window = activity?.window ?: return@LaunchedEffect
        val params = window.attributes
        params.screenBrightness = if (isMaxBrightness) {
            1.0f
        } else {
            originalBrightness
        }
        window.attributes = params
    }

    DisposableEffect(activity, originalBrightness) {
        onDispose {
            val window = activity?.window ?: return@onDispose
            val params = window.attributes
            params.screenBrightness = originalBrightness
            window.attributes = params
        }
    }

    val generated = remember(pass.cleanCode, pass.barcodeFormat) {
        val targetWidth = if (pass.barcodeFormat == PassBarcodeFormat.QR_CODE) 800 else 1080
        val targetHeight = when (pass.barcodeFormat) {
            PassBarcodeFormat.QR_CODE -> 800
            PassBarcodeFormat.CODE_128 -> 300
            PassBarcodeFormat.EAN_13 -> 340
            PassBarcodeFormat.PDF_417 -> 360
        }
        PassBarcodeGenerator.generate(
            rawValue = pass.cleanCode,
            format = pass.barcodeFormat,
            widthPx = targetWidth,
            heightPx = targetHeight
        )
    }
    val imageBitmap = remember(generated) {
        generated?.bitmap?.asImageBitmap()
    }

    BackHandler(onBack = onDismiss)

    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val backdropAlpha = (1f - (dragOffsetY.value / (sheetHeightPx.coerceAtLeast(1) * 0.9f)))
        .coerceIn(0.15f, 1f) * 0.56f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = backdropAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("expanded_pass_modal"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, dragOffsetY.value.roundToInt().coerceAtLeast(0)) }
                .onSizeChanged { sheetHeightPx = it.height }
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colors.background)
                .border(
                    width = 2.dp,
                    color = colors.border,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .navigationBarsPadding()
        ) {
            // Pull-down handle header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (dragOffsetY.value > dismissThresholdPx) {
                                        dragOffsetY.animateTo(
                                            targetValue = sheetHeightPx.toFloat().coerceAtLeast(900f),
                                            animationSpec = tween(160)
                                        )
                                        latestOnDismiss()
                                    } else {
                                        dragOffsetY.animateTo(0f, spring())
                                    }
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                scope.launch { dragOffsetY.snapTo(next) }
                            }
                        )
                    }
                    .padding(top = 10.dp, start = 16.dp, end = 8.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.dragHandle)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(pass.colorTheme.badgeBackgroundColor)
                                    .border(1.dp, Color(0xFF111111), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = pass.badgeLabel,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                    color = pass.colorTheme.badgeTextColor
                                )
                            }
                            if (pass.isDemo) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFF111111))
                                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                        .testTag("expanded_demo_pass_badge")
                                ) {
                                    Text(
                                        text = "DEMO",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.7.sp,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pass.cleanTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pass.cleanIssuer.isNotEmpty()) {
                            Text(
                                text = pass.cleanIssuer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showMenu = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("expanded_pass_menu_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(1.5.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Pass options",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier
                                .background(colors.surface)
                                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (pass.isPinned) "Unpin Pass" else "Pin to Top",
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.PushPin, contentDescription = null, tint = AccentOrange)
                                },
                                onClick = {
                                    showMenu = false
                                    onTogglePin(pass)
                                }
                            )
                            if (!pass.isDemo) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Edit Pass",
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = colors.textPrimary)
                                    },
                                    onClick = {
                                        showMenu = false
                                        onEditPass(pass)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Copy Code",
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = colors.textPrimary)
                                },
                                onClick = {
                                    showMenu = false
                                    onCopyCode(pass)
                                }
                            )
                            HorizontalDivider(color = colors.subtleDivider)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Delete Pass",
                                        fontWeight = FontWeight.Bold,
                                        color = colors.dangerText
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = colors.dangerText)
                                },
                                onClick = {
                                    showMenu = false
                                    showDeleteConfirm = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Close",
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textSecondary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = colors.textSecondary)
                                },
                                onClick = {
                                    showMenu = false
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Full pure-white scannable barcode / QR container
                if (pass.barcodeFormat == PassBarcodeFormat.QR_CODE) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .aspectRatio(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 4.dp, y = 4.dp)
                                    .background(colors.shadow, RoundedCornerShape(20.dp))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(2.dp, Color(0xFF111111), RoundedCornerShape(20.dp))
                                    .padding(18.dp)
                                    .testTag("expanded_pass_qr_container"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (imageBitmap != null) {
                                    Image(
                                        bitmap = imageBitmap,
                                        contentDescription = "Scannable QR code for ${pass.cleanTitle}",
                                        contentScale = ContentScale.Fit,
                                        filterQuality = FilterQuality.None,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = "Unable to render QR code",
                                        fontSize = 13.sp,
                                        color = Color(0xFF555555)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = pass.cleanCode,
                            fontSize = 13.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 4.dp, y = 4.dp)
                                .background(colors.shadow, RoundedCornerShape(18.dp))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .border(2.dp, Color(0xFF111111), RoundedCornerShape(18.dp))
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (imageBitmap != null) {
                                Image(
                                    bitmap = imageBitmap,
                                    contentDescription = "Scannable barcode for ${pass.cleanTitle}",
                                    contentScale = ContentScale.FillBounds,
                                    filterQuality = FilterQuality.None,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                )
                            } else {
                                Text(
                                    text = "Unable to render barcode",
                                    fontSize = 13.sp,
                                    color = Color(0xFF555555)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = pass.cleanCode,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = Color(0xFF111111),
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (generated?.usedFallback == true) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rendered as Code 128 for compatibility",
                                    fontSize = 11.sp,
                                    color = Color(0xFF555555)
                                )
                            }
                        }
                    }
                }

                // Action Row: Max Brightness Toggle + Copy Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isMaxBrightness = !isMaxBrightness
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMaxBrightness) Color(0xFFFDE68A) else colors.surface,
                            contentColor = if (isMaxBrightness) Color(0xFF111111) else colors.textPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .testTag("pass_max_brightness_toggle")
                    ) {
                        Icon(
                            imageVector = if (isMaxBrightness) Icons.Default.BrightnessHigh else Icons.Default.BrightnessMedium,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isMaxBrightness) "Max Bright: ON" else "Max Brightness",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCopyCode(pass)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 48.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .testTag("pass_copy_code_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy Code",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Event / Auto-Delete Metadata Card (when set)
                if (pass.cleanEventDate.isNotEmpty() || pass.cleanAutoDeleteDate.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pass.cleanEventDate.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Date / Expiry: ${pass.formattedEventDate}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        if (pass.cleanAutoDeleteDate.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoDelete,
                                    contentDescription = null,
                                    tint = AccentOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Auto-delete: ${pass.formattedAutoDeleteFull}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Delete Pass?",
                    fontWeight = FontWeight.Black,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Permanently remove \"${pass.cleanTitle}\" from your vault?",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeletePass(pass)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
