package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreditCard
import com.example.ui.components.CardHatchPatternCanvas
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.components.DemoCardsTag
import com.example.ui.components.NeubrutalistCopyButton
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme

@Composable
fun ExpandedCardModal(
    card: CreditCard?,
    allCards: List<CreditCard>,
    isCvvRevealed: Boolean,
    onToggleCvv: () -> Unit,
    onCopyNumber: (CreditCard) -> Unit,
    onCopyCardholder: (CreditCard) -> Unit,
    onCopyExpiry: (CreditCard) -> Unit,
    onCopyCvv: (CreditCard, () -> Unit) -> Unit,
    onSelectOtherCard: (CreditCard) -> Unit,
    onEditCard: (CreditCard) -> Unit,
    onDeleteCard: (CreditCard) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (card == null) return

    val colors = VaultTheme.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    var quickCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var numberCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var holderCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var expiryCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var cvvCopyTrigger by remember(card.id) { mutableIntStateOf(0) }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (colors.isDark) 0.65f else 0.45f))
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
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(colors.background)
                    .border(
                        width = 1.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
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
                        // Top bar: Clean Handle pill & options menu
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            // Centered handle pill (Tap to dismiss)
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.dragHandle)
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
                                        tint = colors.textSecondary,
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
                                        text = { Text("Delete Card", color = colors.danger) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = colors.danger, modifier = Modifier.size(18.dp))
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
                            onCopyNumber = {
                                onCopyNumber(card)
                                quickCopyTrigger++
                            },
                            onCopyHolder = {
                                onCopyCardholder(card)
                                holderCopyTrigger++
                            },
                            onCopyExpiry = {
                                onCopyExpiry(card)
                                expiryCopyTrigger++
                            },
                            onCopyCvv = {
                                onCopyCvv(card) { cvvCopyTrigger++ }
                            },
                            quickCopyTrigger = quickCopyTrigger,
                            cvvAnchorKey = "expanded_cvv_row"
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
                                    label = "Card Number",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = true,
                                    copyConfirmedTrigger = numberCopyTrigger,
                                    onClick = {
                                        onCopyNumber(card)
                                        numberCopyTrigger++
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_number_button"
                                )

                                NeubrutalistCopyButton(
                                    label = "Cardholder",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    copyConfirmedTrigger = holderCopyTrigger,
                                    onClick = {
                                        onCopyCardholder(card)
                                        holderCopyTrigger++
                                    },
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
                                    label = "Expiry Date",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    copyConfirmedTrigger = expiryCopyTrigger,
                                    onClick = {
                                        onCopyExpiry(card)
                                        expiryCopyTrigger++
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_expiry_button"
                                )

                                NeubrutalistCopyButton(
                                    label = if (isCvvRevealed) "CVV: ${card.cvv}" else "Copy CVV",
                                    icon = if (isCvvRevealed) Icons.Default.ContentCopy else Icons.Default.Lock,
                                    isPrimary = false,
                                    copyConfirmedTrigger = cvvCopyTrigger,
                                    onClick = {
                                        onCopyCvv(card) { cvvCopyTrigger++ }
                                    },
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

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Delete Card?",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove ${card.nickname} (*${card.last4}) from your vault?",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCard(card)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.secondaryActionBg,
                        contentColor = colors.secondaryActionContent
                    )
                ) {
                    Text("Cancel", color = colors.secondaryActionContent)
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
    val colors = VaultTheme.colors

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
                        .background(colors.shadow, cardShape)
                )

                // Main Tab Body
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(cardShape)
                        .background(cardItem.colorTheme.primaryColor)
                        .border(1.5.dp, colors.border, cardShape)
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
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "*${cardItem.last4}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = CardNumberFontFamily,
                                letterSpacing = (-0.5).sp,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (cardItem.bankName.isNotBlank()) {
                                Text(
                                    text = "• ${cardItem.bankName.uppercase()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = textColor.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .padding(start = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "• ${cardItem.cardType.badgeLabel}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = textColor.copy(alpha = 0.7f),
                                modifier = Modifier.padding(start = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                            if (cardItem.isDemo) {
                                Spacer(modifier = Modifier.width(5.dp))
                                DemoCardsTag(
                                    borderAccent = textColor.copy(alpha = 0.45f),
                                    compact = true,
                                    testTag = "bottom_stack_demo_cards_tag_${cardItem.id}"
                                )
                            }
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
