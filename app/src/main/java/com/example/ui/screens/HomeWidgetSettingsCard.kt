package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.widget.CardVaultWidgetPrefs
import com.example.widget.CardVaultWidgetProvider
import com.example.widget.CardVaultWidgetUpdater

@Composable
internal fun HomeWidgetSettingsCard(
    cards: List<com.example.model.CreditCard>,
    onBeforePinWidget: () -> Unit,
    onUserActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var includeCopyAllButton by rememberSaveable { mutableStateOf(false) }
    var selectedCardId by rememberSaveable { mutableStateOf<Long?>(null) }
    val validSelectedCardId = remember(cards, selectedCardId) {
        selectedCardId?.takeIf { id -> cards.any { it.id == id } }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.settings_widget_section_header),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .testTag("home_widget_section_card")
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
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentOrange.copy(alpha = 0.16f))
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = stringResource(R.string.settings_widget_title),
                            tint = AccentOrange,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_widget_title),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_widget_subtitle),
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Optional card selector before pinning widget from Settings
                Text(
                    text = stringResource(R.string.settings_widget_card_picker_label),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("settings_widget_card_picker"),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "auto_top_pinned") {
                        val isAutoSelected = validSelectedCardId == null
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isAutoSelected) AccentOrange else colors.background)
                                .border(
                                    width = if (isAutoSelected) 1.5.dp else 1.dp,
                                    color = if (isAutoSelected) colors.border else colors.border.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUserActivity()
                                    selectedCardId = null
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("settings_widget_card_auto"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = null,
                                tint = if (isAutoSelected) Color.White else AccentOrange,
                                modifier = Modifier
                                    .size(13.dp)
                                    .rotate(30f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Auto (Pinned)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAutoSelected) Color.White else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    items(items = cards.reversed(), key = { it.id }) { card ->
                        val isSelected = validSelectedCardId == card.id
                        val shortName = card.nickname.trim().ifEmpty { card.displayBankOrNetwork }
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) colors.selectedChipBg else colors.background)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) colors.border else colors.border.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUserActivity()
                                    selectedCardId = card.id
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("settings_widget_card_${card.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(card.colorTheme.primaryColor)
                                    .border(1.dp, colors.border, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$shortName •${card.last4}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Optional Copy All button toggle before pinning widget
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.background)
                        .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            includeCopyAllButton = !includeCopyAllButton
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("settings_widget_copy_all_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.settings_widget_copy_all_toggle_title),
                        tint = AccentOrange,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_widget_copy_all_toggle_title),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_widget_copy_all_toggle_subtitle),
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                            lineHeight = 14.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = includeCopyAllButton,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            includeCopyAllButton = it
                        },
                        modifier = Modifier.testTag("settings_widget_copy_all_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentOrange,
                            checkedBorderColor = colors.border,
                            uncheckedThumbColor = colors.textPrimary,
                            uncheckedTrackColor = colors.surface,
                            uncheckedBorderColor = colors.border
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 2.dp, y = 2.5.dp)
                            .background(colors.shadow, RoundedCornerShape(12.dp))
                    )
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUserActivity()
                            requestPinHomeWidget(
                                context = context,
                                cards = cards,
                                selectedCardId = validSelectedCardId,
                                includeCopyAllButton = includeCopyAllButton,
                                onBeforePinWidget = onBeforePinWidget
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .testTag("add_widget_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddToHomeScreen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_add_widget_button),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun requestPinHomeWidget(
    context: Context,
    cards: List<com.example.model.CreditCard>,
    selectedCardId: Long?,
    includeCopyAllButton: Boolean,
    onBeforePinWidget: () -> Unit
) {
    CardVaultWidgetUpdater.requestUpdate(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, CardVaultWidgetProvider::class.java)
            CardVaultWidgetPrefs.setPendingPinCopyAll(context, includeCopyAllButton)
            CardVaultWidgetPrefs.setPendingPinCardId(context, selectedCardId)

            val previewExtras = runCatching {
                // Sort pinned-first for resolver (BrowseScreen list has pinned at end/front)
                val pinnedFirst = cards.filter { it.isPinned }.reversed() + cards.filterNot { it.isPinned }
                val previewState = com.example.widget.CardVaultWidgetResolver.resolve(
                    cards = pinnedFirst,
                    selectedCardId = selectedCardId
                )
                val previewViews = CardVaultWidgetProvider.buildRemoteViews(
                    context = context,
                    appWidgetId = 0,
                    state = previewState,
                    showCopyAllButton = includeCopyAllButton
                )
                android.os.Bundle().apply {
                    putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
                }
            }.getOrNull()

            // Explicit broadcast callback so Android passes back the newly pinned EXTRA_APPWIDGET_ID
            val pinCallbackIntent = Intent(context, CardVaultWidgetProvider::class.java).apply {
                action = CardVaultWidgetProvider.ACTION_WIDGET_PINNED
                putExtra(CardVaultWidgetProvider.EXTRA_SHOW_COPY_ALL, includeCopyAllButton)
                putExtra(
                    CardVaultWidgetProvider.EXTRA_SELECTED_CARD_ID,
                    selectedCardId ?: CardVaultWidgetProvider.NO_CARD_ID
                )
            }
            val callbackFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val requestCode = ((selectedCardId ?: 0L).toInt() * 4) + if (includeCopyAllButton) 9001 else 9002
            val successCallback = PendingIntent.getBroadcast(
                context,
                requestCode,
                pinCallbackIntent,
                callbackFlags
            )

            onBeforePinWidget()
            val requested = runCatching {
                appWidgetManager.requestPinAppWidget(provider, previewExtras, successCallback)
            }.getOrDefault(false)
            if (requested) {
                return
            }
        }
    }

    Toast.makeText(
        context,
        context.getString(R.string.settings_add_widget_manual_hint),
        Toast.LENGTH_LONG
    ).show()
}
