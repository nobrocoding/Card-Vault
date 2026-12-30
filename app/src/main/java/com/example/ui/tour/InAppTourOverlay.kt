package com.example.ui.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardSkyBlue
import com.example.ui.theme.VaultTheme
import kotlin.math.max

@Composable
fun InAppTourOverlay(
    currentStep: TourStep,
    onNextStep: () -> Unit,
    onSkipTour: () -> Unit,
    onCompleteTour: () -> Unit,
    isScreenshotProtectionEnabled: Boolean = false,
    onScreenshotProtectionChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val anchorRegistry = LocalTourAnchors.current
    val anchorRect = anchorRegistry.anchors[currentStep.anchorKey]

    val accentColor = if (currentStep.useBlueAccent) CardSkyBlue else AccentOrange
    val accentContentColor = if (currentStep.useBlueAccent) Color(0xFF111111) else Color.White

    val paddingPx = with(density) { currentStep.paddingDp.dp.toPx() }
    val cornerPx = with(density) { currentStep.cornerRadiusDp.dp.toPx() }
    val strokePx = with(density) { 2.5.dp.toPx() }

    val animLeft by animateFloatAsState(
        targetValue = (anchorRect?.left ?: 0f) - paddingPx,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "tourLeft"
    )
    val animTop by animateFloatAsState(
        targetValue = (anchorRect?.top ?: 0f) - paddingPx,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "tourTop"
    )
    val animWidth by animateFloatAsState(
        targetValue = if (anchorRect != null) anchorRect.width + paddingPx * 2f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "tourWidth"
    )
    val animHeight by animateFloatAsState(
        targetValue = if (anchorRect != null) anchorRect.height + paddingPx * 2f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "tourHeight"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("in_app_tour_overlay")
    ) {
        val rootHeightPx = with(density) { maxHeight.toPx() }

        // Dimmed backdrop with smooth spotlight cutout around the active anchor
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.62f))

            if (anchorRect != null && animWidth > 1f && animHeight > 1f) {
                if (currentStep.isCircularCutout) {
                    val diameter = max(animWidth, animHeight)
                    val cx = animLeft + animWidth / 2f
                    val cy = animTop + animHeight / 2f
                    drawCircle(
                        color = Color.Transparent,
                        radius = diameter / 2f,
                        center = Offset(cx, cy),
                        blendMode = BlendMode.Clear
                    )
                    drawCircle(
                        color = accentColor,
                        radius = diameter / 2f,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokePx)
                    )
                } else {
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(animLeft, animTop),
                        size = Size(animWidth, animHeight),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        blendMode = BlendMode.Clear
                    )
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(animLeft, animTop),
                        size = Size(animWidth, animHeight),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }

        // Place tooltip card cleanly above or below the spotlight cutout.
        // Keep the Passes & QR/Barcodes tooltip in the lower half so the pass preview stays visible.
        val cardAlignment = when {
            currentStep == TourStep.PASSES_AND_CODES -> Alignment.BottomCenter
            anchorRect == null -> Alignment.Center
            (anchorRect.top + anchorRect.height / 2f) > rootHeightPx * 0.52f -> Alignment.TopCenter
            else -> Alignment.BottomCenter
        }
        val extraBottomPadding by animateDpAsState(
            targetValue = if (currentStep == TourStep.PASSES_AND_CODES) 96.dp else 22.dp,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
            label = "tourBottomPadding"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = extraBottomPadding),
            contentAlignment = cardAlignment
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(tween(140, easing = FastOutSlowInEasing))
                },
                label = "tourTooltipTransition"
            ) { step ->
                val stepAccent = if (step.useBlueAccent) CardSkyBlue else AccentOrange
                val stepAccentContent = if (step.useBlueAccent) Color(0xFF111111) else Color.White
                TourTooltipCard(
                    step = step,
                    accentColor = stepAccent,
                    accentContentColor = stepAccentContent,
                    isScreenshotProtectionEnabled = isScreenshotProtectionEnabled,
                    onScreenshotProtectionChange = onScreenshotProtectionChange,
                    onNextClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (step.index >= TourStep.entries.lastIndex) {
                            onCompleteTour()
                        } else {
                            onNextStep()
                        }
                    },
                    onSkipClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipTour()
                    }
                )
            }
        }
    }
}

@Composable
private fun TourTooltipCard(
    step: TourStep,
    accentColor: Color,
    accentContentColor: Color,
    isScreenshotProtectionEnabled: Boolean,
    onScreenshotProtectionChange: (Boolean) -> Unit,
    onNextClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val isLastStep = step.index >= TourStep.entries.lastIndex
    val cardShape = RoundedCornerShape(20.dp)

    Box(modifier = Modifier.fillMaxWidth()) {
        // Hard neo-brutalist drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.5.dp)
                .background(colors.shadow, cardShape)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface)
                .border(2.dp, colors.border, cardShape)
                .padding(18.dp)
        ) {
            // Top Row: Step badge pill + Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor)
                        .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = step.badgeText,
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                        color = accentContentColor
                    )
                }

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSkipClick() }
                        .padding(horizontal = 10.dp)
                        .testTag("tour_skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Skip",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = step.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = colors.textPrimary,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = step.description,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                lineHeight = 18.sp
            )

            if (step.highlights.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    step.highlights.forEach { bullet ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                                    .border(1.dp, Color(0xFF111111), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bullet,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                lineHeight = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (step == TourStep.SETTINGS_JSON_BACKUPS) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isScreenshotProtectionEnabled) colors.successBg else colors.surfaceVariant
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (isScreenshotProtectionEnabled) colors.success else colors.border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onScreenshotProtectionChange(!isScreenshotProtectionEnabled)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("tour_screenshot_protection_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenshotMonitor,
                            contentDescription = "Screenshot Protection",
                            tint = if (isScreenshotProtectionEnabled) colors.success else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Screenshot Protection",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "FLAG_SECURE • Blocks captures & previews",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = isScreenshotProtectionEnabled,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onScreenshotProtectionChange(enabled)
                        },
                        modifier = Modifier.testTag("tour_screenshot_protection_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.success,
                            checkedBorderColor = colors.border,
                            uncheckedThumbColor = colors.textPrimary,
                            uncheckedTrackColor = colors.surface,
                            uncheckedBorderColor = colors.border
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer: Progress dots + Next / Get Started button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.semantics {
                        contentDescription = "Step ${step.index + 1} of ${TourStep.totalSteps}"
                    }
                ) {
                    repeat(TourStep.totalSteps) { index ->
                        val isCurrent = index == step.index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isCurrent) 22.dp else 8.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "tourDotWidth_$index"
                        )
                        Box(
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> accentColor
                                        index < step.index -> colors.textPrimary
                                        else -> colors.surfaceVariant
                                    }
                                )
                                .border(1.dp, colors.border, CircleShape)
                        )
                    }
                }

                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 2.dp, y = 2.5.dp)
                            .background(colors.shadow, RoundedCornerShape(12.dp))
                    )
                    Button(
                        onClick = onNextClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .testTag(if (isLastStep) "tour_finish_button" else "tour_next_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = accentContentColor
                        )
                    ) {
                        Text(
                            text = if (isLastStep) "Done" else "Next",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastStep) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
