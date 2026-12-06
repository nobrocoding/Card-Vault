package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CardNetwork

@Composable
fun CardNetworkBadge(
    network: CardNetwork,
    modifier: Modifier = Modifier,
    isDarkCard: Boolean = false,
    width: Dp = 52.dp,
    height: Dp = 26.dp
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        when (network) {
            CardNetwork.MASTERCARD -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_mastercard),
                    contentDescription = "Mastercard",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.VISA -> {
                val visaRes = if (isDarkCard) R.drawable.ic_logo_visa_white else R.drawable.ic_logo_visa
                Image(
                    painter = painterResource(id = visaRes),
                    contentDescription = "Visa",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.RUPAY -> {
                val rupayRes = if (isDarkCard) R.drawable.ic_logo_rupay_white else R.drawable.ic_logo_rupay
                Image(
                    painter = painterResource(id = rupayRes),
                    contentDescription = "RuPay",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.AMERICAN_EXPRESS -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_amex),
                    contentDescription = "American Express",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.UNIONPAY -> UnionPayBadge(width = width, height = height, isDarkCard = isDarkCard)
            CardNetwork.JCB -> JcbBadge(width = width, height = height)
            CardNetwork.DISCOVER -> DiscoverBadge(width = width, height = height, isDarkCard = isDarkCard)
            CardNetwork.EFTPOS -> EftposBadge(width = width, height = height, isDarkCard = isDarkCard)
            CardNetwork.ITMX -> ItmxBadge(width = width, height = height, isDarkCard = isDarkCard)
            CardNetwork.MIR -> MirBadge(width = width, height = height)
            CardNetwork.TROY -> TroyBadge(width = width, height = height, isDarkCard = isDarkCard)
            CardNetwork.BC_CARD -> BcCardBadge(width = width, height = height, isDarkCard = isDarkCard)
        }
    }
}

private val CompactBadgeTextStyle = TextStyle(
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

@Composable
private fun UnionPayBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val badgeShape = RoundedCornerShape(4.dp)
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(badgeShape)
            .border(
                width = 0.8.dp,
                color = if (isDarkCard) Color.White.copy(alpha = 0.75f) else Color(0xFF111111).copy(alpha = 0.25f),
                shape = badgeShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slant = w * 0.08f

            // Red left panel
            drawPath(
                path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.38f, 0f)
                    lineTo(w * 0.38f - slant, h)
                    lineTo(0f, h)
                    close()
                },
                color = Color(0xFFD8222B)
            )
            // Deep blue middle panel
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.36f, 0f)
                    lineTo(w * 0.70f, 0f)
                    lineTo(w * 0.70f - slant, h)
                    lineTo(w * 0.36f - slant, h)
                    close()
                },
                color = Color(0xFF00447C)
            )
            // Teal right panel
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.68f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(w * 0.68f - slant, h)
                    close()
                },
                color = Color(0xFF007B84)
            )
        }
        Text(
            text = "UnionPay",
            fontSize = (7.2f * scale).sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = (-0.2).sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = CompactBadgeTextStyle
        )
    }
}

@Composable
private fun JcbBadge(width: Dp, height: Dp) {
    val plaqueShape = RoundedCornerShape(4.dp)
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    val badgeWidth = (width * 0.84f).coerceAtLeast(32.dp)
    Box(
        modifier = Modifier
            .size(width = badgeWidth, height = height)
            .clip(plaqueShape)
            .background(Color.White)
            .border(0.7.dp, Color(0xFF1A1F36).copy(alpha = 0.22f), plaqueShape)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            JcbPillar(letter = "J", color = Color(0xFF0E4C96), scale = scale, modifier = Modifier.weight(1f))
            JcbPillar(letter = "C", color = Color(0xFFCC002B), scale = scale, modifier = Modifier.weight(1f))
            JcbPillar(letter = "B", color = Color(0xFF007A3D), scale = scale, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun JcbPillar(letter: String, color: Color, scale: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 4.dp, bottomEnd = 4.dp, topEnd = 1.dp, bottomStart = 1.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            fontSize = (8.5f * scale).sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            style = CompactBadgeTextStyle
        )
    }
}

@Composable
private fun DiscoverBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    val wordColor = if (isDarkCard) Color.White else Color(0xFF1A1F36)
    val orangeColor = Color(0xFFFF6600)
    Box(
        modifier = Modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle signature orange lower-right swoosh underline
            val y = size.height * 0.84f
            drawLine(
                color = if (isDarkCard) Color.White.copy(alpha = 0.9f) else orangeColor,
                start = Offset(size.width * 0.42f, y),
                end = Offset(size.width * 0.94f, y),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "DISC",
                fontSize = (6.8f * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.2).sp,
                color = wordColor,
                maxLines = 1,
                softWrap = false,
                style = CompactBadgeTextStyle
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 0.5.dp)
                    .size((6.6f * scale).dp)
                    .clip(CircleShape)
                    .background(orangeColor)
                    .then(
                        if (isDarkCard) Modifier.border(0.75.dp, Color.White, CircleShape) else Modifier
                    )
            )
            Text(
                text = "VER",
                fontSize = (6.8f * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.2).sp,
                color = wordColor,
                maxLines = 1,
                softWrap = false,
                style = CompactBadgeTextStyle
            )
        }
    }
}

