package com.example.ui.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardSkyBlue
import com.example.ui.theme.VaultTheme
import kotlin.math.max
import kotlin.math.roundToInt

private val ScrimColor = Color(0xFF111111).copy(alpha = 0.58f)

@Composable
fun InAppTourOverlay(
    currentStep: TourStep,
    onNextStep: () -> Unit,
    onSkipTour: () -> Unit,
    onCompleteTour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val anchorRegistry = LocalTourAnchors.current
    val rawAnchorRect = anchorRegistry.anchors[currentStep.anchorKey]

    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("in_app_tour_overlay")
    ) {
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }
        val horizontalClampPx = with(density) { 10.dp.toPx() }
        val verticalClampPx = with(density) { 6.dp.toPx() }
        val stepPaddingPx = with(density) { currentStep.paddingDp.dp.toPx() }
        val gapPx = with(density) { 14.dp.toPx() }

        val computedTargetRect: Rect? = remember(
            rawAnchorRect,
            currentStep,
            rootWidthPx,
            rootHeightPx,
            stepPaddingPx
        ) {
            rawAnchorRect?.let { raw ->
                var left = raw.left - stepPaddingPx
                var top = raw.top - stepPaddingPx
                var right = raw.right + stepPaddingPx
                var bottom = raw.bottom + stepPaddingPx

                if (currentStep.isCircularCutout) {
                    val diameter = max(right - left, bottom - top)
                    val cx = (left + right) / 2f
                    val cy = (top + bottom) / 2f
                    left = cx - diameter / 2f
                    right = cx + diameter / 2f
                    top = cy - diameter / 2f
                    bottom = cy + diameter / 2f
                }

                Rect(
                    left = left.coerceIn(horizontalClampPx, (rootWidthPx - horizontalClampPx).coerceAtLeast(horizontalClampPx)),
                    top = top.coerceIn(verticalClampPx, (rootHeightPx - verticalClampPx).coerceAtLeast(verticalClampPx)),
                    right = right.coerceIn(horizontalClampPx, (rootWidthPx - horizontalClampPx).coerceAtLeast(horizontalClampPx)),
                    bottom = bottom.coerceIn(verticalClampPx, (rootHeightPx - verticalClampPx).coerceAtLeast(verticalClampPx))
                )
            }
        }

        var stableTargetRect by remember { mutableStateOf<Rect?>(null) }
        if (computedTargetRect != null) {
            stableTargetRect = computedTargetRect
        }

        val activeSpotlightTarget = stableTargetRect
        val animatedSpotlightRect: Rect? = if (activeSpotlightTarget != null) {
            val anim by animateRectAsState(
                targetValue = activeSpotlightTarget,
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "tourSpotlightRect"
            )
            anim
        } else {
            null
        }

        val targetRadiusPx = with(density) {
            if (currentStep.isCircularCutout && activeSpotlightTarget != null) {
                max(activeSpotlightTarget.width, activeSpotlightTarget.height) / 2f
            } else {
                currentStep.cornerRadiusDp.dp.toPx()
            }
        }
        val animatedRadiusPx by animateFloatAsState(
            targetValue = targetRadiusPx,
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "tourSpotlightRadius"
        )

        val highlightColor = if (currentStep.useBlueAccent) CardSkyBlue else AccentOrange

        // 1. Visual Dimmed Scrim + Animated Spotlight Cutout
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = ScrimColor)

            if (animatedSpotlightRect != null && animatedSpotlightRect.width > 1f && animatedSpotlightRect.height > 1f) {
                val corner = CornerRadius(animatedRadiusPx, animatedRadiusPx)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = animatedSpotlightRect.topLeft,
                    size = animatedSpotlightRect.size,
                    cornerRadius = corner,
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = animatedSpotlightRect.topLeft,
                    size = animatedSpotlightRect.size,
                    cornerRadius = corner,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawRoundRect(
                    color = highlightColor,
                    topLeft = Offset(
                        animatedSpotlightRect.left - 1.5.dp.toPx(),
                        animatedSpotlightRect.top - 1.5.dp.toPx()
                    ),
                    size = Size(
                        animatedSpotlightRect.width + 3.dp.toPx(),
                        animatedSpotlightRect.height + 3.dp.toPx()
                    ),
                    cornerRadius = CornerRadius(
                        animatedRadiusPx + 1.5.dp.toPx(),
                        animatedRadiusPx + 1.5.dp.toPx()
                    ),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        // 2. Touch blocker outside the cutout so users can interact directly with the highlighted target
        ScrimTouchBlocker(
            cutoutRect = animatedSpotlightRect,
            rootWidthPx = rootWidthPx,
            rootHeightPx = rootHeightPx
        )

        // 3. Smartly positioned floating Neo-Brutalist Tooltip Card
        var tooltipHeightPx by remember { mutableIntStateOf(0) }
        val topSafePx = statusBarTopPx + with(density) { 12.dp.toPx() }
        val bottomSafePx = navBarBottomPx + with(density) { 14.dp.toPx() }
        val measuredTooltipH = if (tooltipHeightPx > 0) tooltipHeightPx.toFloat() else with(density) { 180.dp.toPx() }

        val targetTooltipY: Float = if (computedTargetRect != null) {
            val spaceAbove = computedTargetRect.top - topSafePx - gapPx
            val spaceBelow = (rootHeightPx - bottomSafePx) - (computedTargetRect.bottom + gapPx)
            val preferAbove = computedTargetRect.center.y > rootHeightPx * 0.50f
            val placeAbove = if (preferAbove) {
                spaceAbove >= measuredTooltipH || spaceAbove > spaceBelow
            } else {
                spaceBelow < measuredTooltipH && spaceAbove > spaceBelow
            }

            val rawY = if (placeAbove) {
                computedTargetRect.top - gapPx - measuredTooltipH
            } else {
                computedTargetRect.bottom + gapPx
            }
            val maxY = (rootHeightPx - bottomSafePx - measuredTooltipH).coerceAtLeast(topSafePx)
            rawY.coerceIn(topSafePx, maxY)
        } else {
            ((rootHeightPx - measuredTooltipH) / 2f).coerceAtLeast(topSafePx)
        }

        val animatedTooltipY by animateFloatAsState(
            targetValue = targetTooltipY,
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "tourTooltipY"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(x = 0, y = animatedTooltipY.roundToInt()) },
            contentAlignment = Alignment.TopCenter
        ) {
            TourTooltipCard(
                step = currentStep,
                onSkip = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipTour()
                },
                onPrimaryAction = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (currentStep.index >= TourStep.entries.lastIndex) {
                        onCompleteTour()
                    } else {
                        onNextStep()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 16.dp)
                    .onSizeChanged { tooltipHeightPx = it.height }
            )
        }
    }
}

