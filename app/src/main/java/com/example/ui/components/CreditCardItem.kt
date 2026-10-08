package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CreditCard
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultBorder

@Composable
fun CreditCardExpandedView(
    card: CreditCard,
    isCvvRevealed: Boolean,
    onToggleCvv: () -> Unit,
    onCopyNumber: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                .background(Color(0xFF111111), cardShape)
        )

        // Main Card Body
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(cardShape)
                .background(card.colorTheme.primaryColor)
                .border(1.5.dp, VaultBorder, cardShape)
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
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Bank Name / Network & Last 4 on left, Quick Copy pill on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        val headerLabel = if (card.bankName.isNotBlank()) {
                            card.bankName.uppercase()
                        } else {
                            card.network.displayName
                        }
                        Text(
                            text = headerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = textColor.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = "*${card.last4}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            color = textColor
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Copy quick pill matching image.png
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.85f))
                                .border(1.dp, VaultBorder, RoundedCornerShape(12.dp))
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
                                tint = VaultBorder,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Copy",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = VaultBorder
                            )
                        }
                    }
                }

                // Middle: Card Number
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "CARD NUMBER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.formattedNumber,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CardNumberFontFamily,
                        letterSpacing = 2.sp,
                        color = textColor,
                        modifier = Modifier.testTag("expanded_card_number_text")
                    )
                }

                // Bottom: Cardholder, Expiry, CVV, and Authentic Network Logo at bottom-right (like in real life!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Cardholder
                    Column(modifier = Modifier.weight(1.1f)) {
                        Text(
                            text = "CARDHOLDER",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textColor.copy(alpha = 0.7f)
                        )
                        Text(
                            text = card.holderName.uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1
                        )
                    }

                    // Expiry Date
                    Column(modifier = Modifier.weight(0.6f)) {
                        Text(
                            text = "EXP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textColor.copy(alpha = 0.7f)
                        )
                        Text(
                            text = card.expiryDate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CardNumberFontFamily,
                            color = textColor
                        )
                    }

                    // CVV with Reveal action
                    Column(
                        modifier = Modifier.weight(0.6f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "CVV",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textColor.copy(alpha = 0.7f)
                        )
                        Column(
                            horizontalAlignment = Alignment.Start,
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
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CardNumberFontFamily,
                                color = textColor
                            )
                            Text(
                                text = if (isCvvRevealed) "Hide" else "Reveal",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor.copy(alpha = 0.8f)
                            )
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
                            width = 46.dp,
                            height = 24.dp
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
    val cornerRadius = 20.dp
    val cardShape = RoundedCornerShape(cornerRadius)
    val textColor = card.colorTheme.textColor

    val animatedRotation by animateFloatAsState(
        targetValue = if (isFocused) rotation - 2f else rotation,
        animationSpec = spring(),
        label = "rotation"
    )

    val elevationOffsetY by animateFloatAsState(
        targetValue = if (isFocused) -10f else 0f,
        animationSpec = spring(),
        label = "elevation"
    )

    Box(
        modifier = modifier
            .rotate(animatedRotation)
            .graphicsLayer {
                translationY = elevationOffsetY
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag("card_stack_item_${card.id}")
    ) {
        // Flat Drop Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(Color(0xFF111111), cardShape)
        )

        // Main Card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(card.colorTheme.primaryColor)
                .border(1.5.dp, VaultBorder, cardShape)
        ) {
            // Patterned texture if applicable
            if (card.colorTheme.isPatterned) {
                CardHatchPatternCanvas(
                    lineColor = Color(0xFF2C2F36).copy(alpha = 0.5f),
                    spacing = 8.dp
                )
            }

            // Magnetic stripe / Virtual pill banner at top if blue or virtual
            if (card.isVirtual || card.colorTheme == CardColorTheme.BLUE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(28.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-2).dp)
                        .background(Color(0xFF111111), RoundedCornerShape(bottomStart = 12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Multi-use virtual",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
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
fun VirtualCardPill(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF111111))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = "Multi-use virtual",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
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
