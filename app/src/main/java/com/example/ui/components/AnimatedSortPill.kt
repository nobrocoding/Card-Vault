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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CardSortMode
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor

@Composable
fun AnimatedSortByBankPill(
    isSortedByBank: Boolean,
    onToggleSortByBank: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedSortPill(
        sortMode = if (isSortedByBank) CardSortMode.BANK else CardSortMode.PINNED_FIRST,
        onSortModeChange = { onToggleSortByBank() },
        modifier = modifier
    )
}

@Composable
fun AnimatedSortPill(
    sortMode: CardSortMode,
    onSortModeChange: (CardSortMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var showSortMenu by remember { mutableStateOf(false) }

    val isCustomSort = sortMode != CardSortMode.PINNED_FIRST
    val iconPopScale = remember { Animatable(1f) }
    var hasInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(sortMode) {
        if (!hasInitialized) {
            hasInitialized = true
        } else {
            iconPopScale.snapTo(0.80f)
            iconPopScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val pressOffsetX by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh),
        label = "sortPillPressOffsetX"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 1.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh),
        label = "sortPillPressOffsetY"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "sortPillPressScale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isCustomSort || showSortMenu -> colors.accent
            isPressed -> colors.accent.copy(alpha = 0.85f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "sortPillBorderColor"
    )

    val innerRimAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.55f
            isCustomSort || showSortMenu -> 0.34f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "sortPillInnerRimAlpha"
    )

    val activeTint by animateColorAsState(
        targetValue = if (isCustomSort || showSortMenu) colors.accent else colors.textPrimary,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "sortPillTint"
    )

    val currentIcon: ImageVector = when (sortMode) {
        CardSortMode.PINNED_FIRST -> Icons.AutoMirrored.Filled.Sort
        CardSortMode.BANK -> Icons.Default.AccountBalance
        CardSortMode.EXPIRING_SOON -> Icons.Default.Event
    }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .tourAnchor("browse_sort_toggle")
                .offset(x = pressOffsetX, y = pressOffsetY)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(shape)
                .background(colors.surface)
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
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSortMenu = true
                    }
                )
                .heightIn(min = 36.dp)
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("sort_by_bank_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = currentIcon,
                contentDescription = "Sort cards (${sortMode.label})",
                tint = activeTint,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer {
                        scaleX = iconPopScale.value
                        scaleY = iconPopScale.value
                    }
            )
            Spacer(modifier = Modifier.width(4.dp))
            AnimatedContent(
                targetState = sortMode,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        initialOffsetY = { (it * 0.75f).toInt() }
                    ) + fadeIn(tween(180, easing = FastOutSlowInEasing))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(140, easing = FastOutSlowInEasing),
                            targetOffsetY = { -(it * 0.75f).toInt() }
                        ) + fadeOut(tween(120, easing = FastOutSlowInEasing))) using
                        SizeTransform(
                            clip = true,
                            sizeAnimationSpec = { _, _ ->
                                spring(
                                    dampingRatio = 0.76f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            }
                        )
                },
                label = "sortPillLabelMorph"
            ) { mode ->
                Text(
                    text = mode.shortLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeTint,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
            }
        }

        DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false },
            offset = DpOffset(x = 0.dp, y = 6.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.surfaceElevated,
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.5.dp, colors.border),
            modifier = Modifier
                .width(204.dp)
                .testTag("sort_options_dropdown_menu")
        ) {
            Text(
                text = "SORT CARDS",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
            HorizontalDivider(thickness = 1.dp, color = colors.subtleDivider)

            CardSortMode.entries.forEachIndexed { index, option ->
                val isSelected = option == sortMode
                val optionIcon = when (option) {
                    CardSortMode.PINNED_FIRST -> Icons.Default.PushPin
                    CardSortMode.BANK -> Icons.Default.AccountBalance
                    CardSortMode.EXPIRING_SOON -> Icons.Default.Event
                }
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.label,
                                fontSize = 13.5.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = if (isSelected) colors.accent else colors.textPrimary
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected sort order",
                                    tint = colors.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) colors.accent.copy(alpha = 0.16f) else colors.surfaceVariant
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) colors.accent.copy(alpha = 0.6f) else colors.border.copy(alpha = 0.45f),
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = optionIcon,
                                contentDescription = null,
                                tint = if (isSelected) colors.accent else colors.textPrimary,
                                modifier = Modifier
                                    .size(15.dp)
                                    .then(
                                        if (option == CardSortMode.PINNED_FIRST) Modifier.rotate(30f) else Modifier
                                    )
                            )
                        }
                    },
                    onClick = {
                        showSortMenu = false
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSortModeChange(option)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sort_option_${option.id.lowercase()}")
                )
                if (index < CardSortMode.entries.lastIndex) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.subtleDivider.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    }
}