@Composable
private fun ScrimTouchBlocker(
    cutoutRect: Rect?,
    rootWidthPx: Float,
    rootHeightPx: Float
) {
    val consumeAllModifier = Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
            }
        }
    }

    if (cutoutRect == null || cutoutRect.width <= 1f || cutoutRect.height <= 1f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(consumeAllModifier)
        )
        return
    }

    val density = LocalDensity.current
    val leftPx = cutoutRect.left.coerceIn(0f, rootWidthPx)
    val topPx = cutoutRect.top.coerceIn(0f, rootHeightPx)
    val rightPx = cutoutRect.right.coerceIn(leftPx, rootWidthPx)
    val bottomPx = cutoutRect.bottom.coerceIn(topPx, rootHeightPx)

    Box(modifier = Modifier.fillMaxSize()) {
        // Top band
        if (topPx > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(with(density) { topPx.toDp() })
                    .then(consumeAllModifier)
            )
        }
        // Bottom band
        if (bottomPx < rootHeightPx) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, bottomPx.roundToInt()) }
                    .fillMaxWidth()
                    .height(with(density) { (rootHeightPx - bottomPx).coerceAtLeast(0f).toDp() })
                    .then(consumeAllModifier)
            )
        }
        // Left band beside cutout
        if (leftPx > 0f) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, topPx.roundToInt()) }
                    .width(with(density) { leftPx.toDp() })
                    .height(with(density) { (bottomPx - topPx).coerceAtLeast(0f).toDp() })
                    .then(consumeAllModifier)
            )
        }
        // Right band beside cutout
        if (rightPx < rootWidthPx) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(rightPx.roundToInt(), topPx.roundToInt()) }
                    .width(with(density) { (rootWidthPx - rightPx).coerceAtLeast(0f).toDp() })
                    .height(with(density) { (bottomPx - topPx).coerceAtLeast(0f).toDp() })
                    .then(consumeAllModifier)
            )
        }
    }
}

