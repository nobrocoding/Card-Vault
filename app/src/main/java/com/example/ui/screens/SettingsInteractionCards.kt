package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.QuickPreviewDelay
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme

@Composable
internal fun QuickCardPreviewCard(
    quickPreviewDelay: QuickPreviewDelay,
    onQuickPreviewDelayChange: (QuickPreviewDelay) -> Unit,
    onUserActivity: () -> Unit
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("quick_preview_section_card")
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.5.dp)
                .background(colors.shadow, RoundedCornerShape(18.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.5.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.warningBg)
                            .border(1.dp, AccentOrange, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Quick Preview Hold Time",
                            tint = AccentOrange,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Quick Card Preview",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.warningBg)
                        .border(1.dp, AccentOrange, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = quickPreviewDelay.shortLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }

            Text(
                text = "Press and hold any card on the home stack to peek at its full details. Lifting your finger immediately closes the preview.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickPreviewDelay.entries.forEach { option ->
                    val isSelected = option == quickPreviewDelay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) colors.selectedChipBg else colors.surfaceVariant)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = colors.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUserActivity()
                                onQuickPreviewDelayChange(option)
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("quick_preview_option_${option.id.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.shortLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = if (quickPreviewDelay == QuickPreviewDelay.OFF) colors.textSecondary else colors.success,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (quickPreviewDelay == QuickPreviewDelay.OFF) {
                        "Quick preview is off (tap cards normally to open)"
                    } else {
                        "Hold a card for ${quickPreviewDelay.label.lowercase()} to peek; release to close"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (quickPreviewDelay == QuickPreviewDelay.OFF) colors.textSecondary else colors.success
                )
            }
        }
    }
}

@Composable
internal fun HapticFeedbackCard(
    isHapticsEnabled: Boolean,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onUserActivity: () -> Unit
) {
    val colors = VaultTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("haptics_section_card")
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.5.dp)
                .background(colors.shadow, RoundedCornerShape(18.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.5.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.infoBg)
                            .border(1.dp, colors.info, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = "Haptic Feedback",
                            tint = colors.info,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Haptic Feedback",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isHapticsEnabled) colors.successBg else colors.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (isHapticsEnabled) colors.success else colors.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                        .testTag("haptics_status_badge")
                ) {
                    Text(
                        text = if (isHapticsEnabled) "ON" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isHapticsEnabled) colors.success else colors.textSecondary
                    )
                }
            }

            Text(
                text = "Toggle subtle tactile vibrations when tapping cards, copying details, or interacting with buttons across CardVault.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isHapticsEnabled) colors.selectedChipBg else colors.surfaceVariant)
                    .border(
                        width = if (isHapticsEnabled) 2.dp else 1.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        onUserActivity()
                        onHapticsEnabledChange(!isHapticsEnabled)
                    }
                    .padding(horizontal = 14.dp, vertical = 11.dp)
                    .testTag("haptics_toggle_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = null,
                    tint = if (isHapticsEnabled) colors.selectedChipContent else colors.textPrimary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHapticsEnabled) "Turn Off Haptics" else "Turn On Haptics",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isHapticsEnabled) colors.selectedChipContent else colors.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = null,
                    tint = if (isHapticsEnabled) colors.success else colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHapticsEnabled) {
                        "App-wide haptics are turned on"
                    } else {
                        "App-wide haptics are muted"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isHapticsEnabled) colors.success else colors.textSecondary
                )
            }
        }
    }
}
