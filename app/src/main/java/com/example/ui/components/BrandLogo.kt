package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme

@Composable
fun GeometricLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val colors = VaultTheme.colors
    val subSize = size / 2.3f
    val gap = (size * 0.08f).coerceAtLeast(1.5.dp)
    val cornerRadius = (size * 0.08f).coerceAtLeast(1.5.dp)
    val borderWidth = (size * 0.035f).coerceAtLeast(0.9.dp)

    Column(
        modifier = modifier.testTag("brand_logo_emblem"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            // Top-left: Hatched pattern square
            HatchedSquare(
                size = subSize,
                cornerRadius = cornerRadius,
                borderWidth = borderWidth
            )
            Spacer(modifier = Modifier.width(gap))
            // Top-right: Orange square
            Box(
                modifier = Modifier
                    .size(subSize)
                    .background(AccentOrange, RoundedCornerShape(cornerRadius))
                    .border(borderWidth, colors.border, RoundedCornerShape(cornerRadius))
            )
        }
        Spacer(modifier = Modifier.height(gap))
        Row {
            // Bottom-left: Solid contrast square
            Box(
                modifier = Modifier
                    .size(subSize)
                    .background(colors.textPrimary, RoundedCornerShape(cornerRadius))
            )
            Spacer(modifier = Modifier.width(gap))
            // Bottom-right: Hatched pattern square
            HatchedSquare(
                size = subSize,
                cornerRadius = cornerRadius,
                borderWidth = borderWidth
            )
        }
    }
}

@Composable
fun HatchedSquare(
    size: Dp,
    cornerRadius: Dp = 2.dp,
    borderWidth: Dp = 1.dp,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val squareBg = if (colors.isDark) colors.surfaceVariant else Color(0xFFEFEFEA)
    val hatchColor = if (colors.isDark) colors.textSecondary.copy(alpha = 0.75f) else Color(0xFF222222)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(squareBg)
            .border(borderWidth, colors.border, RoundedCornerShape(cornerRadius))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = (size.toPx() * 0.18f).coerceAtLeast(2.4.dp.toPx())
            val strokeWidth = (size.toPx() * 0.045f).coerceAtLeast(0.8.dp.toPx())
            val total = (size.toPx() * 2).toInt()
            var x = -size.toPx()
            while (x < total) {
                drawLine(
                    color = hatchColor,
                    start = Offset(x, 0f),
                    end = Offset(x + size.toPx(), size.toPx()),
                    strokeWidth = strokeWidth
                )
                x += step
            }
        }
    }
}

@Composable
fun BrandHeader(
    modifier: Modifier = Modifier,
    showEmblem: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    emblemSize: Dp = 32.dp,
    titleFontSize: TextUnit = 32.sp,
    subtitleFontSize: TextUnit = 14.sp
) {
    val colors = VaultTheme.colors
    Column(
        modifier = modifier.testTag("brand_header_container"),
        horizontalAlignment = horizontalAlignment
    ) {
        if (showEmblem) {
            GeometricLogoEmblem(
                size = emblemSize,
                modifier = Modifier.padding(bottom = if (emblemSize > 48.dp) 16.dp else 8.dp)
            )
        }
        Text(
            text = "CardVault",
            fontSize = titleFontSize,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = (-1.2).sp,
            color = colors.textPrimary,
            textAlign = if (horizontalAlignment == Alignment.CenterHorizontally) TextAlign.Center else TextAlign.Start
        )
        Text(
            text = "All your cards, secure and ready",
            fontSize = subtitleFontSize,
            fontWeight = FontWeight.Normal,
            color = colors.textSecondary,
            textAlign = if (horizontalAlignment == Alignment.CenterHorizontally) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
