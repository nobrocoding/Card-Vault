package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import com.example.BuildConfig
import com.example.data.CardRepository
import com.example.model.CardVisibilityConfig
import com.example.model.CreditCard
import com.example.model.VaultPass
import com.example.security.BiometricHelper
import com.example.security.SecureClipboardManager
import com.example.ui.AutoLockTimeout
import com.example.ui.ClipboardClearTimeout
import com.example.ui.ExportType
import com.example.ui.QuickPreviewDelay
import com.example.ui.QuickPreviewStayDuration
import com.example.ui.SettingsUiState
import com.example.ui.components.GeometricLogoEmblem
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CardSkyBlue
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.TourStep
import com.example.ui.tour.tourAnchor
import com.example.util.ExportManager
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    cards: List<CreditCard>,
    passes: List<VaultPass> = emptyList(),
    commonNames: List<String> = emptyList(),
    onAddCommonName: (String) -> Boolean = { false },
    onRemoveCommonName: (String) -> Unit = {},
    onDeleteAllCards: () -> Unit = {},
    autoLockTimeout: AutoLockTimeout = AutoLockTimeout.INSTANT,
    onAutoLockTimeoutChange: (AutoLockTimeout) -> Unit = {},
    quickPreviewDelay: QuickPreviewDelay = QuickPreviewDelay.HALF_SECOND,
    onQuickPreviewDelayChange: (QuickPreviewDelay) -> Unit = {},
    quickPreviewStayOpen: Boolean = false,
    onQuickPreviewStayOpenChange: (Boolean) -> Unit = {},
    quickPreviewStayDuration: QuickPreviewStayDuration = QuickPreviewStayDuration.FIVE_SECONDS,
    onQuickPreviewStayDurationChange: (QuickPreviewStayDuration) -> Unit = {},
    isHapticsEnabled: Boolean = true,
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    clipboardClearTimeout: ClipboardClearTimeout = ClipboardClearTimeout.FORTY_FIVE_SECONDS,
    onClipboardClearTimeoutChange: (ClipboardClearTimeout) -> Unit = {},
    isScreenshotProtectionEnabled: Boolean = false,
    onScreenshotProtectionChange: (Boolean) -> Unit = {},
    isAutoDeleteExpiredPassesEnabled: Boolean = true,
    onAutoDeleteExpiredPassesChange: (Boolean) -> Unit = {},
    cardVisibilityConfig: CardVisibilityConfig = CardVisibilityConfig(),
    onCardVisibilityChange: ((CardVisibilityConfig) -> CardVisibilityConfig) -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    uiState: SettingsUiState = SettingsUiState(),
    onUpdateUiState: ((SettingsUiState) -> SettingsUiState) -> Unit = {},
    onLaunchExportDocument: (String) -> Unit = {},
    onLaunchImportFile: () -> Unit = {},
    onBeforeSharePicker: () -> Unit = {},
    onUserActivity: () -> Unit = {},
    onBack: () -> Unit,
    onExportCards: () -> String,
    onExportPasses: () -> String = { "" },
    onImportCards: suspend (String) -> Result<Int>,
    onImportVault: suspend (String) -> Result<CardRepository.VaultImportSummary> = { json ->
        onImportCards(json).map { count -> CardRepository.VaultImportSummary(cardsImported = count) }
    },
    onReplayTour: () -> Unit = {},
    activeTourStep: TourStep? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val colors = VaultTheme.colors
    var quickPreviewCardTopPx by remember { mutableIntStateOf(0) }
    var hapticsCardTopPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeTourStep, quickPreviewCardTopPx, hapticsCardTopPx) {
        val topMarginPx = with(density) { 24.dp.roundToPx() }
        when (activeTourStep) {
            TourStep.SETTINGS_PREVIEW_CONTROLS -> if (quickPreviewCardTopPx > 0) {
                scrollState.animateScrollTo((quickPreviewCardTopPx - topMarginPx).coerceAtLeast(0))
            }
            TourStep.SETTINGS_HAPTIC_FEEDBACK -> if (hapticsCardTopPx > 0) {
                scrollState.animateScrollTo((hapticsCardTopPx - topMarginPx).coerceAtLeast(0))
            }
            TourStep.SETTINGS_BACKUP_AUTOLOCK -> {
                scrollState.animateScrollTo(with(density) { 48.dp.roundToPx() })
            }
            else -> Unit
        }
    }

    val showExportResultDialog = uiState.showExportResultDialog
    val activeExportType = uiState.exportType
    val exportedJsonData = uiState.exportedJsonData
    val exportItemCount = uiState.exportItemCount
    val showPasteImportDialog = uiState.showPasteImportDialog
    val pasteJsonText = uiState.pasteJsonText
    val showDeleteAllConfirmDialog = uiState.showDeleteAllConfirmDialog
    val newCommonNameInput = uiState.newCommonNameInput
    val statusMessage = uiState.statusMessage
    val isStatusSuccess = uiState.isStatusSuccess
    var showUpdateBackupWarningDialog by remember { mutableStateOf(false) }
    val nonDemoPassCount = remember(passes) { passes.count { !it.isDemo } }

    fun submitNewCommonName() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUserActivity()
        val trimmed = newCommonNameInput.trim()
        if (trimmed.isEmpty()) {
            Toast.makeText(context, "Enter a cardholder name first", Toast.LENGTH_SHORT).show()
            return
        }
        val added = onAddCommonName(trimmed)
        if (added) {
            onUpdateUiState {
                it.copy(
                    newCommonNameInput = "",
                    isStatusSuccess = true,
                    statusMessage = "Saved \"${trimmed.uppercase()}\" to common cardholder names."
                )
            }
        } else {
            Toast.makeText(context, "Name already saved in presets", Toast.LENGTH_SHORT).show()
        }
    }

    fun initiateDeleteAllWithAuth() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onUserActivity()
        if (cards.isEmpty()) {
            onUpdateUiState { it.copy(showDeleteAllConfirmDialog = false) }
            Toast.makeText(context, "Vault is already empty", Toast.LENGTH_SHORT).show()
            return
        }
        val activity = context as? FragmentActivity
        if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
            BiometricHelper.authenticate(
                activity = activity,
                title = "Delete All Cards",
                subtitle = "Authenticate to permanently erase all ${cards.size} cards",
                onSuccess = {
                    onDeleteAllCards()
                    onUpdateUiState {
                        it.copy(
                            showDeleteAllConfirmDialog = false,
                            isStatusSuccess = true,
                            statusMessage = "All cards have been permanently deleted from your vault."
                        )
                    }
                    Toast.makeText(context, "All cards deleted from vault", Toast.LENGTH_SHORT).show()
                },
                onError = { msg ->
                    Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            onDeleteAllCards()
            onUpdateUiState {
                it.copy(
                    showDeleteAllConfirmDialog = false,
                    isStatusSuccess = true,
                    statusMessage = "All cards have been permanently deleted from your vault."
                )
            }
            Toast.makeText(context, "All cards deleted from vault", Toast.LENGTH_SHORT).show()
        }
    }

    fun initiateExportWithAuth(exportType: ExportType) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUserActivity()
        if (exportType == ExportType.PASSES && nonDemoPassCount == 0) {
            Toast.makeText(context, "No passes or tickets to export yet", Toast.LENGTH_SHORT).show()
            return
        }
        val prepareAndOpen: () -> Unit = {
            val json = when (exportType) {
                ExportType.CARDS -> onExportCards()
                ExportType.PASSES -> onExportPasses()
            }
            val itemCount = when (exportType) {
                ExportType.CARDS -> cards.size
                ExportType.PASSES -> nonDemoPassCount
            }
            onUpdateUiState {
                it.copy(
                    exportType = exportType,
                    exportItemCount = itemCount,
                    exportedJsonData = json,
                    showExportResultDialog = true
                )
            }
        }
        val activity = context as? FragmentActivity
        if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
            BiometricHelper.authenticate(
                activity = activity,
                title = exportType.authTitle,
                subtitle = exportType.authSubtitle,
                onSuccess = prepareAndOpen,
                onError = { msg ->
                    Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            prepareAndOpen()
        }
    }

    fun resolveActiveExportJson(): String {
        return exportedJsonData.ifBlank {
            when (activeExportType) {
                ExportType.CARDS -> onExportCards()
                ExportType.PASSES -> onExportPasses()
            }
        }
    }

    fun executeDirectSaveToDownloads() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUserActivity()
        val json = resolveActiveExportJson()
        val result = ExportManager.saveJsonToDownloads(
            context = context,
            jsonString = json,
            fileName = activeExportType.fileName
        )
        result.onSuccess { pathMsg ->
            onUpdateUiState {
                it.copy(
                    isStatusSuccess = true,
                    statusMessage = "Backup created: $pathMsg",
                    showExportResultDialog = false
                )
            }
            Toast.makeText(context, pathMsg, Toast.LENGTH_LONG).show()
        }.onFailure { err ->
            onUpdateUiState {
                it.copy(
                    isStatusSuccess = false,
                    statusMessage = "Could not create backup: ${err.localizedMessage}"
                )
            }
            Toast.makeText(context, "Save error: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun executeShareFile() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUserActivity()
        onBeforeSharePicker()
        val json = resolveActiveExportJson()
        val result = ExportManager.shareBackupFile(
            context = context,
            jsonString = json,
            fileName = activeExportType.fileName,
            subject = activeExportType.shareSubject
        )
        result.onSuccess {
            onUpdateUiState { it.copy(showExportResultDialog = false) }
        }.onFailure { err ->
            Toast.makeText(context, "Sharing unavailable: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openExternalUrl(url: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUserActivity()
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No browser app found to open link", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, CircleShape)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Vault Settings",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary
                    )
                }
            }

            // Summary Vault Neubrutalist Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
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
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "STORED IN VAULT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "${cards.size} Card${if (cards.size == 1) "" else "s"} • $nonDemoPassCount Pass${if (nonDemoPassCount == 1) "" else "es"}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.textPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentOrange.copy(alpha = 0.15f))
                                .border(1.dp, AccentOrange, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = AccentOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceVariant)
                            .border(1.dp, colors.subtleDivider, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AES-256 Hardware Encryption Active",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // Notification / Status Banner if any action occurred
            AnimatedVisibility(visible = statusMessage != null) {
                val msg = statusMessage ?: ""
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isStatusSuccess) colors.successBg else colors.dangerBg)
                        .border(
                            1.dp,
                            if (isStatusSuccess) colors.success else colors.dangerText,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isStatusSuccess) Icons.Default.Check else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (isStatusSuccess) colors.success else colors.dangerText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isStatusSuccess) colors.success else colors.dangerText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section 0: Appearance (Light / Dark / System Theme)
            Text(
                text = "APPEARANCE",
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
                    .testTag("appearance_section_card")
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
                                    imageVector = when (themeMode) {
                                        AppThemeMode.DARK -> Icons.Default.DarkMode
                                        AppThemeMode.LIGHT -> Icons.Default.LightMode
                                        AppThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                                    },
                                    contentDescription = "App Theme",
                                    tint = AccentOrange,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "App Theme",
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
                                text = themeMode.shortLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }

                    Text(
                        text = "Switch between Dark Mode, Light Mode, or automatically match your device's system theme.",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val isSelected = mode == themeMode
                            val modeIcon = when (mode) {
                                AppThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                                AppThemeMode.LIGHT -> Icons.Default.LightMode
                                AppThemeMode.DARK -> Icons.Default.DarkMode
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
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
                                        onThemeModeChange(mode)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                                    .testTag("theme_option_${mode.id.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = modeIcon,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = mode.shortLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 1: Phone Migration & JSON Backup
            Text(
                text = "PHONE SWITCHING & BACKUP",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            // Export Feature Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .tourAnchor("settings_security_backup")
                    .testTag("export_section_card")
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
                                .background(colors.successBg)
                                .border(1.dp, colors.success, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = "Export",
                                tint = colors.success,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Export Vault to JSON",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Export Cards or Passes & Tickets separately to portable JSON backups with full themes, logos, tags, and metadata.",
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.warningBg)
                            .border(1.dp, AccentOrange.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = AccentOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        SingleLineAutoFitText(
                            text = "Requires biometric or device PIN verification",
                            maxFontSizeSp = 10.5f,
                            minFontSizeSp = 8.5f,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Option 1: Export Cards (JSON)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { initiateExportWithAuth(ExportType.CARDS) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("export_cards_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export Cards (JSON)",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${cards.size} card${if (cards.size == 1) "" else "s"} • ${ExportManager.CARDS_BACKUP_FILE_NAME}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 2: Export Passes & Tickets (JSON)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { initiateExportWithAuth(ExportType.PASSES) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("export_passes_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionContent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export Passes & Tickets (JSON)",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$nonDemoPassCount pass${if (nonDemoPassCount == 1) "" else "es"} • ${ExportManager.PASSES_BACKUP_FILE_NAME}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.primaryActionContent.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // Import Feature Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("import_section_card")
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
                                .background(colors.infoBg)
                                .border(1.dp, colors.info, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Import",
                                tint = colors.info,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Import Vault from JSON",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Auto-detects Cards, Passes & Tickets backups (including older v1/v2 files) and restores logos, themes, tags, and metadata.",
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dual Import Buttons - Beautifully formatted with zero line wrapping
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // File Picker Option
                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(colors.shadow, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunchImportFile()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                    .testTag("select_file_import_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionContent
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Select File",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Paste JSON Option
                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(colors.shadow, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateUiState {
                                        it.copy(
                                            pasteJsonText = "",
                                            showPasteImportDialog = true
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                    .testTag("paste_json_import_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.surface,
                                    contentColor = colors.textPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Paste JSON",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Auto-Lock & Security
            Text(
                text = "AUTO-LOCK & SECURITY",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            // Auto-Lock Window Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("auto_lock_section_card")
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
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Auto-Lock Window",
                                    tint = AccentOrange,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Auto-Lock Window",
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
                                text = autoLockTimeout.shortLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }

                    Text(
                        text = "Choose how long CardVault stays unlocked when leaving the app or idle (Instant to 2 mins). Auto-lock resumes your last screen; manual lock opens the default page.",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AutoLockTimeout.entries.forEach { option ->
                            val isSelected = option == autoLockTimeout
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
                                        onAutoLockTimeoutChange(option)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                                    .testTag("autolock_option_${option.id.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.shortLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (autoLockTimeout == AutoLockTimeout.INSTANT) {
                                "Locks immediately upon leaving CardVault"
                            } else {
                                "Auto-locks after ${autoLockTimeout.label.lowercase()} in background or idle"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.success
                        )
                    }
                }
            }

            // Quick Preview Hold Duration Card
            QuickCardPreviewCard(
                quickPreviewDelay = quickPreviewDelay,
                onQuickPreviewDelayChange = onQuickPreviewDelayChange,
                quickPreviewStayOpen = quickPreviewStayOpen,
                onQuickPreviewStayOpenChange = onQuickPreviewStayOpenChange,
                quickPreviewStayDuration = quickPreviewStayDuration,
                onQuickPreviewStayDurationChange = onQuickPreviewStayDurationChange,
                onUserActivity = onUserActivity,
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        quickPreviewCardTopPx = coordinates.positionInParent().y.roundToInt()
                    }
                    .tourAnchor("settings_quick_preview_card")
            )

            // Haptic Feedback Toggle Card
            HapticFeedbackCard(
                isHapticsEnabled = isHapticsEnabled,
                onHapticsEnabledChange = onHapticsEnabledChange,
                onUserActivity = onUserActivity,
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        hapticsCardTopPx = coordinates.positionInParent().y.roundToInt()
                    }
                    .tourAnchor("settings_haptics_card")
            )

            // Clipboard Auto-Clear Window Card
            ClipboardAutoClearCard(
                clipboardClearTimeout = clipboardClearTimeout,
                onClipboardClearTimeoutChange = onClipboardClearTimeoutChange,
                onUserActivity = onUserActivity
            )

            // Screenshot Protection (FLAG_SECURE) Toggle Card
            ScreenshotProtectionCard(
                isScreenshotProtectionEnabled = isScreenshotProtectionEnabled,
                onScreenshotProtectionChange = onScreenshotProtectionChange,
                onUserActivity = onUserActivity
            )

            // Auto-Delete Expired Passes Toggle Card (+ brief two-step Add flow note)
            AutoDeletePassesCard(
                isAutoDeleteEnabled = isAutoDeleteExpiredPassesEnabled,
                onAutoDeleteChange = onAutoDeleteExpiredPassesChange,
                onUserActivity = onUserActivity
            )

            // Show on Card visibility toggles (8 card elements)
            ShowOnCardSettingsCard(
                config = cardVisibilityConfig,
                onConfigChange = onCardVisibilityChange,
                onUserActivity = onUserActivity
            )

            // Home Screen Widget Card (Add Widget button)
            HomeWidgetSettingsCard(
                cards = cards,
                onBeforePinWidget = onBeforeSharePicker,
                onUserActivity = onUserActivity
            )

            // Section 3: Cardholder Name Presets
            Text(
                text = "CARDHOLDER PRESETS",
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
                    .testTag("common_names_section_card")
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
                                .background(colors.presetBg)
                                .border(1.dp, colors.preset, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Common Cardholder Names",
                                tint = colors.preset,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Common Cardholder Names",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Save names commonly printed on your cards so CardVault recommends them when adding or editing cards.",
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCommonNameInput,
                            onValueChange = { input ->
                                onUserActivity()
                                onUpdateUiState { it.copy(newCommonNameInput = input) }
                            },
                            placeholder = {
                                Text(
                                    text = "e.g. ALEX JOHNSON",
                                    fontSize = 13.sp,
                                    color = colors.textSecondary.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submitNewCommonName() }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.surfaceElevated,
                                unfocusedContainerColor = colors.surfaceElevated,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("common_name_input")
                        )

                        Box {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(colors.shadow, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = { submitNewCommonName() },
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                    .testTag("add_common_name_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionContent
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (commonNames.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surfaceVariant)
                                .border(1.dp, colors.subtleDivider, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "No common names saved yet. Add a name above for 1-tap recommendations.",
                                fontSize = 11.5.sp,
                                color = colors.textSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            commonNames.forEachIndexed { index, savedName ->
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceVariant)
                                        .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                        .padding(start = 12.dp, end = 4.dp)
                                        .testTag("saved_common_name_chip_$index"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = savedName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onUserActivity()
                                            onRemoveCommonName(savedName)
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("remove_common_name_$index")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $savedName",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Device-to-Device Privacy",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "CardVault is strictly local and offline. Card numbers and CVVs are stored only on this device using Android Keystore hardware keys. The exported JSON backup lets you move your cards to your next phone safely without uploading them to cloud servers.",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (clipboardClearTimeout.isAutoClearEnabled) {
                                "Auto-clearing clipboard clears sensitive data after ${clipboardClearTimeout.label.lowercase()}"
                            } else {
                                "Clipboard auto-clear is off (copied data stays until replaced)"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (clipboardClearTimeout.isAutoClearEnabled) colors.success else colors.textSecondary
                        )
                    }
                }
            }

            // Section 3.5: App Tour & Guide
            Text(
                text = "HELP & WALKTHROUGH",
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
                    .testTag("replay_tour_section_card")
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
                                .background(CardSkyBlue.copy(alpha = 0.25f))
                                .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Replay App Tour",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Interactive App Tour",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Walk through all 9 steps covering AES-256 locking, Quick Preview, Copy All, 12+ networks & 36 themes, haptics, clipboard auto-clear, and JSON backups.",
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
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
                                onReplayTour()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("replay_app_tour_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CardSkyBlue,
                                contentColor = Color(0xFF111111)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color(0xFF111111)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Replay App Tour",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Section 3.6: Open Source, Updates & Issues
            Text(
                text = "OPEN SOURCE & UPDATES",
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
                    .testTag("open_source_links_section_card")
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Link to the source code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceVariant)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable {
                                openExternalUrl("https://github.com/nobrocoding/Card-Vault")
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("source_code_link_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = "Source Code",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "View Source Code",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "github.com/nobrocoding/Card-Vault",
                                fontSize = 11.5.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open GitHub Repository",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 2. Get the latest version + backup recommendation warning
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.warningBg)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Backup Recommended",
                                tint = AccentOrange,
                                modifier = Modifier
                                    .size(17.dp)
                                    .padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recommended: Save a JSON card backup (Export Vault to JSON) before updating to a newer release.",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp,
                                color = colors.textPrimary
                            )
                        }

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
                                    showUpdateBackupWarningDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                    .testTag("get_latest_version_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentOrange,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Get the Latest Version",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // 3. Report issues or bugs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceVariant)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable {
                                openExternalUrl("https://github.com/nobrocoding/Card-Vault/issues")
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("report_issues_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(colors.dangerBg)
                                .border(1.dp, colors.danger, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = "Report Issues or Bugs",
                                tint = colors.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Report Issues or Bugs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "github.com/nobrocoding/Card-Vault/issues",
                                fontSize = 11.5.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open GitHub Issues",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 4. Dual License (MIT & Apache 2.0)
                    OpenSourceLicensesBlock(onOpenUrl = ::openExternalUrl)
                }
            }

            // Section 4: Danger Zone (Delete All Cards)
            Text(
                text = "DANGER ZONE",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = colors.dangerText,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .testTag("delete_all_section_card")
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
                                .background(colors.dangerBg)
                                .border(1.dp, colors.danger, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = "Delete All Cards",
                                tint = colors.danger,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Delete All Cards",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Permanently remove every card and local recovery backup from this device. This cannot be undone.",
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.dangerBg)
                            .border(1.dp, colors.danger.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.danger,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        SingleLineAutoFitText(
                            text = "Requires biometric or device PIN confirmation",
                            maxFontSizeSp = 10.5f,
                            minFontSizeSp = 8.5f,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.dangerText
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (cards.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(colors.shadow, RoundedCornerShape(12.dp))
                            )
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUserActivity()
                                onUpdateUiState { it.copy(showDeleteAllConfirmDialog = true) }
                            },
                            enabled = cards.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(
                                    1.5.dp,
                                    if (cards.isNotEmpty()) colors.border else colors.subtleDivider,
                                    RoundedCornerShape(12.dp)
                                )
                                .testTag("delete_all_cards_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.danger,
                                contentColor = Color.White,
                                disabledContainerColor = colors.surfaceVariant,
                                disabledContentColor = colors.textSecondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SingleLineAutoFitText(
                                text = if (cards.isEmpty()) "Vault Is Empty" else "Delete All ${cards.size} Card${if (cards.size == 1) "" else "s"}",
                                maxFontSizeSp = 13.5f,
                                minFontSizeSp = 10.5f,
                                fontWeight = FontWeight.Bold,
                                color = if (cards.isNotEmpty()) Color.White else colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Custom-crafted brand credit footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .semantics(mergeDescendants = true) {
                            contentDescription = "CardVault, Built with love in India"
                        }
                        .testTag("settings_footer_built_in_india"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GeometricLogoEmblem(size = 20.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Built with ",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Canvas(
                        modifier = Modifier
                            .size(15.dp)
                            .padding(top = 1.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val heartPath = Path().apply {
                            moveTo(w * 0.5f, h * 0.90f)
                            cubicTo(
                                w * 0.14f, h * 0.66f,
                                0f, h * 0.42f,
                                0f, h * 0.27f
                            )
                            cubicTo(
                                0f, h * 0.10f,
                                w * 0.15f, 0f,
                                w * 0.29f, 0f
                            )
                            cubicTo(
                                w * 0.40f, 0f,
                                w * 0.47f, h * 0.08f,
                                w * 0.50f, h * 0.16f
                            )
                            cubicTo(
                                w * 0.53f, h * 0.08f,
                                w * 0.60f, 0f,
                                w * 0.71f, 0f
                            )
                            cubicTo(
                                w * 0.85f, 0f,
                                w, h * 0.10f,
                                w, h * 0.27f
                            )
                            cubicTo(
                                w, h * 0.42f,
                                w * 0.86f, h * 0.66f,
                                w * 0.5f, h * 0.90f
                            )
                            close()
                        }
                        drawPath(
                            path = heartPath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFF6B8B),
                                    Color(0xFFFF2E63),
                                    Color(0xFFD81B60)
                                ),
                                start = Offset(w * 0.2f, 0f),
                                end = Offset(w * 0.85f, h)
                            )
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = w * 0.09f,
                            center = Offset(w * 0.27f, h * 0.24f)
                        )
                    }
                    Text(
                        text = " in India",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = "Fully Open Source",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("settings_footer_opensource")
                )

                Text(
                    text = "Made by @nobrocoding",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("settings_footer_maker")
                )

                val displayVersion = remember(context) {
                    val rawVersion = try {
                        context.packageManager
                            .getPackageInfo(context.packageName, 0)
                            .versionName
                            ?.takeIf { it.isNotBlank() }
                            ?: BuildConfig.VERSION_NAME
                    } catch (_: Exception) {
                        BuildConfig.VERSION_NAME
                    }
                    if (rawVersion.startsWith("v", ignoreCase = true)) rawVersion else "v$rawVersion"
                }

                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceVariant)
                        .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .semantics {
                            contentDescription = "Version $displayVersion"
                        }
                        .testTag("settings_footer_version")
                ) {
                    Text(
                        text = displayVersion,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }

    // Export Confirmation & Options Dialog
    if (showExportResultDialog) {
        Dialog(onDismissRequest = {
            onUserActivity()
            onUpdateUiState { it.copy(showExportResultDialog = false) }
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                // Drop shadow
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.5.dp, y = 4.dp)
                        .background(colors.shadow, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeExportType.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.successBg)
                                .border(1.dp, colors.success, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            val badgeCount = if (exportItemCount > 0) {
                                exportItemCount
                            } else if (activeExportType == ExportType.CARDS) {
                                cards.size
                            } else {
                                nonDemoPassCount
                            }
                            Text(
                                text = "$badgeCount ${if (badgeCount == 1) activeExportType.itemSingular else activeExportType.itemPlural}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.success
                            )
                        }
                    }

                    Text(
                        text = "Save or share ${activeExportType.fileName}:",
                        fontSize = 12.5.sp,
                        color = colors.textSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )

                    // Option 1: Direct Save to Downloads
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { executeDirectSaveToDownloads() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("save_to_downloads_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save to Downloads Folder",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 2: Share / Send File to another device
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { executeShareFile() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("share_export_file_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionContent
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Share Backup File",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 3: Copy JSON String to Clipboard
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
                                val json = resolveActiveExportJson()
                                SecureClipboardManager.copyToClipboard(
                                    context = context,
                                    label = "CardVault JSON",
                                    content = json,
                                    toastMessage = "JSON copied to clipboard!${clipboardClearTimeout.copyToastSuffix()}",
                                    durationSeconds = clipboardClearTimeout.durationSeconds
                                )
                                onUpdateUiState {
                                    it.copy(
                                        isStatusSuccess = true,
                                        statusMessage = if (clipboardClearTimeout.isAutoClearEnabled) {
                                            "Backup JSON copied to clipboard (clears in ${clipboardClearTimeout.shortLabel})"
                                        } else {
                                            "Backup JSON copied to clipboard"
                                        },
                                        showExportResultDialog = false
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("copy_json_string_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surface,
                                contentColor = colors.textPrimary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp), tint = colors.textPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Copy JSON to Clipboard",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 4: Custom Folder Picker via SAF (Safe launcher)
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
                                try {
                                    onLaunchExportDocument(activeExportType.fileName)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Picker unavailable: saving to Downloads instead", Toast.LENGTH_SHORT).show()
                                    executeDirectSaveToDownloads()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("save_file_export_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surfaceVariant,
                                contentColor = colors.textPrimary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.textPrimary)
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Choose Custom Folder...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = {
                            onUserActivity()
                            onUpdateUiState { it.copy(showExportResultDialog = false) }
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Done",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }

    // Paste JSON Import Dialog
    if (showPasteImportDialog) {
        Dialog(onDismissRequest = {
            onUserActivity()
            onUpdateUiState { it.copy(showPasteImportDialog = false) }
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(colors.shadow, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(20.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Paste Backup JSON",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Paste the raw JSON content exported from CardVault:",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = pasteJsonText,
                        onValueChange = { text ->
                            onUserActivity()
                            onUpdateUiState { it.copy(pasteJsonText = text) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .testTag("paste_json_textfield"),
                        placeholder = {
                            Text(
                                text = "{\n  \"app\": \"CardVault\",\n  \"cards\": [ ... ]\n}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = colors.textSecondary.copy(alpha = 0.7f)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.textPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentOrange,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.surfaceElevated,
                            unfocusedContainerColor = colors.surfaceElevated
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                onUserActivity()
                                onUpdateUiState { it.copy(showPasteImportDialog = false) }
                            }
                        ) {
                            Text("Cancel", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                onUserActivity()
                                if (pasteJsonText.isBlank()) {
                                    Toast.makeText(context, "Please paste JSON text first", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    val result = onImportVault(pasteJsonText)
                                    result.onSuccess { summary ->
                                        onUpdateUiState {
                                            it.copy(
                                                isStatusSuccess = true,
                                                statusMessage = summary.formatStatusMessage(),
                                                showPasteImportDialog = false
                                            )
                                        }
                                        Toast.makeText(context, summary.formatShortToast(), Toast.LENGTH_SHORT).show()
                                    }.onFailure { err ->
                                        val msg = err.message ?: "Invalid backup JSON."
                                        onUpdateUiState {
                                            it.copy(
                                                isStatusSuccess = false,
                                                statusMessage = "Import failed: $msg"
                                            )
                                        }
                                        Toast.makeText(context, "Import failed: $msg", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                                .testTag("confirm_paste_import_button")
                        ) {
                            Text("Import JSON", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete All Cards Warning & Confirmation Dialog
    if (showDeleteAllConfirmDialog) {
        Dialog(onDismissRequest = {
            onUserActivity()
            onUpdateUiState { it.copy(showDeleteAllConfirmDialog = false) }
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .testTag("delete_all_confirm_dialog")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.5.dp, y = 4.dp)
                        .background(colors.shadow, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.dangerBg)
                                .border(1.dp, colors.danger, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Warning",
                                tint = colors.danger,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Delete All ${cards.size} Card${if (cards.size == 1) "" else "s"}?",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Permanent Vault Wipe",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.danger
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.dangerBg)
                            .border(1.dp, colors.dangerBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Warning: This will permanently erase all ${cards.size} card${if (cards.size == 1) "" else "s"} and clear local recovery backups from this device. If you have not exported a JSON backup, your cards cannot be recovered.",
                            fontSize = 12.5.sp,
                            color = colors.textPrimary,
                            lineHeight = 17.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.danger,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Authentication required to confirm deletion.",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.dangerText
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onUserActivity()
                                onUpdateUiState { it.copy(showDeleteAllConfirmDialog = false) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("cancel_delete_all_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surface,
                                contentColor = colors.textPrimary
                            )
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(modifier = Modifier.weight(1.3f)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(colors.shadow, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = { initiateDeleteAllWithAuth() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                    .testTag("confirm_delete_all_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.danger,
                                    contentColor = Color.White
                                )
                            ) {
                                SingleLineAutoFitText(
                                    text = "Confirm & Verify",
                                    maxFontSizeSp = 13f,
                                    minFontSizeSp = 10f,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Update Backup Recommendation Warning Dialog
    if (showUpdateBackupWarningDialog) {
        Dialog(onDismissRequest = {
            onUserActivity()
            showUpdateBackupWarningDialog = false
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(colors.shadow, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.warningBg)
                                .border(1.dp, AccentOrange, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Backup Warning",
                                tint = AccentOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Back Up Cards First?",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Recommended Before Updating",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentOrange
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.warningBg)
                            .border(1.dp, AccentOrange.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "It is strongly recommended to export a JSON backup of your saved cards before installing a newer release, especially if upgrading across different APK builds.",
                            fontSize = 12.5.sp,
                            color = colors.textPrimary,
                            lineHeight = 17.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Backup First action
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = {
                                showUpdateBackupWarningDialog = false
                                initiateExportWithAuth(ExportType.CARDS)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("update_warning_backup_first_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionContent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save Card Backup First",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Proceed to GitHub Releases
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = {
                                showUpdateBackupWarningDialog = false
                                openExternalUrl("https://github.com/nobrocoding/Card-Vault/releases")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                .testTag("update_warning_continue_releases_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Continue to Releases",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            onUserActivity()
                            showUpdateBackupWarningDialog = false
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SingleLineAutoFitText(
    text: String,
    maxFontSizeSp: Float,
    minFontSizeSp: Float,
    fontWeight: FontWeight,
    color: Color,
    modifier: Modifier = Modifier
) {
    var fontSizeSp by remember(text, maxFontSizeSp) { mutableFloatStateOf(maxFontSizeSp) }
    Text(
        text = text,
        fontSize = fontSizeSp.sp,
        fontWeight = fontWeight,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if ((result.didOverflowWidth || result.hasVisualOverflow) && fontSizeSp > minFontSizeSp) {
                fontSizeSp = (fontSizeSp - 0.5f).coerceAtLeast(minFontSizeSp)
            }
        },
        modifier = modifier
    )
}

