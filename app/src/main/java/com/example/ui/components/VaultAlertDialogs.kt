package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CreditCard
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme
import com.example.util.CardExpiryAlert
import com.example.util.CardExpiryStatus

@Composable
fun CardExpiryAlertDialog(
    alerts: List<CardExpiryAlert>,
    onDismiss: () -> Unit,
    onViewCard: (CreditCard) -> Unit
) {
    if (alerts.isEmpty()) return
    val colors = VaultTheme.colors

    val hasExpiringThisMonth = alerts.any { it.status == CardExpiryStatus.EXPIRING_THIS_MONTH }
    val hasExpiringSoon = alerts.any { it.status == CardExpiryStatus.EXPIRING_SOON }
    val titleText = when {
        alerts.size == 1 && hasExpiringThisMonth -> "Card Expiring This Month"
        alerts.size == 1 && hasExpiringSoon -> "Card About to Expire"
        alerts.size == 1 -> "Card Has Expired"
        hasExpiringThisMonth || hasExpiringSoon -> "Cards About to Expire"
        else -> "Expired Cards Notice"
    }
    val subtitleText = when {
        alerts.size == 1 && hasExpiringThisMonth ->
            "This card reaches its expiry month now. Consider updating it once your replacement arrives."
        alerts.size == 1 && hasExpiringSoon ->
            "This card is about to expire next month. Keep an eye out for your replacement card."
        alerts.size == 1 ->
            "This card has passed its expiry date. You can remove or update it from your vault."
        else ->
            "The following cards in your vault are expiring soon or have reached their expiry month."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AccentOrange.copy(alpha = 0.16f))
                    .border(1.2.dp, AccentOrange.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Card Expiry Warning",
                    tint = AccentOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = titleText,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = colors.textPrimary,
                modifier = Modifier.testTag("card_expiry_alert_title")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = subtitleText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.textSecondary
                )

                alerts.forEach { alert ->
                    val card = alert.card
                    val primaryTitle = card.nickname.ifBlank { card.displayBankOrNetwork }
                    val badgeLabel = when (alert.status) {
                        CardExpiryStatus.EXPIRED -> "EXPIRED"
                        CardExpiryStatus.EXPIRING_THIS_MONTH -> "THIS MONTH"
                        CardExpiryStatus.EXPIRING_SOON -> "NEXT MONTH"
                        else -> "EXPIRING"
                    }
                    val badgeColor = when (alert.status) {
                        CardExpiryStatus.EXPIRED -> colors.danger
                        CardExpiryStatus.EXPIRING_THIS_MONTH -> AccentOrange
                        else -> Color(0xFFD97706)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.background)
                            .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .clickable { onViewCard(card) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("expiry_alert_row_${card.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = primaryTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "*${card.last4} • Exp. ${card.expiryDate}",
                                fontSize = 11.5.sp,
                                fontFamily = CardNumberFontFamily,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(badgeColor.copy(alpha = 0.14f))
                                .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = badgeColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionContent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("card_expiry_alert_dismiss_button")
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = if (alerts.size == 1) {
            {
                TextButton(
                    onClick = { onViewCard(alerts.first().card) },
                    modifier = Modifier.testTag("card_expiry_alert_view_button")
                ) {
                    Text(
                        text = "View Card",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else null
    )
}

@Composable
fun DemoCardEditRestrictedDialog(
    onDismiss: () -> Unit
) {
    val colors = VaultTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AccentOrange.copy(alpha = 0.15f))
                    .border(1.2.dp, AccentOrange.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Demo Card Locked",
                    tint = AccentOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        title = {
            Text(
                text = "Cannot Edit Demo Card",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = colors.textPrimary,
                modifier = Modifier.testTag("demo_edit_restricted_title")
            )
        },
        text = {
            Text(
                text = "This card cannot be edited because it is a demo card. You can delete it anytime or add your own card instead.",
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionContent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("demo_edit_restricted_ok_button")
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ExpiredCardBlockedDialog(
    expiryDate: String,
    onDismiss: () -> Unit
) {
    val colors = VaultTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.danger.copy(alpha = 0.14f))
                    .border(1.2.dp, colors.danger.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EventBusy,
                    contentDescription = "Expired Card Blocked",
                    tint = colors.danger,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        title = {
            Text(
                text = "Expired Card Cannot Be Added",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = colors.textPrimary,
                modifier = Modifier.testTag("expired_card_blocked_title")
            )
        },
        text = {
            Text(
                text = "The expiry date ($expiryDate) has already passed based on today's date, so this card cannot be added. Cards expiring in the current month can still be added.",
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionContent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("expired_card_blocked_ok_button")
            ) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ThemeQuickPreviewOverlay(
    theme: CardColorTheme,
    previewCard: CreditCard,
    stayOpenAfterRelease: Boolean = false,
    remainingSeconds: Int? = null,
    onDismissTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val themedPreviewCard = previewCard.copy(colorTheme = theme)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .padding(horizontal = 20.dp)
            .testTag("theme_quick_preview_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            // Theme identity header pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(theme.primaryColor)
                        .border(1.2.dp, colors.border, CircleShape)
                ) {
                    if (theme.isPatterned) {
                        CardPatternBackground(theme = theme, compact = true)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${theme.title}  •  ${theme.pattern.displayName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("theme_preview_overlay_title")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full live card preview (pattern, EMV chip, nickname pill, card number, cardholder, network logo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
            ) {
                CreditCardStackedItem(
                    card = themedPreviewCard,
                    rotation = 0f,
                    isFocused = false,
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.58f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Release/countdown hint pill (matches Home Quick Preview style)
            val hintText = when {
                remainingSeconds != null -> "Closes in ${remainingSeconds}s  •  Tap to close"
                stayOpenAfterRelease -> "Theme Preview  •  Release to keep open"
                else -> "Theme Preview  •  Release to close"
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AccentOrange)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = hintText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("theme_preview_hint_text")
                )
            }
        }

        if (onDismissTap != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissTap
                    )
                    .testTag("theme_preview_tap_to_dismiss")
            )
        }
    }
}
