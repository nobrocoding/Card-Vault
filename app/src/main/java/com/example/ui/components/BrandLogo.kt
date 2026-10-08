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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultTextPrimary
import com.example.ui.theme.VaultTextSecondary

@Composable
fun GeometricLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val subSize = size / 2.3f
    val gap = 3.dp

    Column(
        modifier = modifier.testTag("brand_logo_emblem")
    ) {
        Row {
            // Top-left: Hatched pattern square
            HatchedSquare(size = subSize)
            Spacer(modifier = Modifier.width(gap))
            // Top-right: Orange square
            Box(
                modifier = Modifier
                    .size(subSize)
                    .background(AccentOrange, RoundedCornerShape(2.dp))
                    .border(1.dp, VaultBorder, RoundedCornerShape(2.dp))
            )
        }
        Spacer(modifier = Modifier.height(gap))
        Row {
            // Bottom-left: Solid black square
            Box(
                modifier = Modifier
                    .size(subSize)
                    .background(VaultBorder, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(gap))
            // Bottom-right: Hatched pattern square
            HatchedSquare(size = subSize)
        }
    }
}

@Composable
fun HatchedSquare(
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color(0xFFEFEFEA), RoundedCornerShape(2.dp))
            .border(1.dp, VaultBorder, RoundedCornerShape(2.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 4.dp.toPx()
            val strokeWidth = 1.2.dp.toPx()
            val total = (size.toPx() * 2).toInt()
            var x = -size.toPx()
            while (x < total) {
                drawLine(
                    color = Color(0xFF222222),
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
    showEmblem: Boolean = true
) {
    Column(
        modifier = modifier.testTag("brand_header_container")
    ) {
        if (showEmblem) {
            GeometricLogoEmblem(modifier = Modifier.padding(bottom = 8.dp))
        }
        Text(
            text = "CardVault",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = (-1.2).sp,
            color = VaultTextPrimary
        )
        Text(
            text = "All your cards, secure and ready",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = VaultTextSecondary,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
