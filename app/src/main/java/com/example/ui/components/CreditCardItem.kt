package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CreditCard
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor

@Composable
fun AutoSizedCardNumber(
    cardNumber: String,
    textColor: Color,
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
            modifier = Modifier.testTag("expanded_card_number_text")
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
                // Top Row: Bank Name / Network & Last 4 on left, Quick Copy pill on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp)
                    ) {
                        val headerLabel = if (card.bankName.isNotBlank()) {
                            card.bankName.uppercase()
                        } else {
                            card.network.displayName
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = headerLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = textColor.copy(alpha = 0.85f),
                                maxLines = 1,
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
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = "*${card.last4}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            color = textColor,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.88f))
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = onCopyNumber
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("card_quick_copy_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy number",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Copy",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111111)
                        )
                    }
                }

                // Middle: Card Number - single line guaranteed, auto-sized, non-breaking
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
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
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val cornerRadius = 20.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val textColor = card.colorTheme.textColor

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

    Box(
        modifier = modifier
            .offset(y = liftOffsetY)
            .rotate(rotation)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row with chip and bank name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Small EMV chip graphic
                        EmvChipGraphic()

                        if (card.bankName.isNotBlank()) {
                            Text(
                                text = card.bankName.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = textColor.copy(alpha = 0.85f),
                                modifier = Modifier.padding(start = 10.dp),
                                maxLines = 1
                            )
                        }

                        // Compact card type badge (CREDIT / DEBIT)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(textColor.copy(alpha = 0.15f))
                                .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                .testTag("stacked_card_type_badge_${card.id}")
                        ) {
                            Text(
                                text = card.cardType.badgeLabel,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                color = textColor
                            )
                        }
                    }

                    // Expiry on top right
                    Text(
                        text = "Exp. ${card.expiryDate}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CardNumberFontFamily,
                        color = textColor.copy(alpha = 0.9f)
                    )
                }

                // Bottom row with last 4 and authentic network logo at bottom-right (like in real life!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "*${card.last4}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = CardNumberFontFamily,
                        letterSpacing = (-0.5).sp,
                        color = textColor
                    )

                    // Authentic Network Logo at the bottom right!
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

@Composable
fun EmvChipGraphic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 30.dp, height = 22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFFE8C868))
            .border(1.dp, Color(0xFFC7A745), RoundedCornerShape(5.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // draw lines inside chip
            drawLine(
                color = Color(0xFFA58525),
                start = Offset(w * 0.35f, 0f),
                end = Offset(w * 0.35f, h),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0xFFA58525),
                start = Offset(w * 0.65f, 0f),
                end = Offset(w * 0.65f, h),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0xFFA58525),
                start = Offset(0f, h * 0.5f),
                end = Offset(w, h * 0.5f),
                strokeWidth = 1f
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
