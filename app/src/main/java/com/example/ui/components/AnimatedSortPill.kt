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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor

@Composable
fun AnimatedSortByBankPill(
    isSortedByBank: Boolean,
    onToggleSortByBank: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val iconPopScale = remember { Animatable(1f) }
    var hasInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(isSortedByBank) {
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
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "sortPillPressOffsetX"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 1.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "sortPillPressOffsetY"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessHigh
        ),
        label = "sortPillPressScale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isSortedByBank -> colors.accent
            isPressed -> colors.accent.copy(alpha = 0.85f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "sortPillBorderColor"
    )

    val innerRimAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.55f
            isSortedByBank -> 0.34f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "sortPillInnerRimAlpha"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSortedByBank) colors.accent else colors.textPrimary,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "sortPillIconTint"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isSortedByBank) colors.accent else colors.textPrimary,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "sortPillLabelColor"
    )

    Row(
        modifier = modifier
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
                    onToggleSortByBank()
                }
            )
            .padding(horizontal = 9.dp, vertical = 6.dp)
            .testTag("sort_by_bank_button"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AccountBalance,
            contentDescription = "Sort by Bank",
            tint = iconTint,
            modifier = Modifier
                .size(13.dp)
                .graphicsLayer {
                    scaleX = iconPopScale.value
                    scaleY = iconPopScale.value
                }
        )
        Spacer(modifier = Modifier.width(4.dp))
        AnimatedContent(
            targetState = isSortedByBank,
            transitionSpec = {
                if (targetState) {
                    // Expanding: "Bank" slides up & fades out, "Bank A-Z" slides up from below & fades in
                    (slideInVertically(
                        animationSpec = tween(210, easing = FastOutSlowInEasing),
                        initialOffsetY = { (it * 0.85f).toInt() }
                    ) + fadeIn(tween(190, easing = FastOutSlowInEasing))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(150, easing = FastOutSlowInEasing),
                            targetOffsetY = { -(it * 0.85f).toInt() }
                        ) + fadeOut(tween(130, easing = FastOutSlowInEasing)))
                } else {
                    // Contracting: "Bank A-Z" slides down & fades out, "Bank" slides down from above & fades in
                    (slideInVertically(
                        animationSpec = tween(210, easing = FastOutSlowInEasing),
                        initialOffsetY = { -(it * 0.75f).toInt() }
                    ) + fadeIn(tween(190, easing = FastOutSlowInEasing))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(150, easing = FastOutSlowInEasing),
                            targetOffsetY = { (it * 0.75f).toInt() }
                        ) + fadeOut(tween(130, easing = FastOutSlowInEasing)))
                }.using(
                    SizeTransform(
                        clip = true,
                        sizeAnimationSpec = { _, _ ->
                            spring(
                                dampingRatio = 0.76f,
                                stiffness = Spring.StiffnessMedium
                            )
                        }
                    )
                )
            },
            label = "sortPillLabelMorph"
        ) { sorted ->
            Text(
                text = if (sorted) "Bank A-Z" else "Bank",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}
