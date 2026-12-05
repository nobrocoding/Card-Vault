package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VaultTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AnimatedManualLockButton(
    onLockVaultClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var isLocking by remember { mutableStateOf(false) }

    // 1f = unlocked/open padlock (matching reference silhouette), 0f = snapped shut/locked
    val openProgress = remember { Animatable(0f) }
    val bodyRecoilPx = remember { Animatable(0f) }

    // Pop the padlock open smoothly when entering the unlocked vault screen
    LaunchedEffect(Unit) {
        delay(90L)
        openProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.62f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val pressOffsetX by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "lockBtnPressX"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 1.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "lockBtnPressY"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "lockBtnPressScale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isLocking -> colors.accent
            isPressed -> colors.accent.copy(alpha = 0.85f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "lockBtnBorderColor"
    )

    val innerRimAlpha by animateFloatAsState(
        targetValue = when {
            isLocking -> 0.40f
            isPressed -> 0.55f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "lockBtnInnerRimAlpha"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isLocking) colors.accent else colors.textPrimary,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "lockBtnIconColor"
    )

    val shackleFullPath = remember { Path() }
    val shackleDrawnPath = remember { Path() }
    val shackleMeasure = remember { PathMeasure() }
    val bodyPath = remember { Path() }

    Box(
        modifier = modifier
            .size(36.dp)
            .offset(x = pressOffsetX, y = pressOffsetY)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(colors.surface)
            .drawWithContent {
                drawContent()
                if (innerRimAlpha > 0.01f) {
                    val inset = 1.5.dp.toPx()
                    drawCircle(
                        color = colors.accent.copy(alpha = innerRimAlpha),
                        radius = (size.minDimension / 2f) - inset,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .border(1.dp, borderColor, CircleShape)
            .semantics {
                contentDescription = "Lock Vault"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = {
                    if (isLocking) return@clickable
                    isLocking = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        // Snap shackle shut from open -> closed
                        openProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(
                                durationMillis = 190,
                                easing = FastOutSlowInEasing
                            )
                        )
                        // Tactile mechanical latch recoil on close
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        bodyRecoilPx.animateTo(
                            targetValue = 1.5f,
                            animationSpec = tween(durationMillis = 55)
                        )
                        bodyRecoilPx.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.55f,
                                stiffness = Spring.StiffnessHigh
                            )
                        )
                        delay(55L)
                        onLockVaultClick()
                    }
                }
            )
            .testTag("lock_vault_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val strokePx = 1.65.dp.toPx()
            val progress = openProgress.value.coerceIn(0f, 1.15f)
            val recoilY = bodyRecoilPx.value * density

            val bodyTop = h * 0.46f
            val bodyBottom = h * 0.90f
            val bodyLeft = w * 0.16f
            val bodyRight = w * 0.84f

            val shackleRightX = w * 0.69f
            val shackleLeftX = w * 0.31f
            val archRadius = (shackleRightX - shackleLeftX) / 2f
            val archCenterY = bodyTop - h * 0.14f

            // 1. Animated Shackle (pivots open on right hinge & retracts left leg when open)
            shackleFullPath.reset()
            shackleDrawnPath.reset()
            shackleFullPath.moveTo(shackleRightX, bodyTop + strokePx * 0.35f)
            shackleFullPath.lineTo(shackleRightX, archCenterY)
            shackleFullPath.arcTo(
                rect = Rect(
                    left = shackleLeftX,
                    top = archCenterY - archRadius,
                    right = shackleRightX,
                    bottom = archCenterY + archRadius
                ),
                startAngleDegrees = 0f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            shackleFullPath.lineTo(shackleLeftX, bodyTop + strokePx * 0.35f)

            shackleMeasure.setPath(shackleFullPath, forceClosed = false)
            val visibleFraction = (1f - 0.30f * progress).coerceIn(0.65f, 1f)
            shackleMeasure.getSegment(
                startDistance = 0f,
                stopDistance = shackleMeasure.length * visibleFraction,
                destination = shackleDrawnPath,
                startWithMoveTo = true
            )

            translate(top = recoilY) {
                clipRect(
                    left = -w * 0.4f,
                    top = -h * 0.4f,
                    right = w * 1.4f,
                    bottom = bodyTop + strokePx * 0.15f
                ) {
                    translate(top = -h * 0.015f * progress) {
                        rotate(
                            degrees = 16f * progress,
                            pivot = Offset(shackleRightX, bodyTop)
                        ) {
                            drawPath(
                                path = shackleDrawnPath,
                                color = iconColor,
                                style = Stroke(
                                    width = strokePx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                // 2. Padlock Body (subtle top corners, deeply rounded U-bottom matching reference)
                val topRadius = CornerRadius(w * 0.10f, w * 0.10f)
                val bottomRadius = CornerRadius(w * 0.27f, w * 0.27f)
                bodyPath.reset()
                bodyPath.addRoundRect(
                    RoundRect(
                        left = bodyLeft,
                        top = bodyTop,
                        right = bodyRight,
                        bottom = bodyBottom,
                        topLeftCornerRadius = topRadius,
                        topRightCornerRadius = topRadius,
                        bottomRightCornerRadius = bottomRadius,
                        bottomLeftCornerRadius = bottomRadius
                    )
                )

                drawPath(
                    path = bodyPath,
                    color = iconColor,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 3. Keyhole (center circle + rounded vertical stem)
                val keyholeCenter = Offset(w * 0.50f, h * 0.65f)
                drawCircle(
                    color = iconColor,
                    radius = w * 0.068f,
                    center = keyholeCenter
                )
                drawLine(
                    color = iconColor,
                    start = keyholeCenter,
                    end = Offset(w * 0.50f, h * 0.77f),
                    strokeWidth = strokePx * 0.92f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
