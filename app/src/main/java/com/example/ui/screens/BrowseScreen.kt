package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreditCard
import com.example.ui.components.BrandHeader
import com.example.ui.components.CreditCardStackedItem
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultTextSecondary
import kotlin.math.roundToInt

@Composable
fun BrowseScreen(
    cards: List<CreditCard>,
    onCardClick: (CreditCard) -> Unit,
    onAddCardClick: () -> Unit,
    onLockVaultClick: () -> Unit,
    isSortedByBank: Boolean = false,
    onToggleSortByBank: () -> Unit = {},
    clipboardCountdown: Int?,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var focusedIndex by remember { mutableIntStateOf(0) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("browse_screen")
    ) {
        // Top Security & Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Security badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, VaultBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Vault Security",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (clipboardCountdown != null) {
                        "${clipboardCountdown}s clear"
                    } else {
                        "AES-256 Vault"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VaultBorder
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Sort by Bank Toggle Button with tactile feedback
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSortedByBank) VaultBorder else Color.White)
                        .border(1.dp, VaultBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSortByBank()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("sort_by_bank_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = "Sort by Bank",
                        tint = if (isSortedByBank) Color.White else VaultBorder,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isSortedByBank) "Bank (A-Z)" else "Sort: Bank",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSortedByBank) Color.White else VaultBorder
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Lock vault button
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLockVaultClick()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, VaultBorder, CircleShape)
                        .testTag("lock_vault_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock Vault",
                        tint = VaultBorder,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Main Area: Interactive Cascading Card Stack
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp, bottom = 120.dp)
                .pointerInput(cards.size) {
                    if (cards.isEmpty()) return@pointerInput
                    detectDragGestures(
                        onDragEnd = {
                            dragAccumulator = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumulator += dragAmount.y
                            // Snappy swipe gesture threshold
                            val threshold = 70f
                            if (dragAccumulator > threshold) {
                                if (focusedIndex > 0) {
                                    focusedIndex--
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                dragAccumulator = 0f
                            } else if (dragAccumulator < -threshold) {
                                if (focusedIndex < cards.size - 1) {
                                    focusedIndex++
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                dragAccumulator = 0f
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
                        color = VaultBorder
                    )
                    Text(
                        text = "Tap the + button to add your first card",
                        fontSize = 14.sp,
                        color = VaultTextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                cards.forEachIndexed { index, card ->
                    val isFocused = index == focusedIndex

                    // Cascading layout formulas
                    val baseRotation = -14f + (index * 3.5f)
                    val baseOffsetY = (index * 58).dp
                    val baseOffsetX = (index * 20).dp - 25.dp

                    // Active focused card shifts and pops
                    val animatedOffsetY by animateFloatAsState(
                        targetValue = if (isFocused) (baseOffsetY.value - 12f) else baseOffsetY.value,
                        animationSpec = spring(),
                        label = "cardY"
                    )

                    val animatedOffsetX by animateFloatAsState(
                        targetValue = if (isFocused) (baseOffsetX.value - 8f) else baseOffsetX.value,
                        animationSpec = spring(),
                        label = "cardX"
                    )

                    CreditCardStackedItem(
                        card = card,
                        rotation = baseRotation,
                        isFocused = isFocused,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusedIndex = index
                            onCardClick(card)
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .aspectRatio(1.58f)
                            .offset {
                                IntOffset(
                                    x = animatedOffsetX.dp.roundToPx(),
                                    y = (animatedOffsetY.dp - 60.dp).roundToPx()
                                )
                            }
                    )
                }
            }
        }

        // Bottom Left Branding
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 32.dp)
        ) {
            BrandHeader(showEmblem = true)
        }

        // Bottom Centered Micro-Copy
        Text(
            text = "Swipe to browse. Tap to view.",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = VaultTextSecondary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .testTag("browse_micro_copy")
        )

        // Bottom Right Floating Action Button (+)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 28.dp)
                .testTag("add_card_fab_container")
        ) {
            // Drop shadow
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .offset(x = 3.dp, y = 4.dp)
                    .background(VaultBorder, CircleShape)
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
                    .size(58.dp)
                    .border(1.5.dp, VaultBorder, CircleShape)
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
