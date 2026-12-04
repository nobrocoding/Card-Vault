package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.CreditCard
import com.example.ui.components.BrandHeader
import com.example.ui.components.CreditCardStackedItem
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import kotlin.math.roundToInt

import androidx.compose.runtime.rememberUpdatedState

@Composable
fun BrowseScreen(
    cards: List<CreditCard>,
    onCardClick: (CreditCard) -> Unit,
    onAddCardClick: () -> Unit,
    onLockVaultClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    isSortedByBank: Boolean = false,
    onToggleSortByBank: () -> Unit = {},
    focusedIndex: Int = 0,
    onFocusedIndexChange: (Int) -> Unit = {},
    clipboardCountdown: Int?,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val safeFocusedIndex = if (cards.isEmpty()) 0 else focusedIndex.coerceIn(0, cards.lastIndex)
    val latestFocusedIndex by rememberUpdatedState(safeFocusedIndex)
    val latestOnFocusedIndexChange by rememberUpdatedState(onFocusedIndexChange)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("browse_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(2f)
        ) {
            // Top Security & Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Security badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Vault Security",
                        tint = colors.success,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (clipboardCountdown != null) {
                            "${clipboardCountdown}s clear"
                        } else {
                            "AES-256"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sort by Bank Toggle Button with tactile feedback
                    Row(
                        modifier = Modifier
                            .tourAnchor("browse_sort_toggle")
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSortedByBank) colors.selectedChipBg else colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleSortByBank()
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("sort_by_bank_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Sort by Bank",
                            tint = if (isSortedByBank) colors.selectedChipContent else colors.textPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSortedByBank) "Bank A-Z" else "Bank",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSortedByBank) colors.selectedChipContent else colors.textPrimary
                        )
                    }

                    // Settings button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSettingsClick()
                            }
                            .testTag("settings_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Vault Settings",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Lock vault button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLockVaultClick()
                            }
                            .testTag("lock_vault_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock Vault",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Main Area: Interactive Cascading Card Stack
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 68.dp, bottom = 100.dp)
                .tourAnchor("browse_card_stack")
                .clipToBounds()
                .pointerInput(cards.size) {
                    if (cards.isEmpty()) return@pointerInput
                    val densityVal = density
                    detectDragGestures(
                        onDragStart = { offset ->
                            val totalCards = cards.size
                            if (totalCards <= 1) return@detectDragGestures
                            val centerIndex = (totalCards - 1) / 2f
                            val stepY = when {
                                totalCards <= 3 -> 50f
                                totalCards <= 5 -> 38f
                                totalCards <= 7 -> 28f
                                else -> 22f
                            } * densityVal
                            val containerCenterY = size.height / 2f
                            val rawIndex = ((offset.y - containerCenterY) / stepY) + centerIndex
                            val target = rawIndex.roundToInt().coerceIn(0, totalCards - 1)
                            if (target != latestFocusedIndex) {
                                latestOnFocusedIndexChange(target)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val totalCards = cards.size
                            if (totalCards <= 1) return@detectDragGestures
                            val centerIndex = (totalCards - 1) / 2f
                            val stepY = when {
                                totalCards <= 3 -> 50f
                                totalCards <= 5 -> 38f
                                totalCards <= 7 -> 28f
                                else -> 22f
                            } * densityVal
                            val containerCenterY = size.height / 2f
                            val rawIndex = ((change.position.y - containerCenterY) / stepY) + centerIndex
                            val target = rawIndex.roundToInt().coerceIn(0, totalCards - 1)
                            if (target != latestFocusedIndex) {
                                latestOnFocusedIndexChange(target)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val totalCards = cards.size

            if (cards.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "No cards in vault yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Tap the + button to add your first card",
                        fontSize = 14.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                val centerIndex = (totalCards - 1) / 2f
                // Adaptive vertical step: compresses gracefully as more cards are added so the stack always fits cleanly
                val stepY = when {
                    totalCards <= 3 -> 50.dp
                    totalCards <= 5 -> 38.dp
                    totalCards <= 7 -> 28.dp
                    else -> 22.dp
                }

                cards.forEachIndexed { index, card ->
                    val isFocused = index == safeFocusedIndex
                    // Cascading layout formulas: symmetric, bounded fan
                    val baseOffsetY = ((index - centerIndex) * stepY.value).dp
                    val maxRotation = 14f
                    val baseRotation = if (totalCards > 1) {
                        ((index - centerIndex) / centerIndex.coerceAtLeast(1f)) * maxRotation
                    } else {
                        -6f
                    }
                    val baseOffsetX = ((index - centerIndex) * 12f).dp

                    CreditCardStackedItem(
                        card = card,
                        rotation = baseRotation,
                        isFocused = isFocused,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnFocusedIndexChange(index)
                            onCardClick(card)
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .aspectRatio(1.58f)
                            .offset {
                                IntOffset(
                                    x = baseOffsetX.roundToPx(),
                                    y = baseOffsetY.roundToPx()
                                )
                            }
                    )
                }
            }
        }

        // Dedicated Bottom Area with zIndex to always stay pristine and never be covered by cards
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, bottom = 22.dp)
                .zIndex(20f)
        ) {
            // Brand Logo & Name on Left
            BrandHeader(
                modifier = Modifier.align(Alignment.CenterStart),
                showEmblem = true
            )

            // Add Card FAB on Right
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .tourAnchor("browse_add_fab")
                    .testTag("add_card_fab_container")
            ) {
                // Drop shadow
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, CircleShape)
                )

                FloatingActionButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddCardClick()
                    },
                    shape = CircleShape,
                    containerColor = AccentOrange,
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(56.dp)
                        .border(1.5.dp, colors.border, CircleShape)
                        .testTag("add_card_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Card",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
