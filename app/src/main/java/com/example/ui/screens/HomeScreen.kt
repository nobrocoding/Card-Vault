package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreditCard
import com.example.ui.components.BrandHeader
import com.example.ui.components.GeometricLogoEmblem
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import com.example.ui.LockReason
import com.example.ui.tour.tourAnchor

@Composable
fun HomeScreen(
    cards: List<CreditCard> = emptyList(),
    lockReason: LockReason = LockReason.INITIAL,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Space above center logo
        Spacer(modifier = Modifier.weight(1f))

        // Enlarged OG Logo placed cleanly in the centre of the screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("center_logo_container"),
            contentAlignment = Alignment.Center
        ) {
            GeometricLogoEmblem(
                size = 116.dp,
                modifier = Modifier.testTag("home_center_logo")
            )
        }

        // Space below center logo to balance vertical layout
        Spacer(modifier = Modifier.weight(1.2f))

        if (lockReason != LockReason.INITIAL) {
            Row(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("lock_reason_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (lockReason == LockReason.AUTO) Icons.Default.Schedule else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (lockReason == LockReason.AUTO) AccentOrange else colors.textPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lockReason == LockReason.AUTO) {
                        "Auto-locked • Unlock to resume where you left off"
                    } else {
                        "Manually locked • Opens default vault view"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary
                )
            }
        }

        // All of the text kept on the side like before
        BrandHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            showEmblem = false,
            horizontalAlignment = Alignment.Start,
            titleFontSize = 32.sp,
            subtitleFontSize = 14.sp
        )

        // High-contrast primary "Unlock" button at the bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .tourAnchor("home_unlock_cta")
                .testTag("unlock_button_container")
        ) {
            // Drop shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 3.dp, y = 4.dp)
                    .background(colors.shadow, RoundedCornerShape(16.dp))
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onGetStarted()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .border(1.5.dp, colors.border, RoundedCornerShape(16.dp))
                    .testTag("unlock_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentOrange,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Unlock to see cards",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}
