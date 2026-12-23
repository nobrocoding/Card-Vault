package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardVisibilityConfig
import com.example.ui.ClipboardClearTimeout
import com.example.ui.QuickPreviewDelay
import com.example.ui.QuickPreviewStayDuration
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme

@Composable
internal fun QuickCardPreviewCard(
    quickPreviewDelay: QuickPreviewDelay,
    onQuickPreviewDelayChange: (QuickPreviewDelay) -> Unit,
    quickPreviewStayOpen: Boolean = false,
    onQuickPreviewStayOpenChange: (Boolean) -> Unit = {},
    quickPreviewStayDuration: QuickPreviewStayDuration = QuickPreviewStayDuration.FIVE_SECONDS,
    onQuickPreviewStayDurationChange: (QuickPreviewStayDuration) -> Unit = {},
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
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
                text = "Press and hold any card on the home stack to peek at its full details. Choose whether releasing closes it right away or keeps it open for a set time.",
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

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = colors.border.copy(alpha = 0.14f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "After Releasing Screen",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (quickPreviewStayOpen) colors.successBg else colors.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (quickPreviewStayOpen) colors.success else colors.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("quick_preview_release_mode_badge")
                ) {
                    Text(
                        text = if (quickPreviewStayOpen) "Stay ${quickPreviewStayDuration.shortLabel}" else "Auto-Close",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (quickPreviewStayOpen) colors.success else colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (!quickPreviewStayOpen) colors.selectedChipBg else colors.surfaceVariant)
                        .border(
                            width = if (!quickPreviewStayOpen) 2.dp else 1.5.dp,
                            color = colors.border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            onQuickPreviewStayOpenChange(false)
                        }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("quick_preview_close_on_release_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Close on Release",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!quickPreviewStayOpen) colors.selectedChipContent else colors.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (quickPreviewStayOpen) colors.selectedChipBg else colors.surfaceVariant)
                        .border(
                            width = if (quickPreviewStayOpen) 2.dp else 1.5.dp,
                            color = colors.border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            onQuickPreviewStayOpenChange(true)
                        }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("quick_preview_stay_open_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Stay Open",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (quickPreviewStayOpen) colors.selectedChipContent else colors.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(
                visible = quickPreviewStayOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Stay open duration (tap screen anytime to close early):",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickPreviewStayDuration.entries.forEach { durationOption ->
                            val isSelected = durationOption == quickPreviewStayDuration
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
                                        onQuickPreviewStayDurationChange(durationOption)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                                    .testTag("quick_preview_stay_option_${durationOption.id.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = durationOption.shortLabel,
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
                    text = when {
                        quickPreviewDelay == QuickPreviewDelay.OFF ->
                            "Home card peek is off (theme preview still follows release mode)"
                        quickPreviewStayOpen ->
                            "Hold ${quickPreviewDelay.shortLabel} to peek; stays ${quickPreviewStayDuration.shortLabel} after release (tap to close early)"
                        else ->
                            "Hold a card for ${quickPreviewDelay.label.lowercase()} to peek; closes on release"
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
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors

    Box(
        modifier = modifier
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

@Composable
internal fun ClipboardAutoClearCard(
    clipboardClearTimeout: ClipboardClearTimeout,
    onClipboardClearTimeoutChange: (ClipboardClearTimeout) -> Unit,
    onUserActivity: () -> Unit
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("clipboard_clear_section_card")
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
                            .background(colors.successBg)
                            .border(1.dp, colors.success, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Clipboard Auto-Clear",
                            tint = colors.success,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Clipboard Auto-Clear",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (clipboardClearTimeout.isAutoClearEnabled) colors.successBg else colors.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("clipboard_clear_badge")
                ) {
                    Text(
                        text = clipboardClearTimeout.shortLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.textSecondary
                    )
                }
            }

            Text(
                text = "Choose how long copied card details stay on your clipboard before automatically clearing, or disable auto-clear.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClipboardClearTimeout.entries.chunked(3).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowOptions.forEach { option ->
                            val isSelected = option == clipboardClearTimeout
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
                                        onClipboardClearTimeoutChange(option)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                                    .testTag("clipboard_clear_option_${option.id.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.shortLabel,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (clipboardClearTimeout.isAutoClearEnabled) {
                        "Copied details auto-clear after ${clipboardClearTimeout.label.lowercase()}"
                    } else {
                        "Clipboard auto-clear is off (copied data stays until replaced)"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.textSecondary
                )
            }
        }
    }
}

@Composable
internal fun ScreenshotProtectionCard(
    isScreenshotProtectionEnabled: Boolean,
    onScreenshotProtectionChange: (Boolean) -> Unit,
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("screenshot_protection_section_card")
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
                            .background(if (isScreenshotProtectionEnabled) colors.successBg else colors.surfaceVariant)
                            .border(
                                1.dp,
                                if (isScreenshotProtectionEnabled) colors.success else colors.border,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenshotMonitor,
                            contentDescription = "Screenshot Protection",
                            tint = if (isScreenshotProtectionEnabled) colors.success else colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Screenshot Protection",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isScreenshotProtectionEnabled) colors.successBg else colors.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (isScreenshotProtectionEnabled) colors.success else colors.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("screenshot_protection_badge")
                ) {
                    Text(
                        text = if (isScreenshotProtectionEnabled) "ON" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isScreenshotProtectionEnabled) colors.success else colors.textSecondary
                    )
                }
            }

            Text(
                text = "Block screenshots, screen recordings, and app switcher previews while CardVault is open.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isScreenshotProtectionEnabled) colors.selectedChipBg else colors.surfaceVariant)
                    .border(
                        width = if (isScreenshotProtectionEnabled) 2.dp else 1.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUserActivity()
                        onScreenshotProtectionChange(!isScreenshotProtectionEnabled)
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("screenshot_protection_toggle_button"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isScreenshotProtectionEnabled) {
                        "Screenshots blocked (FLAG_SECURE)"
                    } else {
                        "Screenshots allowed (Tap to block)"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isScreenshotProtectionEnabled) colors.selectedChipContent else colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isScreenshotProtectionEnabled) "DISABLE" else "ENABLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    color = if (isScreenshotProtectionEnabled) colors.selectedChipContent else AccentOrange
                )
            }
        }
    }
}

