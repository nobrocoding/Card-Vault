package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PassBarcodeFormat
import com.example.model.PassColorTheme
import com.example.model.VaultPass
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.util.PassBarcodeGenerator

@Composable
fun PassCardVisual(
    pass: VaultPass,
    onClick: (() -> Unit)? = null,
    isPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val theme = pass.colorTheme
    val cardBorderColor = if (theme == PassColorTheme.VIP_OBSIDIAN && colors.isDark) {
        Color(0xFF3F3F46)
    } else {
        Color(0xFF111111)
    }
    val pillBorderColor = if (theme == PassColorTheme.VIP_OBSIDIAN) {
        Color(0xFF111111)
    } else {
        Color(0xFF111111)
    }
    val generated = remember(pass.cleanCode, pass.barcodeFormat) {
        if (pass.cleanCode.isBlank()) {
            null
        } else {
            PassBarcodeGenerator.generate(
                rawValue = pass.cleanCode,
                format = pass.barcodeFormat
            )
        }
    }
    val imageBitmap = remember(generated) {
        generated?.bitmap?.asImageBitmap()
    }
    val displayTitle = pass.cleanTitle.ifBlank { "Untitled Pass" }
    val displayIssuer = pass.cleanIssuer.ifBlank { pass.category.displayName }
    val displayCode = pass.cleanCode.ifBlank { "CODE-PREVIEW" }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isPreview && pass.id > 0L) Modifier.testTag("pass_card_${pass.id}") else Modifier
            )
    ) {
        // Hard neo-brutalist drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(colors.shadow, RoundedCornerShape(18.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(theme.backgroundColor)
                .border(1.5.dp, cardBorderColor, RoundedCornerShape(18.dp))
                .then(clickModifier)
        ) {
            // Top ticket header section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(theme.badgeBackgroundColor)
                                .border(1.dp, pillBorderColor, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = pass.badgeLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp,
                                color = theme.badgeTextColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (pass.isDemo) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFF111111))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("demo_pass_badge")
                            ) {
                                Text(
                                    text = "DEMO",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.7.sp,
                                    color = Color(0xFFFDE68A),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (pass.isPinned) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(AccentOrange)
                                    .border(1.dp, Color(0xFF111111), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pinned pass",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        if (pass.cleanAutoDeleteDate.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = if (theme == PassColorTheme.VIP_OBSIDIAN || theme == PassColorTheme.CINEMA_CRIMSON) 0.30f else 0.08f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = pass.barcodeFormat.shortLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.textColor.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = displayTitle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = theme.textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 23.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = displayIssuer,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = pass.metadataSummaryLine,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = theme.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Perforated dashed ticket stub divider with side notch cutouts
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.Center
            ) {
                val notchColor = colors.background
                val dividerColor = theme.dividerColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height / 2f
                    val notchRadius = 7.dp.toPx()
                    val dashLength = 7.dp.toPx()
                    val gapLength = 5.dp.toPx()

                    drawLine(
                        color = dividerColor,
                        start = Offset(notchRadius + 6.dp.toPx(), midY),
                        end = Offset(size.width - notchRadius - 6.dp.toPx(), midY),
                        strokeWidth = 1.75.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength, gapLength), 0f)
                    )

                    // Subtle side ticket-stub semicircular cutouts
                    drawCircle(
                        color = notchColor,
                        radius = notchRadius,
                        center = Offset(0f, midY)
                    )
                    drawCircle(
                        color = cardBorderColor,
                        radius = notchRadius,
                        center = Offset(0f, midY),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = notchColor,
                        radius = notchRadius,
                        center = Offset(size.width, midY)
                    )
                    drawCircle(
                        color = cardBorderColor,
                        radius = notchRadius,
                        center = Offset(size.width, midY),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            // Stub Barcode / QR area (always clean white container)
            if (pass.barcodeFormat == PassBarcodeFormat.QR_CODE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 14.dp)) {
                        Text(
                            text = "SCAN AT ENTRY",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = theme.textColor
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = displayCode,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.secondaryTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (generated?.usedFallback == true) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Rendered as Code 128",
                                fontSize = 9.5.sp,
                                color = theme.secondaryTextColor
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                            .padding(7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "QR code for $displayTitle",
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = "QR placeholder",
                                tint = Color(0xFF111111).copy(alpha = 0.35f),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "Barcode for $displayTitle",
                                contentScale = ContentScale.FillBounds,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .background(Color(0xFFF3F4F6), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Enter code to preview barcode",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF555555)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = displayCode,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF111111),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