@Composable
private fun EftposBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    val primaryText = if (isDarkCard) Color.White else Color(0xFF002F6C)
    val cyanAccent = if (isDarkCard) Color(0xFF5CE1FF) else Color(0xFF0099D8)
    val limeAccent = Color(0xFF78BE20)
    Box(
        modifier = Modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barY = size.height * 0.82f
            drawLine(
                color = cyanAccent,
                start = Offset(size.width * 0.12f, barY),
                end = Offset(size.width * 0.56f, barY),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = limeAccent,
                start = Offset(size.width * 0.62f, barY),
                end = Offset(size.width * 0.88f, barY),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Text(
            text = "eftpos",
            fontSize = (9.5f * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
            color = primaryText,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = CompactBadgeTextStyle
        )
    }
}

@Composable
private fun ItmxBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val badgeShape = RoundedCornerShape(4.dp)
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(badgeShape)
            .background(Color(0xFF0B2D6B))
            .border(
                width = 0.8.dp,
                color = if (isDarkCard) Color.White.copy(alpha = 0.8f) else Color(0xFF00A8C8),
                shape = badgeShape
            )
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Diagonal teal & gold network accent bar on right edge
            val w = size.width
            val h = size.height
            drawLine(
                color = Color(0xFF00C2D1),
                start = Offset(w * 0.86f, h * 0.14f),
                end = Offset(w * 0.96f, h * 0.5f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF4B400),
                start = Offset(w * 0.96f, h * 0.5f),
                end = Offset(w * 0.86f, h * 0.86f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Text(
            text = "ITMX",
            fontSize = (9.2f * scale).sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.4.sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(end = 3.dp),
            style = CompactBadgeTextStyle
        )
    }
}

@Composable
private fun MirBadge(width: Dp, height: Dp) {
    val plaqueShape = RoundedCornerShape(4.dp)
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(plaqueShape)
            .background(Color.White)
            .border(0.75.dp, Color(0xFF1A1F36).copy(alpha = 0.2f), plaqueShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Signature sweeping sky-blue Mir wing arc across upper-right
            val wingPath = Path().apply {
                moveTo(w * 0.56f, h * 0.24f)
                quadraticTo(w * 0.78f, h * 0.08f, w * 0.92f, h * 0.26f)
                quadraticTo(w * 0.76f, h * 0.34f, w * 0.56f, h * 0.24f)
                close()
            }
            drawPath(path = wingPath, color = Color(0xFF0093DD))
        }
        Text(
            text = "MIR",
            fontSize = (10.5f * scale).sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp,
            color = Color(0xFF1F9D45),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(top = 2.dp),
            style = CompactBadgeTextStyle
        )
    }
}

@Composable
private fun TroyBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    val wordColor = if (isDarkCard) Color.White else Color(0xFF0D2C54)
    val cyanColor = Color(0xFF00B8D4)
    Box(
        modifier = Modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "tr",
                fontSize = (10.5f * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.3).sp,
                color = wordColor,
                maxLines = 1,
                softWrap = false,
                style = CompactBadgeTextStyle
            )
            // Signature geometric TROY cyan ring/square-accent "o"
            Box(
                modifier = Modifier
                    .padding(horizontal = 0.6.dp)
                    .size((7.5f * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = cyanColor,
                        topLeft = Offset(size.width * 0.08f, size.height * 0.08f),
                        size = Size(size.width * 0.84f, size.height * 0.84f),
                        cornerRadius = CornerRadius(size.width * 0.28f, size.height * 0.28f),
                        style = Stroke(width = 1.9.dp.toPx())
                    )
                }
            }
            Text(
                text = "y",
                fontSize = (10.5f * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.3).sp,
                color = wordColor,
                maxLines = 1,
                softWrap = false,
                style = CompactBadgeTextStyle
            )
        }
    }
}

@Composable
private fun BcCardBadge(width: Dp, height: Dp, isDarkCard: Boolean) {
    val scale = (height.value / 22f).coerceIn(0.85f, 1.3f)
    val labelColor = if (isDarkCard) Color.White else Color(0xFF1A1F36)
    Row(
        modifier = Modifier.size(width = width, height = height),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size((17.5f * scale).dp)
                .clip(CircleShape)
                .background(Color(0xFFE6002D))
                .then(
                    if (isDarkCard) Modifier.border(0.8.dp, Color.White, CircleShape) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "bc",
                fontSize = (7.8f * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.4).sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                style = CompactBadgeTextStyle
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "Card",
            fontSize = (7.8f * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = CompactBadgeTextStyle
        )
    }
}