@Composable
internal fun AutoDeletePassesCard(
    isAutoDeleteEnabled: Boolean,
    onAutoDeleteChange: (Boolean) -> Unit,
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("auto_delete_passes_section_card")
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
                            .background(if (isAutoDeleteEnabled) colors.warningBg else colors.surfaceVariant)
                            .border(
                                1.dp,
                                if (isAutoDeleteEnabled) AccentOrange else colors.border,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoDelete,
                            contentDescription = "Auto-Delete Expired Passes",
                            tint = if (isAutoDeleteEnabled) AccentOrange else colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Auto-Delete Expired Passes",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAutoDeleteEnabled) colors.successBg else colors.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (isAutoDeleteEnabled) colors.success else colors.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("auto_delete_passes_badge")
                ) {
                    Text(
                        text = if (isAutoDeleteEnabled) "ON" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAutoDeleteEnabled) colors.success else colors.textSecondary
                    )
                }
            }

            Text(
                text = "When you tap + Add, choose Payment Card or Loyalty / Membership / Ticket. Passes with an Auto-Delete Date are cleaned up automatically once that date passes.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isAutoDeleteEnabled) colors.selectedChipBg else colors.surfaceVariant)
                    .border(
                        width = if (isAutoDeleteEnabled) 2.dp else 1.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUserActivity()
                        onAutoDeleteChange(!isAutoDeleteEnabled)
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("auto_delete_passes_toggle_button"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAutoDeleteEnabled) {
                        "Expired passes auto-delete on launch"
                    } else {
                        "Keep expired passes until deleted"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAutoDeleteEnabled) colors.selectedChipContent else colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAutoDeleteEnabled) "DISABLE" else "ENABLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    color = if (isAutoDeleteEnabled) colors.selectedChipContent else AccentOrange
                )
            }
        }
    }
}

@Composable
internal fun ShowOnCardSettingsCard(
    config: CardVisibilityConfig,
    onConfigChange: ((CardVisibilityConfig) -> CardVisibilityConfig) -> Unit,
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current

    val items: List<Triple<String, Boolean, (Boolean) -> CardVisibilityConfig>> = listOf(
        Triple("Network Logo", config.showNetworkLogo) { v -> config.copy(showNetworkLogo = v) },
        Triple("Bank Logo", config.showBankLogo) { v -> config.copy(showBankLogo = v) },
        Triple("Contactless Symbol (NFC)", config.showContactless) { v -> config.copy(showContactless = v) },
        Triple("Card Type", config.showCardType) { v -> config.copy(showCardType = v) },
        Triple("Card Nickname", config.showNickname) { v -> config.copy(showNickname = v) },
        Triple("Card Number", config.showCardNumber) { v -> config.copy(showCardNumber = v) },
        Triple("Cardholder Name", config.showHolderName) { v -> config.copy(showHolderName = v) },
        Triple("Expiry Date", config.showExpiryDate) { v -> config.copy(showExpiryDate = v) }
    )

    val visibleCount = items.count { it.second }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("show_on_card_section_card")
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
                            contentDescription = "Show on Card",
                            tint = AccentOrange,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Show on Card",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceVariant)
                        .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$visibleCount / ${items.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary
                    )
                }
            }

            Text(
                text = "Choose which visual elements appear on your payment cards across the stack and preview screens.",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
            )

            items.forEachIndexed { idx, (label, isChecked, updater) ->
                val tagSlug = label.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            onConfigChange { updater(!isChecked) }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("show_on_card_row_$tagSlug"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isChecked,
                        onCheckedChange = { next ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            onConfigChange { updater(next) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentOrange,
                            checkedBorderColor = colors.border,
                            uncheckedThumbColor = colors.textPrimary,
                            uncheckedTrackColor = colors.surfaceVariant,
                            uncheckedBorderColor = colors.border
                        ),
                        modifier = Modifier.testTag("show_on_card_switch_$tagSlug")
                    )
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = colors.border.copy(alpha = 0.14f)
                    )
                }
            }
        }
    }
}

internal const val LICENSE_MIT_URL = "https://github.com/nobrocoding/Card-Vault/blob/main/LICENSE-MIT"
internal const val LICENSE_APACHE_URL = "https://github.com/nobrocoding/Card-Vault/blob/main/LICENSE-APACHE"

@Composable
internal fun OpenSourceLicensesBlock(
    onOpenUrl: (String) -> Unit
) {
    val colors = VaultTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceVariant)
            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("open_source_licenses_block"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.infoBg)
                    .border(1.dp, colors.info, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = "Open Source Licenses",
                    tint = colors.info,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Licensed under MIT & Apache 2.0",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Open-source dual license — tap to view terms",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                    .clickable { onOpenUrl(LICENSE_MIT_URL) }
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("license_mit_link_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "MIT License",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open MIT License on GitHub",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                    .clickable { onOpenUrl(LICENSE_APACHE_URL) }
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("license_apache_link_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Apache 2.0",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open Apache 2.0 License on GitHub",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
