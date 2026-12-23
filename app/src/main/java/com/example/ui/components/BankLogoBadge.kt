package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BankEntry

@Composable
fun BankLogoBadge(
    bank: BankEntry,
    size: Dp = 24.dp,
    fontSize: TextUnit = if (bank.monogram.length >= 3) 7.5.sp else 9.sp,
    cornerRadius: Dp = 6.dp,
    borderColor: Color = Color(0xFF111111),
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bank.brandPrimaryColor)
            .border(1.dp, borderColor, shape)
            .semantics { contentDescription = "${bank.name} logo" }
            .testTag("bank_logo_${bank.id}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = bank.monogram,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = if (bank.monogram.length >= 3) (-0.3).sp else 0.sp,
            color = bank.brandTextColor,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                lineHeight = fontSize,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}
