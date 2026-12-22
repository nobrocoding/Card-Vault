package com.example.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.data.CardRepository
import com.example.model.CreditCard
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CardVaultTheme
import com.example.ui.theme.VaultTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Android AppWidget configuration activity shown when adding or reconfiguring the
 * CardVault Home Screen widget from the launcher. Allows the user to choose any
 * card (or Auto Top Pinned) and optionally enable the authenticated "Copy All" button.
 */
class CardVaultWidgetConfigureActivity : FragmentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Default to CANCELED if user backs out before confirming
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val repo = CardRepository(applicationContext)
        val themeMode = AppThemeMode.fromId(repo.getThemeModeId())
        val isReconfiguring = CardVaultWidgetPrefs.hasExplicitConfig(this, appWidgetId)
        val initialCopyAll = if (isReconfiguring) {
            CardVaultWidgetPrefs.isCopyAllEnabled(this, appWidgetId)
        } else {
            false
        }
        val initialSelectedCardId = if (isReconfiguring) {
            CardVaultWidgetPrefs.getSelectedCardId(this, appWidgetId)
        } else {
            null
        }

        setContent {
            val isDark = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            var vaultCards by remember { mutableStateOf<List<CreditCard>>(emptyList()) }
            var hasLoadedCards by remember { mutableStateOf(false) }
            var selectedCardId by remember { mutableStateOf(initialSelectedCardId) }
            var includeCopyAll by remember { mutableStateOf(initialCopyAll) }

            LaunchedEffect(Unit) {
                val cards = withContext(Dispatchers.IO) {
                    runCatching { repo.getCardsSnapshot() }.getOrDefault(emptyList())
                }
                vaultCards = cards
                if (selectedCardId != null && cards.none { it.id == selectedCardId }) {
                    selectedCardId = null
                }
                hasLoadedCards = true
            }

            val previewState = remember(vaultCards, selectedCardId, hasLoadedCards) {
                if (!hasLoadedCards) null
                else CardVaultWidgetResolver.resolve(vaultCards, selectedCardId = selectedCardId)
            }

            CardVaultTheme(darkTheme = isDark) {
                WidgetConfigureScreen(
                    vaultCards = vaultCards,
                    selectedCardId = selectedCardId,
                    previewState = previewState,
                    includeCopyAll = includeCopyAll,
                    isReconfiguring = isReconfiguring,
                    onSelectCardId = { selectedCardId = it },
                    onToggleCopyAll = { includeCopyAll = it },
                    onCancel = { finish() },
                    onConfirm = {
                        confirmWidgetConfiguration(
                            selectedCardId = selectedCardId,
                            includeCopyAll = includeCopyAll,
                            cachedState = previewState
                        )
                    }
                )
            }
        }
    }

    private fun confirmWidgetConfiguration(
        selectedCardId: Long?,
        includeCopyAll: Boolean,
        cachedState: WidgetDisplayState?
    ) {
        CardVaultWidgetPrefs.setSelectedCardId(this, appWidgetId, selectedCardId)
        CardVaultWidgetPrefs.setCopyAllEnabled(this, appWidgetId, includeCopyAll)

        lifecycleScope.launch {
            val state = cachedState ?: withContext(Dispatchers.IO) {
                val cards = runCatching {
                    CardRepository(applicationContext).getCardsSnapshot()
                }.getOrDefault(emptyList())
                CardVaultWidgetResolver.resolve(cards, selectedCardId = selectedCardId)
            }

            val manager = AppWidgetManager.getInstance(this@CardVaultWidgetConfigureActivity)
            val options = runCatching { manager.getAppWidgetOptions(appWidgetId) }.getOrNull()
            val views = CardVaultWidgetProvider.buildResponsiveRemoteViews(
                context = applicationContext,
                appWidgetId = appWidgetId,
                state = state,
                options = options,
                showCopyAllButton = includeCopyAll
            )
            manager.updateAppWidget(appWidgetId, views)

            val resultIntent = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}

@Composable
private fun WidgetConfigureScreen(
    vaultCards: List<CreditCard>,
    selectedCardId: Long?,
    previewState: WidgetDisplayState?,
    includeCopyAll: Boolean,
    isReconfiguring: Boolean,
    onSelectCardId: (Long?) -> Unit,
    onToggleCopyAll: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = VaultTheme.colors
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    val previewBitmap: Bitmap? = remember(previewState, includeCopyAll, density) {
        previewState?.let {
            CardWidgetBitmapRenderer.render(
                state = it,
                widthDp = CardVaultWidgetProvider.DEFAULT_WIDTH_DP,
                heightDp = CardVaultWidgetProvider.DEFAULT_HEIGHT_DP,
                density = density,
                showCopyAllButton = includeCopyAll && it.cardId != null
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.widget_config_title),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = stringResource(R.string.widget_config_subtitle),
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .offset(x = 2.dp, y = 2.dp)
                            .background(colors.shadow, RoundedCornerShape(12.dp))
                    )
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCancel()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .testTag("widget_config_cancel_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.widget_config_cancel_button),
                            tint = colors.textPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Live Preview Header
                Text(
                    text = stringResource(R.string.widget_config_preview_label),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                // Live Preview Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(
                                CardVaultWidgetProvider.DEFAULT_WIDTH_DP.toFloat() /
                                    CardVaultWidgetProvider.DEFAULT_HEIGHT_DP.toFloat()
                            )
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.widget_pinned_card_label),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Mirror the real bottom-left interactive Copy All button overlay
                        val canShowCopyAll = includeCopyAll && previewState?.cardId != null
                        androidx.compose.animation.AnimatedVisibility(
                            visible = canShowCopyAll,
                            enter = fadeIn() + scaleIn(initialScale = 0.88f),
                            exit = fadeOut() + scaleOut(targetScale = 0.88f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp, bottom = 20.dp)
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .offset(x = 1.5.dp, y = 1.5.dp)
                                        .background(Color(0xFF111111), RoundedCornerShape(8.dp))
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF5F5F3))
                                        .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = AccentOrange,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.widget_copy_all_label),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111111)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Card Picker Section
                Text(
                    text = stringResource(R.string.widget_config_select_card_label),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Auto (Top Pinned Card) option
                    WidgetCardPickerRow(
                        title = stringResource(R.string.widget_config_auto_pinned_title),
                        subtitle = stringResource(R.string.widget_config_auto_pinned_subtitle),
                        swatchColor = AccentOrange,
                        isSelected = selectedCardId == null,
                        showPinIcon = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCardId(null)
                        },
                        testTag = "widget_config_card_auto"
                    )

                    if (vaultCards.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.widget_config_no_cards_note),
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    } else {
                        val orderedCards = remember(vaultCards) {
                            vaultCards.sortedWith(
                                compareByDescending<CreditCard> { it.isPinned }
                                    .thenBy { it.isDemo }
                                    .thenBy { it.nickname.ifBlank { it.displayBankOrNetwork }.lowercase() }
                            )
                        }
                        orderedCards.forEach { card ->
                            val label = card.nickname.trim().ifEmpty { card.displayBankOrNetwork }
                            val subtitle = "${card.displayBankOrNetwork} • •••• ${card.last4}"
                            WidgetCardPickerRow(
                                title = label,
                                subtitle = subtitle,
                                swatchColor = card.colorTheme.primaryColor,
                                isSelected = selectedCardId == card.id,
                                showPinIcon = card.isPinned,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectCardId(card.id)
                                },
                                testTag = "widget_config_card_${card.id}"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Optional Copy All Toggle Card
                Box(modifier = Modifier.fillMaxWidth()) {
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
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleCopyAll(!includeCopyAll)
                            }
                            .padding(16.dp)
                            .testTag("widget_config_copy_all_row")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AccentOrange.copy(alpha = 0.16f))
                                    .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = stringResource(R.string.widget_config_copy_all_title),
                                    tint = AccentOrange,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.widget_config_copy_all_title),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.widget_config_copy_all_subtitle),
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = includeCopyAll,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCopyAll(it)
                                },
                                modifier = Modifier.testTag("widget_config_copy_all_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AccentOrange,
                                    checkedBorderColor = colors.border,
                                    uncheckedThumbColor = colors.textPrimary,
                                    uncheckedTrackColor = colors.background,
                                    uncheckedBorderColor = colors.border
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Security Guarantee Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.background)
                                .border(1.dp, colors.border.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = AccentOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.widget_config_security_note),
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Bottom Confirm Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp, top = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.5.dp)
                        .background(colors.shadow, RoundedCornerShape(14.dp))
                )
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                        .testTag("widget_config_confirm_btn"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(
                            if (isReconfiguring) R.string.widget_config_save_button
                            else R.string.widget_config_add_button
                        ),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetCardPickerRow(
    title: String,
    subtitle: String,
    swatchColor: Color,
    isSelected: Boolean,
    showPinIcon: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = VaultTheme.colors
    val rowShape = RoundedCornerShape(14.dp)

    Box(modifier = Modifier.fillMaxWidth()) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 2.dp, y = 2.5.dp)
                    .background(colors.shadow, rowShape)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(rowShape)
                .background(if (isSelected) colors.surfaceElevated else colors.surface)
                .border(
                    width = if (isSelected) 2.dp else 1.2.dp,
                    color = if (isSelected) AccentOrange else colors.border,
                    shape = rowShape
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.5.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (showPinIcon) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned card",
                        tint = Color.White,
                        modifier = Modifier
                            .size(13.dp)
                            .rotate(30f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(AccentOrange)
                        .border(1.dp, colors.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected card",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
