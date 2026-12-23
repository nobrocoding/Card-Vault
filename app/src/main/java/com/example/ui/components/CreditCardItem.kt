package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.PushPin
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import com.example.model.CardPattern
import com.example.model.CreditCard
import com.example.model.LocalCardVisibilityConfig
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import com.example.util.CardImageStorage
import kotlin.math.PI
import kotlin.math.sin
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
    onCopyAll: (() -> Unit)? = null,
    onCopyHolder: (() -> Unit)? = null,
    onCopyExpiry: (() -> Unit)? = null,
    onCopyCvv: (() -> Unit)? = null,
    showCopyButton: Boolean = true,
    quickCopyTrigger: Int = 0,
    cvvAnchorKey: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val visibility = LocalCardVisibilityConfig.current
    val cornerRadius = 24.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val customBitmap = remember(card.customImagePath) {
        if (card.hasCustomBackground) CardImageStorage.loadBitmap(card.customImagePath)?.asImageBitmap() else null
    }
    val hasCustomPhoto = customBitmap != null
    val textColor = if (hasCustomPhoto) Color.White else card.colorTheme.textColor
    val effectiveIsDarkCard = hasCustomPhoto || card.colorTheme.isDarkCard
    val resolvedBank = card.resolvedBank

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
            if (customBitmap != null) {
                CardCustomBackgroundLayer(
                    bitmap = customBitmap,
                    blurRadiusDp = card.normalizedBlurRadius
                )
            } else if (card.colorTheme.isPatterned) {
                // Draw clipped Canvas pattern for patterned card themes
                CardPatternBackground(theme = card.colorTheme)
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
                        if (card.isPinned) {
                            CardPinBadge(
                                compact = false,
                                testTag = "expanded_card_pin_badge_${card.id}"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (visibility.showBankLogo && resolvedBank != null) {
                            BankLogoBadge(
                                bank = resolvedBank,
                                size = 22.dp,
                                cornerRadius = 6.dp,
                                borderColor = textColor.copy(alpha = 0.45f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = headerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = textColor.copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (visibility.showCardType) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(textColor.copy(alpha = 0.14f))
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
                        }
                        val trimmedTag = card.normalizedTag
                        if (trimmedTag.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            CardTagPill(
                                tag = trimmedTag,
                                compact = true,
                                maxWidthDp = 82.dp,
                                testTag = "expanded_card_tag_pill_${card.id}"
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

                    if (showCopyButton) {
                        AnimatedQuickCopyPill(
                            copyConfirmedTrigger = quickCopyTrigger,
                            onClick = onCopyAll ?: onCopyNumber
                        )
                    }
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
                        if (visibility.showCardNumber) {
                            Text(
                                text = "CARD NUMBER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = textColor.copy(alpha = 0.72f),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            AutoSizedCardNumber(
                                cardNumber = card.formattedNumber,
                                textColor = textColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmvChipGraphic(
                            modifier = Modifier.testTag("expanded_card_chip_${card.id}")
                        )
                        if (visibility.showContactless) {
                            ContactlessNfcIcon(
                                tint = textColor.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .testTag("expanded_card_contactless_${card.id}")
                            )
                        }
                    }
                }

                // Bottom: Cardholder, Expiry, CVV, and Authentic Network Logo at bottom-right (like in real life!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Cardholder
                    if (visibility.showHolderName) {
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
                                color = textColor.copy(alpha = 0.72f),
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
                    } else {
                        Spacer(modifier = Modifier.weight(1.2f))
                    }

                    // Expiry Date
                    if (visibility.showExpiryDate) {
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
                                color = textColor.copy(alpha = 0.72f),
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
                    } else {
                        Spacer(modifier = Modifier.weight(0.65f))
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
                    if (visibility.showNetworkLogo) {
                        Box(
                            modifier = Modifier.padding(start = 2.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            CardNetworkBadge(
                                network = card.network,
                                isDarkCard = effectiveIsDarkCard,
                                width = 44.dp,
                                height = 23.dp
                            )
                        }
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
    val visibility = LocalCardVisibilityConfig.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val cornerRadius = 20.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val customBitmap = remember(card.customImagePath) {
        if (card.hasCustomBackground) CardImageStorage.loadBitmap(card.customImagePath)?.asImageBitmap() else null
    }
    val hasCustomPhoto = customBitmap != null
    val textColor = if (hasCustomPhoto) Color.White else card.colorTheme.textColor
    val effectiveIsDarkCard = hasCustomPhoto || card.colorTheme.isDarkCard
    val resolvedBank = card.resolvedBank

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
            if (customBitmap != null) {
                CardCustomBackgroundLayer(
                    bitmap = customBitmap,
                    blurRadiusDp = card.normalizedBlurRadius
                )
            } else if (card.colorTheme.isPatterned) {
                // Draw clipped Canvas pattern for patterned card themes
                CardPatternBackground(theme = card.colorTheme)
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
                        if (card.isPinned) {
                            CardPinBadge(
                                compact = true,
                                testTag = "stacked_card_pin_badge_${card.id}"
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }

                        if (visibility.showBankLogo && resolvedBank != null) {
                            BankLogoBadge(
                                bank = resolvedBank,
                                size = 19.dp,
                                fontSize = if (resolvedBank.monogram.length >= 3) 6.5.sp else 8.sp,
                                cornerRadius = 5.dp,
                                borderColor = textColor.copy(alpha = 0.45f)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }

                        if (card.bankName.isNotBlank()) {
                            Text(
                                text = card.bankName.uppercase(),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = textColor.copy(alpha = 0.9f),
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        // Compact card type badge (CREDIT / DEBIT)
                        if (visibility.showCardType) {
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

                    // Nickname pill (or Tag pill if no nickname) + Expiry on top right
                    val trimmedNickname = card.nickname.trim()
                    val trimmedTag = card.normalizedTag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (visibility.showNickname && trimmedNickname.isNotEmpty()) {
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
                        } else if (trimmedTag.isNotEmpty()) {
                            CardTagPill(
                                tag = trimmedTag,
                                compact = true,
                                maxWidthDp = 82.dp,
                                testTag = "stacked_card_tag_pill_${card.id}"
                            )
                        }

                        if (visibility.showExpiryDate) {
                            Text(
                                text = "Exp. ${card.expiryDate}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CardNumberFontFamily,
                                color = textColor.copy(alpha = 0.92f),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Middle area: optional Tag pill cleanly near nickname pill (when nickname also present) + EMV chip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val trimmedNickname = card.nickname.trim()
                    val trimmedTag = card.normalizedTag
                    if (visibility.showNickname && trimmedNickname.isNotEmpty() && trimmedTag.isNotEmpty()) {
                        CardTagPill(
                            tag = trimmedTag,
                            compact = true,
                            maxWidthDp = 96.dp,
                            testTag = "stacked_card_tag_pill_${card.id}",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 5.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        EmvChipGraphic(
                            modifier = Modifier.testTag("stacked_card_chip_${card.id}")
                        )
                        if (visibility.showContactless) {
                            ContactlessNfcIcon(
                                tint = textColor.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(18.dp)
                                    .testTag("stacked_card_contactless_${card.id}")
                            )
                        }
                    }
                }

                // Bottom block: Full card number directly above Cardholder Name & Network Logo (like a real card)
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (visibility.showCardNumber) {
                        AutoSizedCardNumber(
                            cardNumber = card.formattedNumber,
                            textColor = textColor,
                            testTag = "stacked_card_number_${card.id}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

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
                            if (visibility.showHolderName && card.holderName.isNotBlank()) {
                                Text(
                                    text = card.holderName.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = textColor.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("stacked_card_holder_${card.id}")
                                )
                            }
                        }

                        // Authentic Network Logo at the bottom right
                        if (visibility.showNetworkLogo) {
                            CardNetworkBadge(
                                network = card.network,
                                isDarkCard = effectiveIsDarkCard,
                                width = 48.dp,
                                height = 26.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardCustomBackgroundLayer(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    blurRadiusDp: Float
) {
    val safeBlur = blurRadiusDp.coerceIn(0f, 24f)
    val imageModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && safeBlur > 0f) {
        Modifier
            .fillMaxSize()
            .blur(radius = safeBlur.dp)
    } else {
        Modifier.fillMaxSize()
    }

    Image(
        bitmap = bitmap,
        contentDescription = "Custom card background",
        contentScale = ContentScale.Crop,
        modifier = imageModifier
    )

    // Smooth scrim keeps foreground card text high-contrast over any imported photo.
    // On API < 31 where RenderEffect blur is unavailable, scale scrim opacity smoothly.
    val scrimAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        0.28f + (safeBlur / 24f) * 0.14f
    } else {
        0.28f + (safeBlur / 24f) * 0.36f
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
    )
}

@Composable
fun ContactlessNfcIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.11f).coerceAtLeast(1.4.dp.toPx())
        val cy = size.height * 0.5f
        val baseX = size.width * 0.12f
        val radii = listOf(0.24f, 0.44f, 0.64f, 0.84f)
        radii.forEach { frac ->
            val r = size.minDimension * frac * 0.88f
            drawArc(
                color = tint,
                startAngle = -38f,
                sweepAngle = 76f,
                useCenter = false,
                topLeft = Offset(baseX - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun CardPinBadge(
    compact: Boolean = false,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    val boxSize = if (compact) 18.dp else 20.dp
    val iconSize = if (compact) 11.dp else 12.dp
    val shape = RoundedCornerShape(6.dp)
    val inkBorder = Color(0xFF111111)

    Box(
        modifier = modifier
            .size(boxSize)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 1.5.dp, y = 1.5.dp)
                .background(inkBorder, shape)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(AccentOrange)
                .border(1.dp, inkBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = "Pinned card",
                tint = Color.White,
                modifier = Modifier
                    .size(iconSize)
                    .rotate(35f)
            )
        }
    }
}

@Composable
fun CardTagPill(
    tag: String,
    compact: Boolean = false,
    maxWidthDp: Dp = 92.dp,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    val cleanTag = tag.trim()
    if (cleanTag.isEmpty()) return
    val shape = RoundedCornerShape(6.dp)
    val inkBorder = Color(0xFF111111)
    val pillBg = Color(0xFFF5F5F3)

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 1.5.dp, y = 1.5.dp)
                .background(inkBorder, shape)
        )
        Row(
            modifier = Modifier
                .widthIn(max = maxWidthDp)
                .clip(shape)
                .background(pillBg)
                .border(1.dp, inkBorder, shape)
                .padding(horizontal = if (compact) 5.5.dp else 7.dp, vertical = if (compact) 2.dp else 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
            Text(
                text = "#",
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.Black,
                color = AccentOrange,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    lineHeight = 9.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
            Text(
                text = cleanTag,
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = inkBorder,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    lineHeight = 9.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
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
fun CardPatternBackground(
    theme: CardColorTheme,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    when (theme.pattern) {
        CardPattern.NONE -> Unit
        CardPattern.DIAGONAL -> {
            when (theme) {
                CardColorTheme.PATTERNED -> {
                    CardHatchPatternCanvas(
                        lineColor = theme.patternColor,
                        spacing = if (compact) 5.dp else 8.dp,
                        modifier = modifier
                    )
                }
                CardColorTheme.GOLD_METAL -> {
                    CardDiagonalBandCanvas(
                        lineColor = theme.patternColor,
                        spacing = if (compact) 7.dp else 14.dp,
                        strokeWidth = if (compact) 3.dp else 6.dp,
                        modifier = modifier
                    )
                }
                else -> {
                    // CYBER_YELLOW and any future diagonal themes: crisp high-contrast-friendly diagonal stripes
                    CardDiagonalBandCanvas(
                        lineColor = theme.patternColor,
                        spacing = if (compact) 6.dp else 11.dp,
                        strokeWidth = if (compact) 2.2.dp else 4.dp,
                        modifier = modifier
                    )
                }
            }
        }
        CardPattern.DOTS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 7.dp else 14.dp).toPx()
                val radius = (if (compact) 1.3.dp else 2.dp).toPx()
                val offset = step * 0.5f
                var y = offset
                while (y < size.height + radius) {
                    var x = offset
                    while (x < size.width + radius) {
                        drawCircle(
                            color = theme.patternColor,
                            radius = radius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
        }
        CardPattern.GRID -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 8.dp else 18.dp).toPx()
                val strokeWidth = (if (compact) 0.8.dp else 1.dp).toPx()
                var x = step
                while (x < size.width) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokeWidth
                    )
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                    y += step
                }
            }
        }
        CardPattern.CROSSHATCH -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 6.dp else 11.dp).toPx()
                val strokeWidth = (if (compact) 0.9.dp else 1.2.dp).toPx()
                val maxDim = size.width + size.height
                var d = -size.height
                while (d < maxDim) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, 0f),
                        end = Offset(d + size.height, size.height),
                        strokeWidth = strokeWidth
                    )
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, size.height),
                        end = Offset(d + size.height, 0f),
                        strokeWidth = strokeWidth
                    )
                    d += step
                }
            }
        }
        CardPattern.WAVES -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val waveCount = if (compact) 4 else 6
                val strokeWidth = (if (compact) 1.2.dp else 1.8.dp).toPx()
                val amplitude = (if (compact) 3.dp else 7.dp).toPx()
                val verticalStep = size.height / (waveCount + 1)
                for (i in 1..waveCount) {
                    val baseY = verticalStep * i
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        quadraticTo(
                            size.width * 0.5f,
                            baseY + amplitude,
                            size.width,
                            baseY
                        )
                    }
                    drawPath(
                        path = path,
                        color = theme.patternColor,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }
        CardPattern.BLUEPRINT -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 8.dp else 18.dp).toPx()
                val gridStroke = (if (compact) 0.8.dp else 1.dp).toPx()
                var x = step
                while (x < size.width) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = gridStroke
                    )
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = gridStroke
                    )
                    y += step
                }
                // Crisp technical top-right blueprint arc
                val arcCenter = Offset(size.width * 0.90f, size.height * 0.14f)
                val arcRadius = size.height * (if (compact) 0.58f else 0.50f)
                drawCircle(
                    color = theme.secondaryPatternColor,
                    radius = arcRadius,
                    center = arcCenter,
                    style = Stroke(width = (if (compact) 1.1.dp else 1.6.dp).toPx())
                )
            }
        }
        CardPattern.VERTICAL_BANDS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val bandWidth = (if (compact) 7.dp else 22.dp).toPx()
                val pitch = bandWidth * 2f
                var x = bandWidth * 0.5f
                while (x < size.width) {
                    drawRect(
                        color = theme.patternColor,
                        topLeft = Offset(x, 0f),
                        size = Size(bandWidth, size.height)
                    )
                    x += pitch
                }
            }
        }
        CardPattern.BRUSHED -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 2.2.dp else 3.dp).toPx()
                val strokeWidth = (if (compact) 0.75.dp else 1.dp).toPx()
                var y = step * 0.5f
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                    y += step
                }
            }
        }
        CardPattern.ARCS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.98f, size.height * 0.98f)
                val strokeWidth = (if (compact) 1.2.dp else 2.dp).toPx()
                val radii = listOf(0.42f, 0.68f, 0.94f)
                radii.forEach { factor ->
                    drawCircle(
                        color = theme.patternColor,
                        radius = size.height * factor,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }
        CardPattern.HALFTONE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 6.5.dp else 13.dp).toPx()
                val baseRadius = (if (compact) 1.15.dp else 1.8.dp).toPx()
                val offset = step * 0.5f
                var y = offset
                while (y < size.height + baseRadius) {
                    var x = offset
                    while (x < size.width + baseRadius) {
                        drawCircle(
                            color = theme.patternColor,
                            radius = baseRadius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
        }
        CardPattern.DUAL_EDGE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val barWidth = (if (compact) 3.5.dp else 5.5.dp).toPx()
                drawRect(
                    color = theme.patternColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(barWidth, size.height)
                )
                drawRect(
                    color = theme.secondaryPatternColor,
                    topLeft = Offset(barWidth, 0f),
                    size = Size(barWidth, size.height)
                )
            }
        }
        CardPattern.GRAPH_GRID -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 6.5.dp else 13.dp).toPx()
                val strokeWidth = (if (compact) 0.75.dp else 1.dp).toPx()
                var x = step
                while (x < size.width) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokeWidth
                    )
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                    y += step
                }
            }
        }
        CardPattern.DUOTONE_SPLIT -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val topSplitX = size.width * (if (compact) 0.56f else 0.48f)
                val bottomSplitX = size.width * (if (compact) 0.30f else 0.25f)
                val path = Path().apply {
                    moveTo(topSplitX, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(bottomSplitX, size.height)
                    close()
                }
                drawPath(
                    path = path,
                    color = theme.patternColor
                )
            }
        }
        CardPattern.CHEVRON -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val chevronCount = if (compact) 4 else 5
                val strokeWidth = (if (compact) 1.3.dp else 2.dp).toPx()
                val dip = size.height * (if (compact) 0.14f else 0.11f)
                val verticalStep = size.height / (chevronCount + 0.5f)
                for (i in 0..chevronCount) {
                    val baseY = verticalStep * i + (verticalStep * 0.15f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        lineTo(size.width * 0.5f, baseY + dip)
                        lineTo(size.width, baseY)
                    }
                    drawPath(
                        path = path,
                        color = theme.patternColor,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }
        CardPattern.CORNER_TRIANGLES -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                // Top-right geometric triangle
                val topRightPath = Path().apply {
                    moveTo(size.width * 0.66f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.50f)
                    close()
                }
                drawPath(path = topRightPath, color = theme.patternColor)

                // Bottom-left geometric triangle
                val bottomLeftPath = Path().apply {
                    moveTo(0f, size.height * 0.60f)
                    lineTo(size.width * 0.26f, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = bottomLeftPath, color = theme.patternColor)
            }
        }
        CardPattern.DIAMOND -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 8.dp else 22.dp).toPx()
                val strokeWidth = (if (compact) 0.9.dp else 1.4.dp).toPx()
                val maxDim = size.width + size.height
                var d = -size.height
                while (d < maxDim) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, 0f),
                        end = Offset(d + size.height, size.height),
                        strokeWidth = strokeWidth
                    )
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, size.height),
                        end = Offset(d + size.height, 0f),
                        strokeWidth = strokeWidth
                    )
                    d += step
                }
            }
        }
        CardPattern.PRISM_FACETS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val colWidth = (if (compact) 9.dp else 26.dp).toPx()
                val strokeWidth = (if (compact) 0.9.dp else 1.4.dp).toPx()
                var x = colWidth * 0.5f
                while (x < size.width + colWidth) {
                    // Vertical facet ridge
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokeWidth
                    )
                    // Tilted prism triangle facet edge
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, size.height),
                        end = Offset(x + colWidth * 0.72f, 0f),
                        strokeWidth = strokeWidth
                    )
                    x += colWidth
                }
            }
        }
        CardPattern.UPPER_BAND -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val bandTop = size.height * (if (compact) 0.28f else 0.24f)
                val bandHeight = size.height * (if (compact) 0.22f else 0.14f)
                drawRect(
                    color = theme.patternColor,
                    topLeft = Offset(0f, bandTop),
                    size = Size(size.width, bandHeight)
                )
            }
        }
        CardPattern.CORNER_CHECKER -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val rows = 3
                val cols = if (compact) 3 else 4
                val cell = size.height * (if (compact) 0.22f else 0.11f)
                val startX = size.width - cols * cell
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if ((r + c) % 2 == 0) {
                            drawRect(
                                color = theme.patternColor,
                                topLeft = Offset(startX + c * cell, r * cell),
                                size = Size(cell, cell)
                            )
                        }
                    }
                }
            }
        }
        CardPattern.PINSTRIPE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 4.5.dp else 10.dp).toPx()
                val strokeWidth = (if (compact) 1.dp else 1.4.dp).toPx()
                var y = step * 0.5f
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                    y += step
                }
            }
        }
        CardPattern.RADAR_ARCS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val center = Offset(size.width, size.height * 0.50f)
                val strokeWidth = (if (compact) 1.dp else 1.5.dp).toPx()
                val radii = listOf(0.28f, 0.52f, 0.76f, 1.00f)
                radii.forEach { factor ->
                    drawCircle(
                        color = theme.patternColor,
                        radius = size.height * factor,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }
        CardPattern.SUNBURST_RAYS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val origin = Offset(size.width, size.height)
                val strokeWidth = (if (compact) 2.2.dp else 5.dp).toPx()
                val rayTargets = listOf(
                    Offset(size.width * 0.64f, 0f),
                    Offset(size.width * 0.28f, size.height * 0.34f),
                    Offset(size.width * 0.86f, 0f)
                )
                rayTargets.forEach { target ->
                    drawLine(
                        color = theme.patternColor,
                        start = origin,
                        end = target,
                        strokeWidth = strokeWidth
                    )
                }
            }
        }
        CardPattern.LUXURY_FRAME -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                if (compact) {
                    val outerRadius = (size.minDimension * 0.38f)
                    val innerRadius = (size.minDimension * 0.27f)
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawCircle(
                        color = theme.patternColor,
                        radius = outerRadius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = theme.secondaryPatternColor,
                        radius = innerRadius,
                        center = center,
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                } else {
                    val outerInset = 7.dp.toPx()
                    val innerInset = 10.5.dp.toPx()
                    val strokeThin = 1.dp.toPx()
                    // Outer inset gilded border
                    drawRoundRect(
                        color = theme.patternColor,
                        topLeft = Offset(outerInset, outerInset),
                        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = strokeThin)
                    )
                    // Inner inset gilded border
                    drawRoundRect(
                        color = theme.patternColor.copy(alpha = 0.72f),
                        topLeft = Offset(innerInset, innerInset),
                        size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
                        style = Stroke(width = strokeThin)
                    )
                    // Compact corner L-brackets in gold accent clear of card text margins
                    val bracketInset = 6.dp.toPx()
                    val arm = 12.dp.toPx()
                    val bracketStroke = 1.6.dp.toPx()
                    val left = bracketInset
                    val top = bracketInset
                    val right = size.width - bracketInset
                    val bottom = size.height - bracketInset

                    // Top-left L
                    drawLine(theme.secondaryPatternColor, Offset(left, top + arm), Offset(left, top), bracketStroke)
                    drawLine(theme.secondaryPatternColor, Offset(left, top), Offset(left + arm, top), bracketStroke)
                    // Top-right L
                    drawLine(theme.secondaryPatternColor, Offset(right - arm, top), Offset(right, top), bracketStroke)
                    drawLine(theme.secondaryPatternColor, Offset(right, top), Offset(right, top + arm), bracketStroke)
                    // Bottom-left L
                    drawLine(theme.secondaryPatternColor, Offset(left, bottom - arm), Offset(left, bottom), bracketStroke)
                    drawLine(theme.secondaryPatternColor, Offset(left, bottom), Offset(left + arm, bottom), bracketStroke)
                    // Bottom-right L
                    drawLine(theme.secondaryPatternColor, Offset(right - arm, bottom), Offset(right, bottom), bracketStroke)
                    drawLine(theme.secondaryPatternColor, Offset(right, bottom), Offset(right, bottom - arm), bracketStroke)
                }
            }
        }
        CardPattern.SILK_CONTOURS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val contourCount = if (compact) 4 else 6
                val strokeWidth = (if (compact) 1.dp else 1.25.dp).toPx()
                val amplitude = (if (compact) 2.5.dp else 6.5.dp).toPx()
                val verticalStep = size.height / (contourCount + 1)
                val xStep = (if (compact) 3.dp else 5.dp).toPx()
                for (i in 1..contourCount) {
                    val baseY = verticalStep * i
                    val phase = i * 0.85
                    val path = Path()
                    var x = 0f
                    var first = true
                    while (x <= size.width + xStep) {
                        val normalizedX = (x / size.width.coerceAtLeast(1f)).toDouble()
                        val y = baseY + (sin(normalizedX * 2.0 * PI + phase) * amplitude).toFloat()
                        if (first) {
                            path.moveTo(x, y)
                            first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        x += xStep
                    }
                    drawPath(
                        path = path,
                        color = theme.patternColor,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }
        CardPattern.FINE_LATTICE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 6.5.dp else 15.dp).toPx()
                val strokeWidth = (if (compact) 0.8.dp else 1.dp).toPx()
                val maxDim = size.width + size.height
                var d = -size.height
                while (d < maxDim) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, 0f),
                        end = Offset(d + size.height, size.height),
                        strokeWidth = strokeWidth
                    )
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(d, size.height),
                        end = Offset(d + size.height, 0f),
                        strokeWidth = strokeWidth
                    )
                    d += step
                }
            }
        }
        CardPattern.LINEN_WEAVE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 4.5.dp else 8.dp).toPx()
                val strokeWidth = (if (compact) 0.7.dp else 0.85.dp).toPx()
                var x = step * 0.5f
                while (x < size.width) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokeWidth
                    )
                    x += step
                }
                var y = step * 0.5f
                while (y < size.height) {
                    drawLine(
                        color = theme.patternColor.copy(alpha = 0.85f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                    y += step
                }
            }
        }
        CardPattern.CREST_SASH -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val sashStroke = (if (compact) 1.2.dp else 1.5.dp).toPx()
                val sashStep = (if (compact) 4.dp else 8.dp).toPx()
                val sashCount = if (compact) 3 else 5
                val baseOffset = size.width * (if (compact) 0.52f else 0.72f)
                for (i in 0 until sashCount) {
                    val startX = baseOffset + i * sashStep
                    val span = size.width - startX
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(startX, 0f),
                        end = Offset(size.width, span),
                        strokeWidth = sashStroke
                    )
                }
                if (!compact) {
                    val inset = 8.dp.toPx()
                    drawRoundRect(
                        color = theme.patternColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
        }
        CardPattern.VERTICAL_GROOVES -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                val step = (if (compact) 3.8.dp else 7.dp).toPx()
                val strokeWidth = (if (compact) 0.9.dp else 1.15.dp).toPx()
                var x = step * 0.5f
                while (x < size.width) {
                    drawLine(
                        color = theme.patternColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokeWidth
                    )
                    x += step
                }
            }
        }
    }
}

@Composable
private fun CardDiagonalBandCanvas(
    lineColor: Color,
    spacing: Dp,
    strokeWidth: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = spacing.toPx()
        val stroke = strokeWidth.toPx()
        val maxDim = size.width + size.height
        var d = -size.height
        while (d < maxDim) {
            drawLine(
                color = lineColor,
                start = Offset(d, size.height),
                end = Offset(d + size.height, 0f),
                strokeWidth = stroke
            )
            d += step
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