@Composable
private fun TourTooltipCard(
    step: TourStep,
    onSkip: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val cardShape = RoundedCornerShape(18.dp)
    val isLastStep = step.index >= TourStep.entries.lastIndex

    val badgeBg = if (step.useBlueAccent) {
        if (colors.isDark) CardSkyBlue.copy(alpha = 0.20f) else CardSkyBlue.copy(alpha = 0.26f)
    } else {
        AccentOrange.copy(alpha = 0.14f)
    }
    val badgeBorder = if (step.useBlueAccent) {
        if (colors.isDark) CardSkyBlue else Color(0xFF3A92EB)
    } else {
        AccentOrange
    }
    val badgeTextColor = if (step.useBlueAccent) {
        if (colors.isDark) CardSkyBlue else Color(0xFF1565C0)
    } else {
        AccentOrange
    }
    val activeDotColor = if (step.useBlueAccent) CardSkyBlue else AccentOrange

    Box(
        modifier = modifier.testTag("tour_tooltip_card")
    ) {
        // Hard neo-brutalist offset drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(colors.shadow, cardShape)
        )

        val tooltipSurfaceBg = if (colors.isDark) colors.surface else Color(0xFFF5F5F3)
        val gridLineColor = if (colors.isDark) {
            Color.White.copy(alpha = 0.05f)
        } else {
            Color(0xFF111111).copy(alpha = 0.055f)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(tooltipSurfaceBg)
                .border(2.dp, colors.border, cardShape)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
        ) {
            // Neo-brutalist subtle architectural grid backdrop
            Canvas(modifier = Modifier.matchParentSize()) {
                val stepPx = 18.dp.toPx()
                var x = stepPx
                while (x < size.width) {
                    drawLine(
                        color = gridLineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += stepPx
                }
                var y = stepPx
                while (y < size.height) {
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += stepPx
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 6 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 6 })
                    },
                    label = "tourTooltipContent"
                ) { animatedStep ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // STEP X OF N Pill Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeBg)
                                .border(1.dp, badgeBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 3.5.dp)
                                .testTag("tour_step_badge")
                        ) {
                            Text(
                                text = animatedStep.badgeText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.7.sp,
                                color = badgeTextColor
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = animatedStep.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = animatedStep.description,
                            fontSize = 12.5.sp,
                            lineHeight = 17.5.sp,
                            color = colors.textSecondary
                        )

                        if (animatedStep.highlights.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                animatedStep.highlights.forEach { bullet ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 5.dp)
                                                .size(6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (animatedStep.useBlueAccent) CardSkyBlue else AccentOrange)
                                                .border(0.75.dp, colors.border, RoundedCornerShape(2.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = bullet,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

            // Footer Row: Progress dots on left, Skip + Next/Finish buttons on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 7-step progress indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.semantics {
                        contentDescription = "Step ${step.index + 1} of ${TourStep.totalSteps}"
                    }
                ) {
                    repeat(TourStep.totalSteps) { index ->
                        val isActive = index == step.index
                        val isCompleted = index < step.index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isActive) 18.dp else 6.dp,
                            animationSpec = spring(
                                dampingRatio = 0.85f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "tourDotWidth_$index"
                        )
                        val dotColor = when {
                            isActive -> activeDotColor
                            isCompleted -> activeDotColor.copy(alpha = 0.45f)
                            else -> colors.subtleDivider
                        }
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                // Controls: Skip & Next / Finish
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Outlined Skip Button
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = colors.textPrimary.copy(alpha = 0.15f)),
                                role = Role.Button,
                                onClick = onSkip
                            )
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                            .testTag("tour_skip_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Skip",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    // Primary Next → / Finish Button
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.primaryActionBg)
                            .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = colors.primaryActionContent.copy(alpha = 0.2f)),
                                role = Role.Button,
                                onClick = onPrimaryAction
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("tour_next_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isLastStep) "Get Started" else "Next →",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryActionContent
                        )
                    }
                }
            }
            }
        }
    }
}
