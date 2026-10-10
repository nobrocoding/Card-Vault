package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CreditCard
import com.example.ui.components.CardHatchPatternCanvas
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.theme.ActionButtonDark
import com.example.ui.theme.ActionButtonLight
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultTextPrimary
import com.example.ui.theme.VaultTextSecondary
import kotlin.math.roundToInt

@Composable
fun ExpandedCardModal(
    card: CreditCard?,
    allCards: List<CreditCard>,
    isCvvRevealed: Boolean,
    onToggleCvv: () -> Unit,
    onCopyNumber: (CreditCard) -> Unit,
    onCopyCardholder: (CreditCard) -> Unit,
    onCopyExpiry: (CreditCard) -> Unit,
    onCopyCvv: (CreditCard) -> Unit,
    onSelectOtherCard: (CreditCard) -> Unit,
    onEditCard: (CreditCard) -> Unit,
    onDeleteCard: (CreditCard) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (card == null) return

    val haptic = LocalHapticFeedback.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    // Interactive pull-down offset tracking
    var sheetDragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedOffsetY by animateFloatAsState(
        targetValue = sheetDragOffsetY,
        label = "sheetPullDown"
    )

    val scrollState = rememberScrollState()

    // Reset drag offset when active card changes
    LaunchedEffect(card.id) {
        sheetDragOffsetY = 0f
    }

    // NestedScrollConnection ensures pulling down from anywhere in the sheet dismisses for all cards
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (sheetDragOffsetY > 0f && available.y < 0f) {
                    val consumed = available.y
                    sheetDragOffsetY = (sheetDragOffsetY + available.y).coerceAtLeast(0f)
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y > 0f && scrollState.value == 0) {
                    sheetDragOffsetY += available.y
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (sheetDragOffsetY > 90f || available.y > 800f) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDismiss()
                } else {
                    sheetDragOffsetY = 0f
                }
                return Velocity.Zero
            }
        }
    }

    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            // Main Modal Sheet Container matching Image 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f)
                    .align(Alignment.BottomCenter)
                    .offset { IntOffset(0, animatedOffsetY.roundToInt().coerceAtLeast(0)) }
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(VaultBackground)
                    .border(
                        width = 1.5.dp,
                        color = VaultBorder,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
                    .nestedScroll(nestedScrollConnection)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { /* consume click */ }
                    )
                    .navigationBarsPadding()
                    .testTag("expanded_card_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top bar: Generous Drag handle area with pull-down gesture detector for ALL cards
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (sheetDragOffsetY > 80f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDismiss()
                                            } else {
                                                sheetDragOffsetY = 0f
                                            }
                                        },
                                        onDragCancel = {
                                            sheetDragOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val newOffset = sheetDragOffsetY + dragAmount.y
                                            sheetDragOffsetY = newOffset.coerceAtLeast(0f)
                                        }
                                    )
                                }
                                .padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            // Centered Drag handle pill (Tap or pull down to exit)
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCCCCCC))
                                    .align(Alignment.Center)
                                    .clickable(onClick = onDismiss)
                                    .testTag("modal_drag_handle")
                            )

                            // Discreet 3-dot options menu on top-right
                            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("card_more_options_button")
                                    ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Options",
                                        tint = VaultTextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Card") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        },
                                        onClick = {
                                            showMenu = false
                                            onEditCard(card)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete Card", color = Color(0xFFD32F2F)) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                                        },
                                        onClick = {
                                            showMenu = false
                                            showDeleteConfirm = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Close") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                        },
                                        onClick = {
                                            showMenu = false
                                            onDismiss()
                                        }
                                    )
                                }
                            }
                        }

                        // 1. Flat Expanded Card View (with fluid pull-down exit gesture handled by nestedScroll)
                        CreditCardExpandedView(
                            card = card,
                            isCvvRevealed = isCvvRevealed,
                            onToggleCvv = onToggleCvv,
                            onCopyNumber = { onCopyNumber(card) },
                            onCopyHolder = { onCopyCardholder(card) },
                            onCopyExpiry = { onCopyExpiry(card) },
                            onCopyCvv = { onCopyCvv(card) }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // 2. Individual Copy Buttons for Card Number, Cardholder, Exp, CVV
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Row 1: Copy Number & Copy Cardholder
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeubrutalistCopyButton(
                                    label = "Copy Number",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = true,
                                    onClick = { onCopyNumber(card) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_number_button"
                                )

                                NeubrutalistCopyButton(
                                    label = "Copy Cardholder",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    onClick = { onCopyCardholder(card) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_cardholder_button"
                                )
                            }

                            // Row 2: Copy Exp & Copy CVV
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeubrutalistCopyButton(
                                    label = "Copy Exp",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    onClick = { onCopyExpiry(card) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_expiry_button"
                                )

                                NeubrutalistCopyButton(
                                    label = "Copy CVV",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    onClick = { onCopyCvv(card) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_cvv_button"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 4. Horizontal Wallet Bottom Stack (Matching Image 2 in render)
                    HorizontalWalletBottomStack(
                        cards = allCards,
                        onSelectCard = onSelectOtherCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = "Delete Card?",
                    fontWeight = FontWeight.Bold,
                    color = VaultTextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove ${card.nickname} (*${card.last4}) from your vault?",
                    color = VaultTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCard(card)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text("Cancel", color = Color.Black)
                }
            }
        )
    }
}

/**
 * Beautiful, horizontally aligned wallet stack at the bottom of Expanded View,
 * matching image.png exactly. Each card strip peeks out with clean rounded corners,
 * borders, colors, and typography.
 */
@Composable
fun HorizontalWalletBottomStack(
    cards: List<CreditCard>,
    onSelectCard: (CreditCard) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cards.isEmpty()) return
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier.testTag("wallet_bottom_stack"),
        verticalArrangement = Arrangement.spacedBy((-6).dp)
    ) {
        cards.forEachIndexed { index, cardItem ->
            val isFirst = index == 0
            val isLast = index == cards.lastIndex
            val cardShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isLast) 18.dp else 4.dp,
                bottomEnd = if (isLast) 18.dp else 4.dp
            )
            val textColor = cardItem.colorTheme.textColor

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLast) 46.dp else 40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCard(cardItem)
                        }
                    )
                    .testTag("wallet_stack_tab_${cardItem.id}")
            ) {
                // Drop shadow behind tab
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(VaultBorder, cardShape)
                )

                // Main Tab Body
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(cardShape)
                        .background(cardItem.colorTheme.primaryColor)
                        .border(1.5.dp, VaultBorder, cardShape)
                ) {
                    // Patterned lines if applicable
                    if (cardItem.colorTheme.isPatterned) {
                        CardHatchPatternCanvas(
                            lineColor = Color(0xFF2C2F36).copy(alpha = 0.5f),
                            spacing = 7.dp
                        )
                    }

                    // Tab Info: Last 4 digits + Bank on left, Expiry & Network Logo on right
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "*${cardItem.last4}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = CardNumberFontFamily,
                                letterSpacing = (-0.5).sp,
                                color = textColor
                            )
                            if (cardItem.bankName.isNotBlank()) {
                                Text(
                                    text = "• ${cardItem.bankName.uppercase()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = textColor.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(start = 6.dp),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "• ${cardItem.cardType.badgeLabel}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = textColor.copy(alpha = 0.7f),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Exp. ${cardItem.expiryDate}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CardNumberFontFamily,
                                color = textColor.copy(alpha = 0.85f),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            CardNetworkBadge(
                                network = cardItem.network,
                                isDarkCard = cardItem.colorTheme.textColor == Color.White,
                                width = 42.dp,
                                height = 22.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeubrutalistCopyButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .height(52.dp)
            .testTag("${testTag}_container")
    ) {
        // Drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.5.dp, y = 3.dp)
                .background(VaultBorder, RoundedCornerShape(14.dp))
        )

        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, VaultBorder, RoundedCornerShape(14.dp))
                .testTag(testTag),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPrimary) ActionButtonDark else ActionButtonLight,
                contentColor = if (isPrimary) Color.White else VaultBorder
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (isPrimary) Color.White else VaultBorder
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    maxLines = 1
                )
            }
        }
    }
}
