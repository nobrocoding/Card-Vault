package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CreditCard
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AutoSizedCardNumber(
    cardNumber: String,
    textColor: Color,
    testTag: String = "expanded_card_number_text",
    modifier: Modifier = Modifier
) {
    // Replace spaces with non-breaking spaces (\u00A0) to guarantee zero line breaks between chunks
    val nonBreakingNumber = remember(cardNumber) {
        cardNumber.replace(' ', '\u00A0')
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        val availableWidthDp = maxWidth.value
        val charCount = nonBreakingNumber.length.coerceAtLeast(1)

        // Monospace width estimation: ~0.62em per char + letter spacing
        val calculatedSize = (availableWidthDp / (charCount * 0.65f)).coerceIn(11f, 18f)

        var fontSizeValue by remember(nonBreakingNumber, maxWidth) {
            mutableFloatStateOf(calculatedSize)
        }

        Text(
            text = nonBreakingNumber,
            fontSize = fontSizeValue.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CardNumberFontFamily,
            letterSpacing = (fontSizeValue * 0.05f).sp,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { textLayoutResult ->
                if (textLayoutResult.didOverflowWidth && fontSizeValue > 10f) {
                    fontSizeValue = (fontSizeValue - 0.5f).coerceAtLeast(10f)
                }
            },
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun CreditCardExpandedView(
    card: CreditCard,
    isCvvRevealed: Boolean,
    onToggleCvv: () -> Unit,
    onCopyNumber: () -> Unit,
    onCopyHolder: (() -> Unit)? = null,
    onCopyExpiry: (() -> Unit)? = null,
    onCopyCvv: (() -> Unit)? = null,
    quickCopyTrigger: Int = 0,
    cvvAnchorKey: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val cornerRadius = 24.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val textColor = card.colorTheme.textColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.58f)
            .testTag("expanded_card_${card.id}")
    ) {
        // Flat Drop Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 5.dp, y = 5.dp)
                .background(colors.shadow, cardShape)
        )

        // Main Card Body
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(cardShape)
                .background(card.colorTheme.primaryColor)
                .border(1.5.dp, colors.border, cardShape)
        ) {
            // Draw diagonal hatch pattern if card is patterned
            if (card.colorTheme.isPatterned) {
                CardHatchPatternCanvas(
                    lineColor = Color(0xFF2C2F36).copy(alpha = 0.5f),
                    spacing = 8.dp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Bank Name / Network & badges on left, Quick Copy pill on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerLabel = if (card.bankName.isNotBlank()) {
                        card.bankName.uppercase()
                    } else {
                        card.network.displayName
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = headerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(textColor.copy(alpha = 0.12f))
                                .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("card_type_badge_${card.cardType.name.lowercase()}")
                        ) {
                            Text(
                                text = card.cardType.badgeLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    lineHeight = 10.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                        if (card.isDemo) {
                            Spacer(modifier = Modifier.width(6.dp))
                            DemoCardsTag(
                                borderAccent = textColor.copy(alpha = 0.5f),
                                compact = true,
                                testTag = "expanded_demo_cards_tag_${card.id}"
                            )
                        }
                    }

                    AnimatedQuickCopyPill(
                        copyConfirmedTrigger = quickCopyTrigger,
                        onClick = onCopyNumber
                    )
                }

                // Middle: Card Number on left + EMV chip on center-right (matching home screen card)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = "CARD NUMBER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        AutoSizedCardNumber(
                            cardNumber = card.formattedNumber,
                            textColor = textColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    EmvChipGraphic(
                        modifier = Modifier.testTag("expanded_card_chip_${card.id}")
                    )
                }

                // Bottom: Cardholder, Expiry, CVV, and Authentic Network Logo at bottom-right (like in real life!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Cardholder
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .then(
                                if (onCopyHolder != null) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(),
                                        onClick = onCopyHolder
                                    )
                                } else Modifier
                            )
                    ) {
                        Text(
                            text = "CARDHOLDER",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = card.holderName.uppercase(),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Expiry Date
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .then(
                                if (onCopyExpiry != null) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(),
                                        onClick = onCopyExpiry
                                    )
                                } else Modifier
                            )
                    ) {
                        Text(
                            text = "EXP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = card.expiryDate,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CardNumberFontFamily,
                            color = textColor,
                            maxLines = 1
                        )
                    }

                    // CVV with Reveal action on the same baseline
                    Column(
                        modifier = Modifier.weight(0.7f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .tourAnchor(cvvAnchorKey)
                                .padding(horizontal = 2.dp, vertical = 1.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "CVV",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = textColor.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(),
                                        onClick = onToggleCvv
                                    )
                                    .testTag("cvv_reveal_button")
                            ) {
                                Text(
                                    text = if (isCvvRevealed) card.cvv else "•••",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = CardNumberFontFamily,
                                    color = textColor,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isCvvRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (isCvvRevealed) "Hide CVV" else "Reveal CVV",
                                    tint = textColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    // Payment Network Logo at Bottom-Right like in real life!
                    Box(
                        modifier = Modifier.padding(start = 2.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        CardNetworkBadge(
                            network = card.network,
                            isDarkCard = card.colorTheme.textColor == Color.White,
                            width = 44.dp,
                            height = 23.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreditCardStackedItem(
    card: CreditCard,
    rotation: Float,
    isFocused: Boolean = false,
    onClick: () -> Unit,
    quickPreviewDelayMs: Long = 0L,
    onQuickPreviewStart: (() -> Unit)? = null,
    onQuickPreviewEnd: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val cornerRadius = 20.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val textColor = card.colorTheme.textColor

    val latestOnClick by rememberUpdatedState(onClick)
    val latestQuickPreviewDelayMs by rememberUpdatedState(quickPreviewDelayMs)
    val latestOnQuickPreviewStart by rememberUpdatedState(onQuickPreviewStart)
    val latestOnQuickPreviewEnd by rememberUpdatedState(onQuickPreviewEnd)
    var isHoldingForPreview by remember { mutableStateOf(false) }

    // Smooth physical lift animation when finger moves across or focuses this card
    val liftOffsetY by animateDpAsState(
        targetValue = if (isFocused) (-14).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "cardLift"
    )

    val shadowOffset by animateDpAsState(
        targetValue = if (isFocused) 7.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "shadowLift"
    )

    val holdScale by animateFloatAsState(
        targetValue = if (isHoldingForPreview) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 520f),
        label = "cardHoldScale"
    )

    Box(
        modifier = modifier
            .offset(y = liftOffsetY)
            .rotate(rotation)
            .graphicsLayer {
                scaleX = holdScale
                scaleY = holdScale
            }
            .semantics {
                onClick {
                    latestOnClick()
                    true
                }
            }
            .pointerInput(card.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var previewStarted = false
                    var movedBeyondSlop = false
                    val holdDelay = latestQuickPreviewDelayMs
                    val holdJob = if (holdDelay > 0L && latestOnQuickPreviewStart != null) {
                        isHoldingForPreview = true
                        scope.launch {
                            delay(holdDelay)
                            if (!movedBeyondSlop) {
                                previewStarted = true
                                isHoldingForPreview = false
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnQuickPreviewStart?.invoke()
                            }
                        }
                    } else null

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                holdJob?.cancel()
                                isHoldingForPreview = false
                                if (previewStarted) {
                                    previewStarted = false
                                    change?.consume()
                                    latestOnQuickPreviewEnd?.invoke()
                                } else if (!movedBeyondSlop && change != null && !change.isConsumed) {
                                    latestOnClick()
                                }
                                break
                            }

                            val distance = (change.position - down.position).getDistance()
                            if (!previewStarted && distance > viewConfiguration.touchSlop * 1.25f) {
                                movedBeyondSlop = true
                                isHoldingForPreview = false
                                holdJob?.cancel()
                            } else if (previewStarted) {
                                change.consume()
                            }
                        }
                    } finally {
                        holdJob?.cancel()
                        isHoldingForPreview = false
                        if (previewStarted) {
                            previewStarted = false
                            latestOnQuickPreviewEnd?.invoke()
                        }
                    }
                }
            }
            .testTag("card_stack_item_${card.id}")
    ) {
        // Flat Drop Shadow - deepens as card lifts
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(colors.shadow, cardShape)
        )

        // Main Card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(card.colorTheme.primaryColor)
                .border(1.5.dp, colors.border, cardShape)
        ) {
            // Patterned texture if applicable
            if (card.colorTheme.isPatterned) {
                CardHatchPatternCanvas(
                    lineColor = Color(0xFF2C2F36).copy(alpha = 0.5f),
                    spacing = 8.dp
                )
            }

            // Visible Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row: Bank Name, Card Type, Demo tag on left; optional Nickname pill + Expiry on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (card.bankName.isNotBlank()) {
                            Text(
                                text = card.bankName.uppercase(),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = textColor.copy(alpha = 0.88f),
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        // Compact card type badge (CREDIT / DEBIT)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(textColor.copy(alpha = 0.15f))
                                .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 4.5.dp, vertical = 1.5.dp)
                                .testTag("stacked_card_type_badge_${card.id}")
                        ) {
                            Text(
                                text = card.cardType.badgeLabel,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    lineHeight = 9.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }

                        if (card.isDemo) {
                            Spacer(modifier = Modifier.width(4.dp))
                            DemoCardsTag(
                                borderAccent = textColor.copy(alpha = 0.45f),
                                compact = true,
                                testTag = "stacked_demo_cards_tag_${card.id}"
                            )
                        }
                    }

                    // Nickname pill (only when present, home screen only) + Expiry on top right
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val trimmedNickname = card.nickname.trim()
                        if (trimmedNickname.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = if (card.isDemo) 82.dp else 112.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(textColor.copy(alpha = 0.14f))
                                    .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("stacked_card_nickname_pill_${card.id}")
                            ) {
                                Text(
                                    text = trimmedNickname,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        lineHeight = 10.sp,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Exp. ${card.expiryDate}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CardNumberFontFamily,
                            color = textColor.copy(alpha = 0.9f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Middle area: EMV chip positioned on the center-right like a real-life card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    EmvChipGraphic(
                        modifier = Modifier.testTag("stacked_card_chip_${card.id}")
                    )
                }

                // Bottom block: Full card number directly above Cardholder Name & Network Logo (like a real card)
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AutoSizedCardNumber(
                        cardNumber = card.formattedNumber,
                        textColor = textColor,
                        testTag = "stacked_card_number_${card.id}",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            if (card.holderName.isNotBlank()) {
                                Text(
                                    text = card.holderName.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = textColor.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("stacked_card_holder_${card.id}")
                                )
                            }
                        }

                        // Authentic Network Logo at the bottom right
                        CardNetworkBadge(
                            network = card.network,
                            isDarkCard = card.colorTheme.textColor == Color.White,
                            width = 48.dp,
                            height = 26.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmvChipGraphic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 36.dp, height = 26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFE8C868))
            .border(1.dp, Color(0xFFC7A745), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val lineColor = Color(0xFFA58525)
            val stroke = 1.dp.toPx()
            // Horizontal contact lines
            drawLine(
                color = lineColor,
                start = Offset(0f, h * 0.34f),
                end = Offset(w * 0.34f, h * 0.34f),
                strokeWidth = stroke
            )
            drawLine(
                color = lineColor,
                start = Offset(0f, h * 0.66f),
                end = Offset(w * 0.34f, h * 0.66f),
                strokeWidth = stroke
            )
            drawLine(
                color = lineColor,
                start = Offset(w * 0.66f, h * 0.34f),
                end = Offset(w, h * 0.34f),
                strokeWidth = stroke
            )
            drawLine(
                color = lineColor,
                start = Offset(w * 0.66f, h * 0.66f),
                end = Offset(w, h * 0.66f),
                strokeWidth = stroke
            )
            // Vertical contact dividers
            drawLine(
                color = lineColor,
                start = Offset(w * 0.34f, 0f),
                end = Offset(w * 0.34f, h),
                strokeWidth = stroke
            )
            drawLine(
                color = lineColor,
                start = Offset(w * 0.66f, 0f),
                end = Offset(w * 0.66f, h),
                strokeWidth = stroke
            )
        }
    }
}

@Composable
fun CardHatchPatternCanvas(
    lineColor: Color,
    spacing: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = spacing.toPx()
        val strokeWidth = 1.6.dp.toPx()
        val maxDim = size.width + size.height
        var d = -size.height
        while (d < maxDim) {
            drawLine(
                color = lineColor,
                start = Offset(d, 0f),
                end = Offset(d + size.height, size.height),
                strokeWidth = strokeWidth
            )
            d += step
        }
    }
}

@Composable
fun DemoCardsTag(
    borderAccent: Color,
    compact: Boolean = false,
    testTag: String = "demo_cards_tag",
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(if (compact) 5.dp else 6.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF111111))
            .border(0.8.dp, borderAccent, shape)
            .padding(
                horizontal = if (compact) 5.dp else 6.dp,
                vertical = if (compact) 2.dp else 2.5.dp
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 4.dp else 5.dp)
                .clip(CircleShape)
                .background(AccentOrange)
        )
        Spacer(modifier = Modifier.width(if (compact) 3.dp else 4.dp))
        Text(
            text = "DEMO\u00A0CARDS",
            fontSize = if (compact) 7.5.sp else 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.4.sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = TextStyle(
                lineHeight = if (compact) 8.5.sp else 9.5.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}
