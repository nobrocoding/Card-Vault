package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import kotlin.math.roundToInt

/**
 * 3-state liquid-spring Add menu matching the user's hand-drawn flow sketch:
 * - State 1 (Collapsed): Circular `#FF5A2B` `+` FAB at bottom-right.
 * - State 2 (Open): Bottom-right FAB rotates 45° into `×`; two pills pop up and expand:
 *     [ ADD CARD ]
 *     [ Loyalty  ]
 * - State 3 (ADD CARD expanded): `ADD CARD` turns into a `[ × ]` collapse pill, `Loyalty`
 *   stays below, and two sub-pills pop up above (slightly stepped left, matching the sketch):
 *     [ ADD Manually ]
 *     [ ())) NFC     ]
 *     [      ×       ]
 *     [   Loyalty    ]
 */
@Composable
fun AddTypeChooserSheet(
    isVisible: Boolean,
    fabBoundsInRoot: Rect?,
    snapHidden: Boolean = false,
    onSelectPaymentCard: () -> Unit,
    onSelectPassOrTicket: () -> Unit,
    onSelectScanOcr: () -> Unit = onSelectPaymentCard,
    onDismiss: () -> Unit,
    onMorphActiveChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val navBarBottomDp = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()

    // State 2 vs State 3 (sub-menu for Add Card -> Add Manually / NFC)
    var isCardSubmenuOpen by remember { mutableStateOf(false) }

    // Always reset back to State 2 when the chooser closes so reopening starts fresh
    LaunchedEffect(isVisible) {
        if (!isVisible) {
            isCardSubmenuOpen = false
        }
    }

    // ---- State 1 <-> State 2 spring drivers ----
    val fabRotationProgress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fabRotateToClose"
    )

    val loyaltyRise by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "loyaltyBubbleRise"
    )
    val addCardRise by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow * 0.84f
        ),
        label = "addCardBubbleRise"
    )

    val loyaltyExpand by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = if (isVisible) Spring.StiffnessLow else Spring.StiffnessMedium
        ),
        label = "loyaltyPillExpand"
    )
    val addCardExpand by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = if (isVisible) Spring.StiffnessLow * 0.86f else Spring.StiffnessMedium
        ),
        label = "addCardPillExpand"
    )

    // ---- State 2 <-> State 3 spring drivers (Scan (OCR) + ADD Manually) ----
    val subOpen = isVisible && isCardSubmenuOpen
    val ocrRise by animateFloatAsState(
        targetValue = if (subOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ocrSubBubbleRise"
    )
    val manualRise by animateFloatAsState(
        targetValue = if (subOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow * 0.82f
        ),
        label = "manualSubBubbleRise"
    )
    val ocrExpand by animateFloatAsState(
        targetValue = if (subOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = if (subOpen) Spring.StiffnessLow else Spring.StiffnessMedium
        ),
        label = "ocrSubPillExpand"
    )
    val manualExpand by animateFloatAsState(
        targetValue = if (subOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = if (subOpen) Spring.StiffnessLow * 0.85f else Spring.StiffnessMedium
        ),
        label = "manualSubPillExpand"
    )

    val maxProgress = maxOf(fabRotationProgress, loyaltyRise, addCardRise, ocrRise, manualRise)
    val isMorphActive = !snapHidden && (isVisible || maxProgress > 0.01f)

    LaunchedEffect(isMorphActive) {
        onMorphActiveChange(isMorphActive)
    }

    // Back button steps smoothly: State 3 -> State 2, State 2 -> State 1
    BackHandler(enabled = isVisible) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isCardSubmenuOpen) {
            isCardSubmenuOpen = false
        } else {
            onDismiss()
        }
    }

    if (!isMorphActive) return

    val fabSizeDp = 56.dp
    val pillHeightDp = 50.dp
    val verticalGapDp = 12.dp
    val subStepLeftDp = 44.dp // Staircase indent matching the sketch

    val addCardPillWidth by animateDpAsState(
        targetValue = if (isCardSubmenuOpen) 136.dp else 166.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "addCardPillWidth"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("add_type_chooser_sheet")
    ) {
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }
        val fabSizePx = with(density) { fabSizeDp.toPx() }
        val pillHeightPx = with(density) { pillHeightDp.toPx() }
        val gapPx = with(density) { verticalGapDp.toPx() }
        val subStepLeftPx = with(density) { subStepLeftDp.toPx() }

        val fabLeftPx = fabBoundsInRoot?.left
            ?: (rootWidthPx - with(density) { 22.dp.toPx() } - fabSizePx)
        val fabTopPx = fabBoundsInRoot?.top
            ?: (rootHeightPx - with(density) { (navBarBottomDp + 22.dp).toPx() } - fabSizePx)
        val fabCenterXPx = fabLeftPx + (fabBoundsInRoot?.width ?: fabSizePx) / 2f
        val fabCenterYPx = fabTopPx + (fabBoundsInRoot?.height ?: fabSizePx) / 2f
        val mainRightEdgePx = fabCenterXPx + pillHeightPx / 2f

        // Soft full-bleed dim scrim behind the floating pills
        val scrimAlpha = (fabRotationProgress.coerceIn(0f, 1f) * 0.44f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isVisible,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isCardSubmenuOpen = false
                        onDismiss()
                    }
                )
        )

        // Subtle liquid teardrop neck bridging the anchor FAB to the Loyalty bubble as it detaches
        val bridgeT = loyaltyRise.coerceIn(0f, 1f)
        if (bridgeT in 0.04f..0.62f) {
            val bridgeAlpha = 1f - ((bridgeT - 0.16f) / 0.46f).coerceIn(0f, 1f)
            val loyaltyCenterY = fabCenterYPx - (fabSizePx / 2f + gapPx + pillHeightPx / 2f) * loyaltyRise
            val shadowPx = with(density) { 2.5.dp.toPx() }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = bridgeAlpha }
            ) {
                val rBottom = fabSizePx * 0.36f
                val rTop = pillHeightPx * 0.34f
                val waistHalfW = lerp(rBottom * 0.92f, rBottom * 0.24f, (bridgeT / 0.62f).coerceIn(0f, 1f))
                val midY = (fabCenterYPx + loyaltyCenterY) / 2f

                fun buildBridgePath(dx: Float, dy: Float): Path = Path().apply {
                    moveTo(fabCenterXPx - rBottom + dx, fabCenterYPx + dy)
                    quadraticTo(
                        fabCenterXPx - waistHalfW + dx,
                        midY + dy,
                        fabCenterXPx - rTop + dx,
                        loyaltyCenterY + dy
                    )
                    lineTo(fabCenterXPx + rTop + dx, loyaltyCenterY + dy)
                    quadraticTo(
                        fabCenterXPx + waistHalfW + dx,
                        midY + dy,
                        fabCenterXPx + rBottom + dx,
                        fabCenterYPx + dy
                    )
                    close()
                }

                drawPath(buildBridgePath(shadowPx, shadowPx), color = colors.shadow)
                drawPath(buildBridgePath(0f, 0f), color = AccentOrange)
            }
        }

        // Slot vertical centers (measured straight upward from the anchor FAB)
        val slot0CenterY = fabCenterYPx - (fabSizePx / 2f + pillHeightPx / 2f + gapPx) // Loyalty
        val slot1CenterY = slot0CenterY - (pillHeightPx + gapPx) // ADD CARD / × pill
        val slot2CenterY = slot1CenterY - (pillHeightPx + gapPx + 4.dp.value * density.density) // Scan (OCR) (staircase)
        val slot3CenterY = slot2CenterY - (pillHeightPx + gapPx) // ADD Manually (staircase)

        // Sub-menu liquid bridge emerging from the ADD CARD / × pill when State 3 opens
        val subBridgeT = ocrRise.coerceIn(0f, 1f)
        if (subBridgeT in 0.04f..0.58f) {
            val subBridgeAlpha = 1f - ((subBridgeT - 0.14f) / 0.44f).coerceIn(0f, 1f)
            val subStartCenterX = mainRightEdgePx - with(density) { 104.dp.toPx() }
            val subEndCenterX = mainRightEdgePx - subStepLeftPx - pillHeightPx / 2f
            val curSubCenterY = lerp(slot1CenterY, slot2CenterY, ocrRise)
            val curSubCenterX = lerp(subStartCenterX, subEndCenterX, ocrRise.coerceIn(0f, 1f))
            val shadowPx = with(density) { 2.dp.toPx() }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = subBridgeAlpha }
            ) {
                val r = pillHeightPx * 0.28f
                fun path(dx: Float, dy: Float): Path = Path().apply {
                    moveTo(subStartCenterX - r + dx, slot1CenterY + dy)
                    lineTo(curSubCenterX - r * 0.85f + dx, curSubCenterY + dy)
                    lineTo(curSubCenterX + r * 0.85f + dx, curSubCenterY + dy)
                    lineTo(subStartCenterX + r + dx, slot1CenterY + dy)
                    close()
                }
                drawPath(path(shadowPx, shadowPx), color = colors.shadow)
                drawPath(path(0f, 0f), color = AccentOrange)
            }
        }

        // ---- State 3 Sub-pill: ADD Manually ----
        if (manualRise.coerceIn(0f, 1f) > 0.02f) {
            val startCenterX = mainRightEdgePx - with(density) { 104.dp.toPx() }
            val targetRightEdge = mainRightEdgePx - subStepLeftPx
            val currentCenterY = lerp(slot1CenterY, slot3CenterY, manualRise)
            val currentRightEdge = lerp(startCenterX + pillHeightPx / 2f, targetRightEdge, manualRise.coerceIn(0f, 1f))

            MorphingActionPill(
                label = "ADD Manually",
                icon = Icons.Default.CreditCard,
                badgeBg = Color(0xFF1D4ED8),
                badgeTint = Color.White,
                badgeOnStart = true,
                targetWidth = 196.dp,
                pillHeightDp = pillHeightDp,
                rightEdgePx = currentRightEdge,
                centerYPx = currentCenterY,
                riseProgress = manualRise,
                expandProgress = manualExpand,
                isInteractive = isVisible && isCardSubmenuOpen && manualExpand > 0.35f,
                testTag = "chooser_payment_card_option",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isCardSubmenuOpen = false
                    onSelectPaymentCard()
                }
            )
        }

        // ---- State 3 Sub-pill: Scan (OCR) ----
        if (ocrRise.coerceIn(0f, 1f) > 0.02f) {
            val startCenterX = mainRightEdgePx - with(density) { 104.dp.toPx() }
            val targetRightEdge = mainRightEdgePx - subStepLeftPx
            val currentCenterY = lerp(slot1CenterY, slot2CenterY, ocrRise)
            val currentRightEdge = lerp(startCenterX + pillHeightPx / 2f, targetRightEdge, ocrRise.coerceIn(0f, 1f))

            MorphingActionPill(
                label = "Scan (OCR)",
                icon = Icons.Default.CameraAlt,
                badgeBg = Color(0xFFFDE68A),
                badgeTint = Color(0xFF111111),
                badgeOnStart = true,
                targetWidth = 172.dp,
                pillHeightDp = pillHeightDp,
                rightEdgePx = currentRightEdge,
                centerYPx = currentCenterY,
                riseProgress = ocrRise,
                expandProgress = ocrExpand,
                isInteractive = isVisible && isCardSubmenuOpen && ocrExpand > 0.35f,
                testTag = "chooser_scan_ocr_option",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isCardSubmenuOpen = false
                    onSelectScanOcr()
                }
            )
        }

        // ---- State 2 Primary pill: Loyalty (stays visible in both State 2 & State 3!) ----
        if (loyaltyRise.coerceIn(0f, 1f) > 0.02f) {
            val currentCenterY = lerp(fabCenterYPx, slot0CenterY, loyaltyRise)
            MorphingActionPill(
                label = "Loyalty",
                icon = Icons.Default.ConfirmationNumber,
                badgeBg = Color(0xFFFDE68A),
                badgeTint = Color(0xFF111111),
                badgeOnStart = false,
                targetWidth = 156.dp,
                pillHeightDp = pillHeightDp,
                rightEdgePx = mainRightEdgePx,
                centerYPx = currentCenterY,
                riseProgress = loyaltyRise,
                expandProgress = loyaltyExpand,
                isInteractive = isVisible && loyaltyExpand > 0.35f,
                testTag = "chooser_pass_ticket_option",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isCardSubmenuOpen = false
                    onSelectPassOrTicket()
                }
            )
        }

        // ---- State 2 / State 3 Primary pill: ADD CARD -> morphs into [ × ] pill when expanded ----
        if (addCardRise.coerceIn(0f, 1f) > 0.02f) {
            val currentCenterY = lerp(fabCenterYPx, slot1CenterY, addCardRise)
            val expandRaw = ((addCardExpand - 0.34f) / 0.66f).coerceAtLeast(0f)
            val expandClamped = expandRaw.coerceIn(0f, 1f)

            val targetWidthPx = with(density) { addCardPillWidth.toPx() }
            val currentWidthPx = lerp(pillHeightPx, targetWidthPx, expandRaw)
                .coerceAtLeast(pillHeightPx * 0.92f)
            val currentWidthDp = with(density) { currentWidthPx.toDp() }
            val leftPx = mainRightEdgePx - currentWidthPx
            val topPx = currentCenterY - pillHeightPx / 2f

            val bubbleScale = lerp(0.45f, 1f, addCardRise.coerceIn(0f, 1.08f))
            val pillShape = RoundedCornerShape(pillHeightDp / 2f)
            val surfaceColor = lerp(AccentOrange, colors.surface, expandClamped)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(x = leftPx.roundToInt(), y = topPx.roundToInt())
                    }
                    .size(width = currentWidthDp, height = pillHeightDp)
                    .graphicsLayer {
                        alpha = (addCardRise.coerceIn(0f, 1f) * 2.4f).coerceIn(0f, 1f)
                        scaleX = bubbleScale
                        scaleY = bubbleScale
                    }
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, pillShape)
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(pillShape)
                        .background(surfaceColor)
                        .border(1.5.dp, colors.border, pillShape)
                        .clickable(
                            enabled = isVisible && expandClamped > 0.25f,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isCardSubmenuOpen = !isCardSubmenuOpen
                            }
                        )
                        .testTag(if (isCardSubmenuOpen) "chooser_add_card_collapse" else "chooser_add_card_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    val contentAlpha = ((expandClamped - 0.16f) / 0.50f).coerceIn(0f, 1f)
                    if (contentAlpha > 0.01f) {
                        AnimatedContent(
                            targetState = isCardSubmenuOpen,
                            transitionSpec = {
                                (fadeIn(tween(140)) + scaleIn(
                                    initialScale = 0.72f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )) togetherWith (fadeOut(tween(110)) + scaleOut(targetScale = 0.78f))
                            },
                            modifier = Modifier.graphicsLayer { alpha = contentAlpha },
                            label = "addCardToClosePillContent"
                        ) { expanded ->
                            if (expanded) {
                                // Centered bold blue-accent × pill matching the user's sketch!
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Collapse card options",
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .width(addCardPillWidth)
                                        .padding(start = 16.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ADD CARD",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.3.sp,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(AccentOrange)
                                            .border(1.2.dp, colors.border, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CreditCard,
                                            contentDescription = "Add card options",
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Initial rising circular icon shown before pill widens
                    val bubbleIconAlpha = (1f - expandClamped * 2.4f).coerceIn(0f, 1f)
                    if (bubbleIconAlpha > 0.01f) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { alpha = bubbleIconAlpha }
                        )
                    }
                }
            }
        }

        // ---- Anchored bottom-right circular `#FF5A2B` FAB rotating `+` smoothly 45° into `×` ----
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = fabLeftPx.roundToInt(),
                        y = fabTopPx.roundToInt()
                    )
                }
                .size(fabSizeDp)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 3.dp, y = 3.dp)
                    .background(colors.shadow, CircleShape)
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(AccentOrange)
                    .border(1.5.dp, colors.border, CircleShape)
                    .clickable(enabled = isVisible) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isCardSubmenuOpen = false
                        onDismiss()
                    }
                    .testTag("add_type_chooser_close"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Close add menu",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            rotationZ = fabRotationProgress * 45f
                        }
                )
            }
        }
    }
}

