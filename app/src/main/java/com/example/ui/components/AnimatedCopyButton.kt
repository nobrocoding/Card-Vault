package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VaultTheme
import kotlinx.coroutines.delay

private const val COPY_HOLD_DURATION_MS = 1600L
private const val CHECKMARK_DRAW_DURATION_MS = 280

@Composable
fun NeubrutalistCopyButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean = false,
    copyConfirmedTrigger: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(copyConfirmedTrigger) {
        if (copyConfirmedTrigger > 0) {
            isCopied = true
            delay(COPY_HOLD_DURATION_MS)
            isCopied = false
        } else {
            isCopied = false
        }
    }

    val pressOffsetX by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "copyBtnPressOffsetX"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 2.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "copyBtnPressOffsetY"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "copyBtnPressScale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isCopied -> colors.accent
            isPressed -> colors.accent.copy(alpha = 0.85f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "copyBtnBorderColor"
    )

    val innerRimAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.55f
            isCopied -> 0.34f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "copyBtnInnerRimAlpha"
    )

    val containerColor = if (isPrimary) colors.primaryActionBg else colors.secondaryActionBg
    val idleContentColor = if (isPrimary) colors.primaryActionContent else colors.secondaryActionContent

    Box(
        modifier = modifier
            .height(52.dp)
            .testTag("${testTag}_container")
    ) {
        // Hard neo-brutalist offset shadow (remains stationary while button depresses into it)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.5.dp, y = 3.dp)
                .background(colors.shadow, shape)
        )

        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
            interactionSource = interactionSource,
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp
            ),
            modifier = Modifier
                .fillMaxSize()
                .offset(x = pressOffsetX, y = pressOffsetY)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .drawWithContent {
                    drawContent()
                    if (innerRimAlpha > 0.01f) {
                        val inset = 2.dp.toPx()
                        val corner = 12.dp.toPx()
                        drawRoundRect(
                            color = colors.accent.copy(alpha = innerRimAlpha),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = 1.25.dp.toPx())
                        )
                    }
                }
                .border(1.5.dp, borderColor, shape)
                .testTag(testTag),
            shape = shape,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = idleContentColor
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AnimatedCopyCheckIcon(
                    idleIcon = icon,
                    isCopied = isCopied,
                    copyTrigger = copyConfirmedTrigger,
                    idleTint = idleContentColor,
                    accentTint = colors.accent,
                    iconSize = 15.dp,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedCopyLabel(
                    idleLabel = label,
                    isCopied = isCopied,
                    idleColor = idleContentColor,
                    accentColor = colors.accent,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun AnimatedQuickCopyPill(
    copyConfirmedTrigger: Int = 0,
    onClick: () -> Unit,
    idleLabel: String = "Copy All",
    idleIcon: ImageVector = Icons.Default.Lock,
    idleContentDescription: String = "Copy full card details",
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(copyConfirmedTrigger) {
        if (copyConfirmedTrigger > 0) {
            isCopied = true
            delay(COPY_HOLD_DURATION_MS)
            isCopied = false
        } else {
            isCopied = false
        }
    }

    val pressOffsetX by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "quickCopyPressX"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 1.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "quickCopyPressY"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "quickCopyPressScale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isCopied -> colors.accent
            isPressed -> colors.accent.copy(alpha = 0.85f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "quickCopyBorder"
    )

    val innerRimAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.5f
            isCopied -> 0.3f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "quickCopyRimAlpha"
    )

    val idleInk = Color(0xFF111111)

    Row(
        modifier = modifier
            .offset(x = pressOffsetX, y = pressOffsetY)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(Color.White.copy(alpha = 0.88f))
            .drawWithContent {
                drawContent()
                if (innerRimAlpha > 0.01f) {
                    val inset = 1.5.dp.toPx()
                    val corner = 10.5.dp.toPx()
                    drawRoundRect(
                        color = colors.accent.copy(alpha = innerRimAlpha),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("card_quick_copy_pill"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedCopyCheckIcon(
            idleIcon = idleIcon,
            isCopied = isCopied,
            copyTrigger = copyConfirmedTrigger,
            idleTint = idleInk,
            accentTint = colors.accent,
            iconSize = 13.dp,
            strokeWidth = 1.8.dp,
            idleContentDescription = idleContentDescription
        )
        Spacer(modifier = Modifier.width(4.dp))
        AnimatedCopyLabel(
            idleLabel = idleLabel,
            isCopied = isCopied,
            idleColor = idleInk,
            accentColor = colors.accent,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AnimatedCopyCheckIcon(
    idleIcon: ImageVector,
    isCopied: Boolean,
    copyTrigger: Int,
    idleTint: Color,
    accentTint: Color,
    iconSize: Dp,
    strokeWidth: Dp,
    idleContentDescription: String? = null
) {
    val idleAlpha by animateFloatAsState(
        targetValue = if (isCopied) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (isCopied) 130 else 200,
            delayMillis = if (isCopied) 0 else 70,
            easing = FastOutSlowInEasing
        ),
        label = "copyIdleIconAlpha"
    )
    val idleScale by animateFloatAsState(
        targetValue = if (isCopied) 0.72f else 1f,
        animationSpec = tween(
            durationMillis = if (isCopied) 130 else 200,
            easing = FastOutSlowInEasing
        ),
        label = "copyIdleIconScale"
    )

    val checkProgress = remember { Animatable(0f) }
    val checkAlpha = remember { Animatable(0f) }

    LaunchedEffect(isCopied, copyTrigger) {
        if (isCopied) {
            checkProgress.snapTo(0f)
            checkAlpha.snapTo(1f)
            delay(70L)
            checkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = CHECKMARK_DRAW_DURATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        } else {
            checkAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
            )
            checkProgress.snapTo(0f)
        }
    }

    val fullPath = remember { Path() }
    val drawnPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = Modifier.size(iconSize),
        contentAlignment = Alignment.Center
    ) {
        if (idleAlpha > 0.01f) {
            Icon(
                imageVector = idleIcon,
                contentDescription = idleContentDescription,
                tint = idleTint,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = idleAlpha
                        scaleX = idleScale
                        scaleY = idleScale
                    }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = checkProgress.value
            val alpha = checkAlpha.value
            if (progress > 0f && alpha > 0.01f) {
                fullPath.reset()
                drawnPath.reset()
                fullPath.moveTo(size.width * 0.14f, size.height * 0.54f)
                fullPath.lineTo(size.width * 0.40f, size.height * 0.80f)
                fullPath.lineTo(size.width * 0.88f, size.height * 0.24f)

                pathMeasure.setPath(fullPath, forceClosed = false)
                pathMeasure.getSegment(
                    startDistance = 0f,
                    stopDistance = pathMeasure.length * progress,
                    destination = drawnPath,
                    startWithMoveTo = true
                )

                drawPath(
                    path = drawnPath,
                    color = accentTint.copy(alpha = alpha),
                    style = Stroke(
                        width = strokeWidth.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

@Composable
private fun AnimatedCopyLabel(
    idleLabel: String,
    isCopied: Boolean,
    idleColor: Color,
    accentColor: Color,
    fontSize: TextUnit
) {
    AnimatedContent(
        targetState = isCopied,
        transitionSpec = {
            if (targetState) {
                // Morph to "Copied": idle slides up & fades out, "Copied" slides up from below & fades in
                (slideInVertically(
                    animationSpec = tween(210, easing = FastOutSlowInEasing),
                    initialOffsetY = { (it * 0.85f).toInt() }
                ) + fadeIn(tween(190, easing = FastOutSlowInEasing))) togetherWith
                    (slideOutVertically(
                        animationSpec = tween(160, easing = FastOutSlowInEasing),
                        targetOffsetY = { -(it * 0.85f).toInt() }
                    ) + fadeOut(tween(140, easing = FastOutSlowInEasing)))
            } else {
                // Reset back to idle: "Copied" slides down & fades out, idle slides down from above & fades in
                (slideInVertically(
                    animationSpec = tween(210, easing = FastOutSlowInEasing),
                    initialOffsetY = { -(it * 0.75f).toInt() }
                ) + fadeIn(tween(200, easing = FastOutSlowInEasing))) togetherWith
                    (slideOutVertically(
                        animationSpec = tween(160, easing = FastOutSlowInEasing),
                        targetOffsetY = { (it * 0.75f).toInt() }
                    ) + fadeOut(tween(140, easing = FastOutSlowInEasing)))
            }.using(SizeTransform(clip = true))
        },
        label = "copyLabelMorph"
    ) { copied ->
        Text(
            text = if (copied) "Copied" else idleLabel,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = if (copied) accentColor else idleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