@Composable
private fun MorphingActionPill(
    label: String,
    icon: ImageVector?,
    badgeBg: Color,
    badgeTint: Color,
    badgeOnStart: Boolean,
    targetWidth: Dp,
    pillHeightDp: Dp,
    rightEdgePx: Float,
    centerYPx: Float,
    riseProgress: Float,
    expandProgress: Float,
    isInteractive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = VaultTheme.colors
    val density = LocalDensity.current

    val clampedRise = riseProgress.coerceIn(0f, 1f)
    val expandRaw = ((expandProgress - 0.34f) / 0.66f).coerceAtLeast(0f)
    val expandClamped = expandRaw.coerceIn(0f, 1f)

    val pillHeightPx = with(density) { pillHeightDp.toPx() }
    val targetWidthPx = with(density) { targetWidth.toPx() }
    val currentWidthPx = lerp(pillHeightPx, targetWidthPx, expandRaw)
        .coerceAtLeast(pillHeightPx * 0.92f)
    val currentWidthDp = with(density) { currentWidthPx.toDp() }

    val leftPx = rightEdgePx - currentWidthPx
    val topPx = centerYPx - pillHeightPx / 2f

    val bubbleScale = lerp(0.45f, 1f, riseProgress.coerceIn(0f, 1.08f))
    val pillShape = RoundedCornerShape(pillHeightDp / 2f)
    val surfaceColor = lerp(AccentOrange, colors.surface, expandClamped)
    val iconBadgeBg = lerp(AccentOrange, badgeBg, expandClamped)
    val iconTint = lerp(Color.White, badgeTint, expandClamped)
    val labelAlpha = ((expandClamped - 0.16f) / 0.50f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .offset {
                IntOffset(x = leftPx.roundToInt(), y = topPx.roundToInt())
            }
            .size(width = currentWidthDp, height = pillHeightDp)
            .graphicsLayer {
                alpha = (clampedRise * 2.4f).coerceIn(0f, 1f)
                scaleX = bubbleScale
                scaleY = bubbleScale
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(colors.shadow, pillShape)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(pillShape)
                .background(surfaceColor)
                .border(1.5.dp, colors.border, pillShape)
                .clickable(enabled = isInteractive, onClick = onClick)
                .testTag(testTag),
            contentAlignment = if (badgeOnStart) Alignment.CenterStart else Alignment.CenterEnd
        ) {
            if (labelAlpha > 0.01f) {
                Row(
                    modifier = Modifier
                        .width(targetWidth)
                        .padding(
                            start = if (badgeOnStart) pillHeightDp + 2.dp else 18.dp,
                            end = if (badgeOnStart) 16.dp else pillHeightDp + 4.dp
                        )
                        .graphicsLayer {
                            alpha = labelAlpha
                            translationX = if (badgeOnStart) lerp(-14f, 0f, labelAlpha) else lerp(16f, 0f, labelAlpha)
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (badgeOnStart) Arrangement.Center else Arrangement.Start
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            val innerPadDp = lerp(0.dp, 5.dp, expandClamped)
            val innerSizeDp = pillHeightDp - innerPadDp * 2
            Box(
                modifier = Modifier
                    .padding(
                        start = if (badgeOnStart) innerPadDp else 0.dp,
                        end = if (badgeOnStart) 0.dp else innerPadDp
                    )
                    .size(innerSizeDp)
                    .clip(CircleShape)
                    .background(iconBadgeBg)
                    .then(
                        if (expandClamped > 0.15f) {
                            Modifier.border(
                                width = lerp(0.dp, 1.2.dp, expandClamped),
                                color = colors.border.copy(alpha = expandClamped),
                                shape = CircleShape
                            )
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val iconAlpha = ((clampedRise - 0.15f) / 0.45f).coerceIn(0f, 1f)
                val iconModifier = Modifier
                    .size(lerp(22.dp, 19.dp, expandClamped))
                    .graphicsLayer {
                        alpha = iconAlpha
                        val s = lerp(0.6f, 1f, iconAlpha)
                        scaleX = s
                        scaleY = s
                    }
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = iconModifier
                    )
                } else {
                    ContactlessNfcIcon(
                        tint = iconTint,
                        modifier = iconModifier
                    )
                }
            }
        }
    }
}
