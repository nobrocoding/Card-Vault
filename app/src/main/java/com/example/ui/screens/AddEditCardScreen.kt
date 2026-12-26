package com.example.ui.screens

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.BankCatalog
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.components.BankDirectorySheet
import com.example.ui.components.BankLogoBadge
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CardPatternBackground
import com.example.ui.components.ContactlessNfcIcon
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.components.ExpiredCardBlockedDialog
import com.example.ui.components.NfcScanCardSheet
import com.example.ui.components.ThemeQuickPreviewOverlay
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import com.example.util.CardExpiryEvaluator
import com.example.util.CardExpiryStatus
import com.example.util.CardImageStorage

import com.example.ui.CardFormDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditCardScreen(
    initialCard: CreditCard?,
    draft: CardFormDraft? = null,
    commonNames: List<String> = emptyList(),
    onDraftChange: (CardFormDraft) -> Unit = {},
    onBack: () -> Unit,
    onBeforePhotoPicker: () -> Unit = {},
    onSave: (
        nickname: String,
        bankName: String,
        holderName: String,
        cardNumber: String,
        expiryDate: String,
        cvv: String,
        colorTheme: CardColorTheme,
        network: CardNetwork,
        cardType: CardType,
        isVirtual: Boolean,
        isPinned: Boolean,
        tag: String,
        billingDay: Int?,
        creditLimit: String,
        bankId: String,
        customImagePath: String,
        blurRadius: Float
    ) -> Unit,
    quickPreviewStayOpen: Boolean = false,
    quickPreviewStayDurationSeconds: Int = 5,
    autoOpenNfcScanner: Boolean = false,
    onAutoOpenNfcConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val colors = VaultTheme.colors
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    val activeDraft = draft ?: CardFormDraft(
        editingCardId = initialCard?.id,
        nickname = initialCard?.nickname ?: "",
        bankName = initialCard?.bankName ?: "",
        holderName = initialCard?.holderName ?: "",
        rawCardNumber = initialCard?.cleanNumber ?: "",
        expiryDate = initialCard?.expiryDate ?: "",
        cvv = initialCard?.cvv ?: "",
        colorTheme = initialCard?.colorTheme ?: CardColorTheme.BLUE,
        network = initialCard?.network ?: CardNetwork.VISA,
        cardType = initialCard?.cardType ?: CardType.CREDIT,
        isPinned = initialCard?.isPinned ?: false,
        tag = initialCard?.tag ?: "",
        billingDay = initialCard?.normalizedBillingDay,
        creditLimit = initialCard?.normalizedCreditLimit ?: "",
        bankId = initialCard?.bankId ?: "",
        customImagePath = initialCard?.customImagePath ?: "",
        blurRadius = initialCard?.normalizedBlurRadius ?: 0f
    )

    val nickname = activeDraft.nickname
    val bankName = activeDraft.bankName
    val holderName = activeDraft.holderName
    var bankNameFieldValue by remember {
        mutableStateOf(TextFieldValue(text = bankName, selection = TextRange(bankName.length)))
    }
    if (bankNameFieldValue.text != bankName) {
        bankNameFieldValue = TextFieldValue(text = bankName, selection = TextRange(bankName.length))
    }
    var holderNameFieldValue by remember {
        mutableStateOf(TextFieldValue(text = holderName, selection = TextRange(holderName.length)))
    }
    if (holderNameFieldValue.text != holderName) {
        holderNameFieldValue = TextFieldValue(text = holderName, selection = TextRange(holderName.length))
    }
    val rawCardNumber = activeDraft.rawCardNumber
    val expiryDate = activeDraft.expiryDate
    val rawExpiryDigits = remember(expiryDate) {
        expiryDate.filter { it.isDigit() }.take(4)
    }
    val formattedExpiryDate = remember(rawExpiryDigits) {
        if (rawExpiryDigits.length > 2) {
            "${rawExpiryDigits.take(2)}/${rawExpiryDigits.drop(2)}"
        } else {
            rawExpiryDigits
        }
    }
    val cvv = activeDraft.cvv
    val selectedColor = activeDraft.colorTheme
    val selectedNetwork = activeDraft.network
    val selectedCardType = activeDraft.cardType
    val isPinned = activeDraft.isPinned
    val selectedTag = activeDraft.tag
    val selectedBillingDay = activeDraft.billingDay?.takeIf { it in 1..31 }
    val selectedCreditLimit = activeDraft.creditLimit
    val selectedBankId = activeDraft.bankId
    val selectedCustomImagePath = activeDraft.customImagePath
    val selectedBlurRadius = activeDraft.blurRadius.coerceIn(0f, 24f)
    val resolvedSelectedBank = remember(selectedBankId) { BankCatalog.findById(selectedBankId) }
    val bankRecommendation = remember(bankName, selectedBankId) {
        BankCatalog.bestRecommendation(bankName, selectedBankId)
    }
    val latestActiveDraft by rememberUpdatedState(activeDraft)
    val isVirtual = false
    var isCvvVisible by remember { mutableStateOf(false) }
    var isNetworkMenuExpanded by remember { mutableStateOf(false) }
    var isThemeMenuExpanded by remember { mutableStateOf(false) }
    var isBillingPickerExpanded by remember { mutableStateOf(false) }
    var showBankDirectory by remember { mutableStateOf(false) }
    var showNfcScanner by remember { mutableStateOf(false) }
    var isImportingBgImage by remember { mutableStateOf(false) }
    val isEditingExistingCard = initialCard != null || activeDraft.editingCardId != null
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(autoOpenNfcScanner) {
        if (autoOpenNfcScanner) {
            showNfcScanner = true
            onAutoOpenNfcConsumed()
        }
    }
    val bgPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImportingBgImage = true
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    try {
                        CardImageStorage.saveBackgroundFromUri(context, uri)
                    } catch (_: Throwable) {
                        null
                    }
                }
                isImportingBgImage = false
                if (!savedPath.isNullOrBlank()) {
                    val draftNow = latestActiveDraft
                    val nextBlur = if (draftNow.blurRadius <= 0f) 6f else draftNow.blurRadius
                    onDraftChange(
                        draftNow.copy(
                            customImagePath = savedPath,
                            blurRadius = nextBlur
                        )
                    )
                } else {
                    errorMessage = "Could not load selected image."
                    Toast.makeText(context, "Could not load selected image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val latestQuickPreviewStayOpen by rememberUpdatedState(quickPreviewStayOpen)
    var previewingTheme by remember { mutableStateOf<CardColorTheme?>(null) }
    var cachedPreviewTheme by remember { mutableStateOf<CardColorTheme?>(null) }
    var isHoldingThemePreview by remember { mutableStateOf(false) }
    var themePreviewRemainingSeconds by remember { mutableStateOf<Int?>(null) }
    if (previewingTheme != null) {
        cachedPreviewTheme = previewingTheme
    }

    LaunchedEffect(previewingTheme, isHoldingThemePreview, quickPreviewStayOpen, quickPreviewStayDurationSeconds) {
        if (previewingTheme != null && !isHoldingThemePreview) {
            if (!quickPreviewStayOpen || quickPreviewStayDurationSeconds <= 0) {
                previewingTheme = null
                themePreviewRemainingSeconds = null
            } else {
                for (sec in quickPreviewStayDurationSeconds downTo 1) {
                    themePreviewRemainingSeconds = sec
                    delay(1000L)
                }
                previewingTheme = null
                themePreviewRemainingSeconds = null
            }
        } else {
            themePreviewRemainingSeconds = null
        }
    }

    BackHandler(enabled = previewingTheme != null) {
        previewingTheme = null
        isHoldingThemePreview = false
        themePreviewRemainingSeconds = null
    }

    DisposableEffect(Unit) {
        onDispose {
            previewingTheme = null
            isHoldingThemePreview = false
            themePreviewRemainingSeconds = null
        }
    }

    var showExpiredBlockedDialog by remember { mutableStateOf(false) }
    var blockedExpiryDisplay by remember { mutableStateOf("") }

    val popularBanks = remember { listOf("Chase", "HDFC Bank", "Barclays", "Citi", "State Bank", "Capital One") }

    // Live preview card object
    val previewCard = remember(
        initialCard?.isDemo,
        nickname,
        bankName,
        holderName,
        rawCardNumber,
        formattedExpiryDate,
        cvv,
        selectedColor,
        selectedNetwork,
        selectedCardType,
        isVirtual,
        isPinned,
        selectedTag,
        selectedBillingDay,
        selectedCreditLimit,
        selectedBankId,
        selectedCustomImagePath,
        selectedBlurRadius
    ) {
        CreditCard(
            id = initialCard?.id ?: 0,
            nickname = nickname.ifEmpty { "Card Preview" },
            bankName = bankName,
            holderName = holderName.ifEmpty { "ALEX JOHNSON" },
            rawNumber = rawCardNumber.ifEmpty { "4111222233335621" },
            expiryDate = formattedExpiryDate.ifEmpty { "12/28" },
            cvv = cvv.ifEmpty { "•••" },
            colorTheme = selectedColor,
            network = selectedNetwork,
            cardType = selectedCardType,
            isVirtual = isVirtual,
            isDemo = initialCard?.isDemo == true,
            isPinned = isPinned,
            tag = selectedTag.trim(),
            billingDay = selectedBillingDay,
            creditLimit = selectedCreditLimit.trim(),
            bankId = selectedBankId,
            customImagePath = selectedCustomImagePath,
            blurRadius = selectedBlurRadius
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .testTag("add_card_screen")
        ) {
        // Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (initialCard != null) "Edit Card" else "Add Card",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.6).sp,
                color = colors.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Live Card Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .tourAnchor("add_edit_live_preview")
            ) {
                CreditCardExpandedView(
                    card = previewCard,
                    isCvvRevealed = true,
                    onToggleCvv = {},
                    onCopyNumber = {},
                    showCopyButton = false
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Action: Scan via NFC (100% offline EMV chip read)
            if (!isEditingExistingCard) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 2.dp, bottom = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 2.5.dp, y = 2.5.dp)
                            .background(colors.shadow, RoundedCornerShape(14.dp))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AccentOrange)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusManager.clearFocus()
                                showNfcScanner = true
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("scan_via_nfc_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ContactlessNfcIcon(
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan Card via NFC",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Form Field 1: Bank Directory Submenu + Live Logo Recommendation
            FormFieldLabel("Bank Name")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 2.dp, bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 2.5.dp, y = 2.5.dp)
                        .background(colors.shadow, RoundedCornerShape(14.dp))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusManager.clearFocus()
                            showBankDirectory = true
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("open_bank_directory_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (resolvedSelectedBank != null) {
                            BankLogoBadge(
                                bank = resolvedSelectedBank,
                                size = 28.dp,
                                cornerRadius = 7.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(colors.surfaceVariant)
                                    .border(1.dp, colors.border, RoundedCornerShape(7.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = resolvedSelectedBank?.name
                                    ?: if (selectedBankId == BankCatalog.OTHER_BANK_ID) "Other Bank (Manual Entry)"
                                    else "Browse ${BankCatalog.banks.size}+ Banks",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (resolvedSelectedBank != null) {
                                    "Logo & theme matched • Tap to change bank"
                                } else {
                                    "Search Indian, Asian & global banks with logos"
                                },
                                fontSize = 10.5.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(AccentOrange)
                            .border(1.dp, colors.border, RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Browse",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            NeubrutalistInputField(
                value = bankNameFieldValue,
                onValueChange = { updated ->
                    bankNameFieldValue = updated
                    val currentMatch = BankCatalog.findById(selectedBankId)
                    val nextBankId = if (currentMatch != null &&
                        !updated.text.trim().equals(currentMatch.name, ignoreCase = true) &&
                        !updated.text.trim().equals(currentMatch.shortName, ignoreCase = true)
                    ) {
                        ""
                    } else {
                        selectedBankId
                    }
                    onDraftChange(activeDraft.copy(bankName = updated.text, bankId = nextBankId))
                },
                placeholder = "Or type bank name manually (e.g. HDFC, SBI, Chase)",
                testTag = "input_bank_name"
            )

            // Live Smart Logo Recommendation Chip
            AnimatedVisibility(visible = bankRecommendation != null) {
                val rec = bankRecommendation
                if (rec != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentOrange.copy(alpha = 0.14f))
                            .border(1.5.dp, AccentOrange, RoundedCornerShape(12.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                bankNameFieldValue = TextFieldValue(
                                    text = rec.name,
                                    selection = TextRange(rec.name.length)
                                )
                                onDraftChange(
                                    activeDraft.copy(
                                        bankId = rec.id,
                                        bankName = rec.name,
                                        colorTheme = if (isEditingExistingCard) activeDraft.colorTheme else rec.defaultTheme
                                    )
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("bank_logo_recommendation_chip"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BankLogoBadge(
                            bank = rec,
                            size = 24.dp,
                            cornerRadius = 6.dp
                        )
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Logo available for ${rec.shortName} — Tap to apply",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Optional one-tap theme sync when editing a card whose theme differs from the bank's default
            AnimatedVisibility(
                visible = isEditingExistingCard &&
                    resolvedSelectedBank != null &&
                    selectedColor != resolvedSelectedBank.defaultTheme
            ) {
                val bankForTheme = resolvedSelectedBank
                if (bankForTheme != null) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDraftChange(activeDraft.copy(colorTheme = bankForTheme.defaultTheme))
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("use_bank_theme_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(bankForTheme.defaultTheme.primaryColor)
                                .border(1.dp, colors.border, CircleShape)
                        )
                        Text(
                            text = "Use ${bankForTheme.shortName} Default Theme",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Quick Bank Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(popularBanks) { bankLabel ->
                    val isSelected = bankLabel.equals(bankName, ignoreCase = true) ||
                        resolvedSelectedBank?.shortName.equals(bankLabel, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colors.selectedChipBg else colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val matched = BankCatalog.search(bankLabel, limit = 1).firstOrNull()
                                if (matched != null) {
                                    bankNameFieldValue = TextFieldValue(
                                        text = matched.name,
                                        selection = TextRange(matched.name.length)
                                    )
                                    onDraftChange(
                                        activeDraft.copy(
                                            bankId = matched.id,
                                            bankName = matched.name,
                                            colorTheme = if (isEditingExistingCard) activeDraft.colorTheme else matched.defaultTheme
                                        )
                                    )
                                } else {
                                    bankNameFieldValue = TextFieldValue(
                                        text = bankLabel,
                                        selection = TextRange(bankLabel.length)
                                    )
                                    onDraftChange(activeDraft.copy(bankName = bankLabel))
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bankLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 2: Card Type Selector (Credit Card vs Debit Card)
            FormFieldLabel("Card Type")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CardType.entries.forEach { typeOption ->
                    val isSelected = typeOption == selectedCardType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) colors.selectedChipBg else colors.surface)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = colors.border,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDraftChange(activeDraft.copy(cardType = typeOption))
                            }
                            .padding(vertical = 12.dp, horizontal = 10.dp)
                            .testTag("card_type_selector_${typeOption.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.selectedChipContent else Color.Transparent)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(colors.selectedChipBg)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = typeOption.displayName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                                color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Payment Network Expandable Menu
            FormFieldLabel("Choose Payment Network")
            val menuBorderColor by animateColorAsState(
                targetValue = if (isNetworkMenuExpanded) colors.accent else colors.border,
                animationSpec = tween(durationMillis = 180),
                label = "networkMenuBorder"
            )
            val chevronRotation by animateFloatAsState(
                targetValue = if (isNetworkMenuExpanded) 180f else 0f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
                label = "networkChevronRotation"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(
                        width = if (isNetworkMenuExpanded) 2.dp else 1.5.dp,
                        color = menuBorderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                // Collapsed/Expanded Selector Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusManager.clearFocus()
                            isNetworkMenuExpanded = !isNetworkMenuExpanded
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("payment_network_dropdown_trigger"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CardNetworkBadge(
                            network = selectedNetwork,
                            isDarkCard = colors.isDark,
                            width = 46.dp,
                            height = 24.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectedNetwork.displayName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isNetworkMenuExpanded) "Collapse payment networks" else "Expand payment networks",
                        tint = if (isNetworkMenuExpanded) colors.accent else colors.textSecondary,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }

                // Expandable Network Options List
                AnimatedVisibility(
                    visible = isNetworkMenuExpanded,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 450f)
                    ) + fadeIn(animationSpec = tween(durationMillis = 140)),
                    exit = shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f)
                    ) + fadeOut(animationSpec = tween(durationMillis = 110))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = colors.border.copy(alpha = 0.2f)
                        )
                        CardNetwork.entries.forEachIndexed { index, networkOption ->
                            val isSelected = networkOption == selectedNetwork
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .background(
                                        if (isSelected) colors.accent.copy(alpha = 0.11f) else Color.Transparent
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDraftChange(activeDraft.copy(network = networkOption))
                                        isNetworkMenuExpanded = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("network_selector_${networkOption.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CardNetworkBadge(
                                        network = networkOption,
                                        isDarkCard = colors.isDark,
                                        width = 44.dp,
                                        height = 22.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = networkOption.displayName,
                                        fontSize = 14.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) colors.accent else colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (index < CardNetwork.entries.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.75.dp,
                                    color = colors.border.copy(alpha = 0.12f),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Card Nickname
            FormFieldLabel("Card Nickname")
            NeubrutalistInputField(
                value = nickname,
                onValueChange = { onDraftChange(activeDraft.copy(nickname = it)) },
                placeholder = "Card Nickname (e.g. Personal, Shopping)",
                testTag = "input_card_nickname"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 4: Cardholder Name
            FormFieldLabel("Cardholder Name")
            NeubrutalistInputField(
                value = holderNameFieldValue,
                onValueChange = { updated ->
                    val upperText = updated.text.uppercase()
                    holderNameFieldValue = updated.copy(text = upperText)
                    onDraftChange(activeDraft.copy(holderName = upperText))
                },
                placeholder = "Alex Johnson",
                testTag = "input_cardholder_name"
            )

            val recommendedNames = remember(commonNames, holderName) {
                val query = holderName.trim()
                if (query.isEmpty()) {
                    commonNames
                } else {
                    val startsWith = commonNames.filter { it.startsWith(query, ignoreCase = true) }
                    val contains = commonNames.filter {
                        !it.startsWith(query, ignoreCase = true) && it.contains(query, ignoreCase = true)
                    }
                    val rest = commonNames.filter { !it.contains(query, ignoreCase = true) }
                    startsWith + contains + rest
                }
            }

            if (recommendedNames.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(recommendedNames) { index, suggestedName ->
                        val isSelected = suggestedName.equals(holderName.trim(), ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (isSelected) {
                                        holderNameFieldValue = TextFieldValue(text = "", selection = TextRange.Zero)
                                        onDraftChange(activeDraft.copy(holderName = ""))
                                    } else {
                                        val upper = suggestedName.uppercase()
                                        holderNameFieldValue = TextFieldValue(
                                            text = upper,
                                            selection = TextRange(upper.length)
                                        )
                                        onDraftChange(activeDraft.copy(holderName = upper))
                                    }
                                }
                                .testTag("common_name_chip_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) colors.selectedChipBg else colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = suggestedName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear $suggestedName",
                                        tint = colors.selectedChipContent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Tip: Add common cardholder names in Settings for 1-tap fill",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 5: Card Number
            val cardNumberTransformation = remember { CreditCardVisualTransformation() }
            val expiryDateTransformation = remember { ExpiryDateVisualTransformation() }

            FormFieldLabel("Card Number")
            NeubrutalistInputField(
                value = rawCardNumber,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(16)
                    val detected = CardNetwork.detectOrNull(filtered)
                    onDraftChange(
                        activeDraft.copy(
                            rawCardNumber = filtered,
                            network = detected ?: activeDraft.network
                        )
                    )
                },
                placeholder = "4111 2222 3333 5621",
                keyboardType = KeyboardType.Number,
                visualTransformation = cardNumberTransformation,
                testTag = "input_card_number"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Row for Expiry & CVV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Expiry Date (MM/YY)
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("Expiry Date (MM/YY)")
                    NeubrutalistInputField(
                        value = rawExpiryDigits,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }.take(4)
                            errorMessage = null
                            onDraftChange(activeDraft.copy(expiryDate = clean))
                        },
                        placeholder = "MM/YY",
                        keyboardType = KeyboardType.Number,
                        visualTransformation = expiryDateTransformation,
                        testTag = "input_expiry_date"
                    )
                    if (rawExpiryDigits.length == 4) {
                        val liveExpiryStatus = CardExpiryEvaluator.evaluate(formattedExpiryDate)
                        when (liveExpiryStatus) {
                            CardExpiryStatus.EXPIRED -> {
                                Text(
                                    text = "Expired card cannot be added",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.danger,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("expiry_inline_expired_warning")
                                )
                            }
                            CardExpiryStatus.EXPIRING_THIS_MONTH -> {
                                Text(
                                    text = "Expires this month (allowed)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AccentOrange,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("expiry_inline_this_month_note")
                                )
                            }
                            else -> Unit
                        }
                    }
                }

                // CVV
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("CVV")
                    NeubrutalistInputField(
                        value = cvv,
                        onValueChange = { input ->
                            onDraftChange(activeDraft.copy(cvv = input.filter { it.isDigit() }.take(4)))
                        },
                        placeholder = "•••",
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        visualTransformation = if (isCvvVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isCvvVisible = !isCvvVisible
                            }) {
                                Icon(
                                    imageVector = if (isCvvVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle CVV Visibility",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        testTag = "input_cvv"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Expandable Card Theme Selector with per-theme Quick Preview
            FormFieldLabel("Card Theme")
            val themeMenuShape = RoundedCornerShape(14.dp)
            val themeMenuBorderColor by animateColorAsState(
                targetValue = if (isThemeMenuExpanded) colors.accent else colors.border,
                animationSpec = tween(durationMillis = 180),
                label = "themeMenuBorder"
            )
            val themeChevronRotation by animateFloatAsState(
                targetValue = if (isThemeMenuExpanded) 180f else 0f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
                label = "themeChevronRotation"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 3.dp, bottom = 3.dp)
            ) {
                // Neo-brutalist hard drop shadow
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, themeMenuShape)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(themeMenuShape)
                        .background(colors.surface)
                        .border(
                            width = if (isThemeMenuExpanded) 2.dp else 1.5.dp,
                            color = themeMenuBorderColor,
                            shape = themeMenuShape
                        )
                ) {
                    // Collapsed / Expanded Header showing current theme swatch, title & rotating chevron
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 58.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusManager.clearFocus()
                                isThemeMenuExpanded = !isThemeMenuExpanded
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                            .testTag("card_theme_dropdown_trigger"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorSwatchCircle(
                                theme = selectedColor,
                                isSelected = false,
                                size = 34.dp,
                                testTag = "selected_theme_header_swatch"
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedColor.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedColor.pattern.displayName} • ${selectedColor.hexCode}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isThemeMenuExpanded) "Collapse card themes" else "Expand card themes",
                            tint = if (isThemeMenuExpanded) colors.accent else colors.textSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(themeChevronRotation)
                        )
                    }

                    // Expandable Theme List with per-theme Preview button
                    AnimatedVisibility(
                        visible = isThemeMenuExpanded,
                        enter = expandVertically(
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 450f)
                        ) + fadeIn(animationSpec = tween(durationMillis = 140)),
                        exit = shrinkVertically(
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f)
                        ) + fadeOut(animationSpec = tween(durationMillis = 110))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_theme_options_list")
                        ) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.border.copy(alpha = 0.2f)
                            )

                            // Custom Background Image + Blur Effect controls inside Theme Picker
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.surface)
                                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                            .clickable(enabled = !isImportingBgImage) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                try {
                                                    onBeforePhotoPicker()
                                                    bgPhotoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                } catch (_: Exception) {
                                                    errorMessage = "Could not open photo picker."
                                                    Toast.makeText(context, "Could not open photo picker", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("import_custom_card_image_button"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = "Import custom card image",
                                            tint = AccentOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = when {
                                                isImportingBgImage -> "Importing…"
                                                selectedCustomImagePath.isNotBlank() -> "Change Custom Image"
                                                else -> "Import Custom Image"
                                            },
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (selectedCustomImagePath.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDraftChange(
                                                    activeDraft.copy(
                                                        customImagePath = "",
                                                        blurRadius = 0f
                                                    )
                                                )
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.surface)
                                                .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                                .testTag("remove_custom_card_image_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove custom image",
                                                tint = colors.dangerText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                if (selectedCustomImagePath.isNotBlank()) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Blur Effect",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "${selectedBlurRadius.roundToInt()} dp",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                color = AccentOrange
                                            )
                                        }
                                        Slider(
                                            value = selectedBlurRadius,
                                            onValueChange = { nextBlur ->
                                                onDraftChange(activeDraft.copy(blurRadius = nextBlur.coerceIn(0f, 24f)))
                                            },
                                            valueRange = 0f..24f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = AccentOrange,
                                                activeTrackColor = AccentOrange,
                                                inactiveTrackColor = colors.border.copy(alpha = 0.25f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("custom_image_blur_slider")
                                        )
                                        Text(
                                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                "Stored privately offline • Slide to soften photo behind card text"
                                            } else {
                                                "Stored privately offline • Scrim contrast fallback active on this Android version"
                                            },
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.border.copy(alpha = 0.2f)
                            )

                            CardColorTheme.entries.forEachIndexed { index, themeOption ->
                                val isSelected = themeOption == selectedColor
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .background(
                                            if (isSelected) colors.accent.copy(alpha = 0.11f) else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDraftChange(activeDraft.copy(colorTheme = themeOption))
                                            isThemeMenuExpanded = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                        .testTag("theme_selector_${themeOption.name}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ColorSwatchCircle(
                                            theme = themeOption,
                                            isSelected = isSelected,
                                            size = 34.dp,
                                            testTag = "swatch_${themeOption.name}"
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = themeOption.title,
                                                fontSize = 14.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isSelected) colors.accent else colors.textPrimary,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = themeOption.pattern.displayName,
                                                fontSize = 11.sp,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    // Compact press-and-hold Preview button (shows live preview only while pressed)
                                    val isPreviewingThis = previewingTheme == themeOption
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .pointerInput(themeOption) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    down.consume()
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    isHoldingThemePreview = true
                                                    themePreviewRemainingSeconds = null
                                                    previewingTheme = themeOption
                                                    try {
                                                        while (true) {
                                                            val event = awaitPointerEvent()
                                                            val change = event.changes.firstOrNull { it.id == down.id }
                                                            if (change == null || !change.pressed) {
                                                                change?.consume()
                                                                break
                                                            }
                                                            change.consume()
                                                        }
                                                    } finally {
                                                        isHoldingThemePreview = false
                                                        if (!latestQuickPreviewStayOpen && previewingTheme == themeOption) {
                                                            previewingTheme = null
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("theme_preview_button_${themeOption.name}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isPreviewingThis) colors.accent.copy(alpha = 0.16f) else colors.surfaceVariant
                                                )
                                                .border(
                                                    width = if (isPreviewingThis) 1.5.dp else 1.2.dp,
                                                    color = if (isPreviewingThis) colors.accent else colors.border.copy(alpha = 0.65f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Visibility,
                                                contentDescription = "Hold to preview ${themeOption.title}",
                                                tint = if (isPreviewingThis) colors.accent else colors.textPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Preview",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPreviewingThis) colors.accent else colors.textPrimary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                if (index < CardColorTheme.entries.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.75.dp,
                                        color = colors.border.copy(alpha = 0.12f),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Card Tag Selector (Preset chips + optional custom tag input)
            FormFieldLabel("Card Tag")
            val trimmedSelectedTag = selectedTag.trim()
            val presetOptions = remember { listOf("None") + CreditCard.PRESET_TAGS }

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .testTag("card_tag_preset_chips"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetOptions.forEach { preset ->
                    val isNone = preset == "None"
                    val isChipSelected = if (isNone) {
                        trimmedSelectedTag.isEmpty()
                    } else {
                        trimmedSelectedTag.equals(preset, ignoreCase = true)
                    }
                    val chipShape = RoundedCornerShape(10.dp)

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .padding(end = 2.dp, bottom = 2.dp)
                    ) {
                        if (isChipSelected) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.dp)
                                    .background(colors.shadow, chipShape)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(
                                    when {
                                        isChipSelected && !isNone -> AccentOrange
                                        isChipSelected && isNone -> colors.selectedChipBg
                                        else -> colors.surface
                                    }
                                )
                                .border(
                                    width = if (isChipSelected) 1.5.dp else 1.2.dp,
                                    color = colors.border,
                                    shape = chipShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    focusManager.clearFocus()
                                    onDraftChange(activeDraft.copy(tag = if (isNone) "" else preset))
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("tag_chip_${preset.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!isNone) {
                                Text(
                                    text = "#",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isChipSelected) Color.White else AccentOrange
                                )
                            }
                            Text(
                                text = preset,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isChipSelected && !isNone -> Color.White
                                    isChipSelected && isNone -> colors.selectedChipContent
                                    else -> colors.textPrimary
                                }
                            )
                        }
                    }
                }
            }

            NeubrutalistInputField(
                value = selectedTag,
                onValueChange = { input ->
                    val cleaned = input.take(24)
                    onDraftChange(activeDraft.copy(tag = cleaned))
                },
                placeholder = "Custom tag (optional, e.g. Dining, Crypto)",
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                trailingIcon = if (selectedTag.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDraftChange(activeDraft.copy(tag = ""))
                            },
                            modifier = Modifier.testTag("clear_custom_tag_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear card tag",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else null,
                testTag = "input_custom_tag"
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Optional Billing / Due Date Selector (Day of month 1-31)
            FormFieldLabel("Billing / Due Date (Optional)")
            val billingCardShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("billing_day_selector_card")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 2.5.dp, y = 3.dp)
                        .background(colors.shadow, billingCardShape)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(billingCardShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.border, billingCardShape)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusManager.clearFocus()
                                isBillingPickerExpanded = !isBillingPickerExpanded
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("billing_day_toggle_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (selectedBillingDay != null) colors.accent.copy(alpha = 0.16f) else colors.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selectedBillingDay != null) colors.accent.copy(alpha = 0.6f) else colors.border.copy(alpha = 0.5f),
                                        RoundedCornerShape(9.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Billing due date",
                                    tint = if (selectedBillingDay != null) colors.accent else colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (selectedBillingDay != null) {
                                        "Due on ${CreditCard.formatOrdinalDay(selectedBillingDay)}"
                                    } else {
                                        "No due date set"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isBillingPickerExpanded) {
                                        "Tap a day below (1–31)"
                                    } else {
                                        "Tap to choose monthly statement day"
                                    },
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedBillingDay != null) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDraftChange(activeDraft.copy(billingDay = null))
                                    },
                                    modifier = Modifier.testTag("clear_billing_day_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear billing due date",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isBillingPickerExpanded) "Collapse date picker" else "Expand date picker",
                                tint = colors.textPrimary,
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(if (isBillingPickerExpanded) 180f else 0f)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isBillingPickerExpanded,
                        enter = expandVertically(tween(180, easing = FastOutSlowInEasing)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(150, easing = FastOutSlowInEasing)) + fadeOut(tween(120))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        ) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.border.copy(alpha = 0.16f),
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("billing_day_grid"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..31).forEach { day ->
                                    val isDaySelected = selectedBillingDay == day
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isDaySelected) AccentOrange else colors.surfaceVariant)
                                            .border(
                                                width = if (isDaySelected) 1.5.dp else 1.dp,
                                                color = if (isDaySelected) colors.border else colors.border.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val updatedDay = if (isDaySelected) null else day
                                                onDraftChange(activeDraft.copy(billingDay = updatedDay))
                                                if (updatedDay != null) {
                                                    isBillingPickerExpanded = false
                                                }
                                            }
                                            .testTag("billing_day_option_$day"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = if (isDaySelected) FontWeight.Black else FontWeight.Bold,
                                            color = if (isDaySelected) Color.White else colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Optional Credit Limit Reminder Field (shown for Credit Cards only)
            AnimatedVisibility(
                visible = selectedCardType == CardType.CREDIT,
                enter = expandVertically(tween(180, easing = FastOutSlowInEasing)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(150, easing = FastOutSlowInEasing)) + fadeOut(tween(120))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FormFieldLabel("Credit Limit (Optional)")
                    NeubrutalistInputField(
                        value = selectedCreditLimit,
                        onValueChange = { input ->
                            onDraftChange(activeDraft.copy(creditLimit = input.take(32)))
                        },
                        placeholder = "e.g. ₹1,50,000 or $5,000",
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        trailingIcon = if (selectedCreditLimit.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDraftChange(activeDraft.copy(creditLimit = ""))
                                    },
                                    modifier = Modifier.testTag("clear_credit_limit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear credit limit",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else null,
                        testTag = "input_credit_limit"
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            // Pin to Top Neo-Brutalist Toggle Card
            val pinCardShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 3.dp, bottom = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, pinCardShape)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 64.dp)
                        .clip(pinCardShape)
                        .background(if (isPinned) AccentOrange.copy(alpha = 0.10f) else colors.surface)
                        .border(
                            width = if (isPinned) 2.dp else 1.5.dp,
                            color = colors.border,
                            shape = pinCardShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusManager.clearFocus()
                            onDraftChange(activeDraft.copy(isPinned = !isPinned))
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("toggle_pin_to_top"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isPinned) AccentOrange else colors.surfaceVariant)
                                .border(1.2.dp, colors.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pin to Top",
                                tint = if (isPinned) Color.White else colors.textPrimary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(35f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pin to Top",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isPinned) {
                                    "Pinned to the top of your Home deck"
                                } else {
                                    "Keep this card at the top of your Home deck"
                                },
                                fontSize = 11.5.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPinned) AccentOrange else colors.surfaceVariant)
                            .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("pin_to_top_status_badge")
                    ) {
                        Text(
                            text = if (isPinned) "PINNED" else "OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            color = if (isPinned) Color.White else colors.textSecondary
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = colors.danger,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Bottom Fixed "Save Card" Button (compacts smoothly when soft keyboard is visible)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (isKeyboardOpen) 8.dp else 14.dp)
                .testTag("save_card_button_container")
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
                    if (rawCardNumber.length < 12) {
                        errorMessage = "Please enter a valid card number"
                        return@Button
                    }
                    val monthNum = rawExpiryDigits.take(2).toIntOrNull()
                    if (rawExpiryDigits.length < 4 || monthNum == null || monthNum !in 1..12) {
                        errorMessage = "Please enter a valid expiry date (MM/YY)"
                        return@Button
                    }
                    // Fetch current device date and reject already-expired cards (allow cards expiring this month)
                    if (CardExpiryEvaluator.isExpired(formattedExpiryDate)) {
                        errorMessage = "This card has already expired ($formattedExpiryDate) and cannot be added."
                        blockedExpiryDisplay = formattedExpiryDate
                        showExpiredBlockedDialog = true
                        return@Button
                    }
                    if (cvv.length < 3) {
                        errorMessage = "Please enter CVV"
                        return@Button
                    }
                    errorMessage = null
                    onSave(
                        nickname,
                        bankName,
                        holderName,
                        rawCardNumber,
                        formattedExpiryDate,
                        cvv,
                        selectedColor,
                        selectedNetwork,
                        selectedCardType,
                        isVirtual,
                        isPinned,
                        selectedTag.trim(),
                        selectedBillingDay,
                        if (selectedCardType == CardType.CREDIT) selectedCreditLimit.trim() else "",
                        selectedBankId,
                        selectedCustomImagePath,
                        selectedBlurRadius
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isKeyboardOpen) 50.dp else 58.dp)
                    .border(1.5.dp, colors.border, RoundedCornerShape(16.dp))
                    .testTag("save_card_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionContent
                )
            ) {
                Text(
                    text = "Save Card",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
        }

        // Press-and-hold Theme Quick Preview Overlay (shown only while finger is held on Preview)
        AnimatedVisibility(
            visible = previewingTheme != null,
            enter = fadeIn(tween(130, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(110, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(110, easing = FastOutSlowInEasing)
                ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(40f),
            label = "themeQuickPreviewOverlay"
        ) {
            val activePreviewTheme = previewingTheme ?: cachedPreviewTheme
            if (activePreviewTheme != null) {
                ThemeQuickPreviewOverlay(
                    theme = activePreviewTheme,
                    previewCard = previewCard,
                    stayOpenAfterRelease = quickPreviewStayOpen,
                    remainingSeconds = themePreviewRemainingSeconds,
                    onDismissTap = if (!isHoldingThemePreview && quickPreviewStayOpen) {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            previewingTheme = null
                            themePreviewRemainingSeconds = null
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }

    if (showExpiredBlockedDialog) {
        ExpiredCardBlockedDialog(
            expiryDate = blockedExpiryDisplay,
            onDismiss = { showExpiredBlockedDialog = false }
        )
    }

    if (showBankDirectory) {
        BankDirectorySheet(
            selectedBankId = selectedBankId,
            initialQuery = if (resolvedSelectedBank == null) bankName else "",
            onSelectBank = { bank ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                bankNameFieldValue = TextFieldValue(
                    text = bank.name,
                    selection = TextRange(bank.name.length)
                )
                onDraftChange(
                    activeDraft.copy(
                        bankId = bank.id,
                        bankName = bank.name,
                        colorTheme = if (isEditingExistingCard) activeDraft.colorTheme else bank.defaultTheme
                    )
                )
                showBankDirectory = false
            },
            onSelectOtherBank = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDraftChange(
                    activeDraft.copy(
                        bankId = BankCatalog.OTHER_BANK_ID,
                        bankName = if (resolvedSelectedBank != null) "" else bankName
                    )
                )
                if (resolvedSelectedBank != null) {
                    bankNameFieldValue = TextFieldValue("")
                }
                showBankDirectory = false
            },
            onDismiss = { showBankDirectory = false }
        )
    }

    if (showNfcScanner) {
        NfcScanCardSheet(
            onCardRead = { nfcData ->
                showNfcScanner = false
                val updatedHolder = if (nfcData.holderName.isNotBlank()) {
                    nfcData.holderName
                } else {
                    latestActiveDraft.holderName
                }
                if (nfcData.holderName.isNotBlank()) {
                    holderNameFieldValue = TextFieldValue(
                        text = nfcData.holderName,
                        selection = TextRange(nfcData.holderName.length)
                    )
                }
                onDraftChange(
                    latestActiveDraft.copy(
                        rawCardNumber = nfcData.cardNumber,
                        expiryDate = nfcData.expiryDate.ifBlank { latestActiveDraft.expiryDate },
                        holderName = updatedHolder,
                        network = nfcData.network
                    )
                )
                errorMessage = null
                Toast.makeText(
                    context,
                    "Card scanned via NFC — enter CVV manually",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showNfcScanner = false }
        )
    }
}

@Composable
fun FormFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = VaultTheme.colors.textPrimary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NeubrutalistInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String = ""
) {
    val colors = VaultTheme.colors
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .testTag(testTag)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = colors.textSecondary.copy(alpha = 0.6f),
                    fontSize = 15.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.border,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(220L)
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NeubrutalistInputField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String = ""
) {
    val colors = VaultTheme.colors
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .testTag(testTag)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = colors.textSecondary.copy(alpha = 0.6f),
                    fontSize = 15.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.border,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(220L)
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                }
        )
    }
}

@Composable
fun ColorSwatchCircle(
    theme: CardColorTheme,
    isSelected: Boolean,
    size: Dp = 42.dp,
    testTag: String? = "swatch_${theme.name}",
    onClick: (() -> Unit)? = null
) {
    val colors = VaultTheme.colors

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(theme.primaryColor)
            .border(
                width = if (isSelected) 2.5.dp else 1.5.dp,
                color = if (isSelected) colors.textPrimary else colors.border.copy(alpha = 0.65f),
                shape = CircleShape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (theme.isPatterned) {
            CardPatternBackground(
                theme = theme,
                compact = true
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = theme.textColor,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

/**
 * VisualTransformation that spaces card numbers into 4x4 groups
 */
class CreditCardVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 16) text.text.substring(0..15) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i % 4 == 3 && i != 15) {
                out += " "
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val spaces = (offset - 1) / 4
                return (offset + spaces).coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val spaces = offset / 5
                return (offset - spaces).coerceAtMost(text.length)
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

/**
 * VisualTransformation that formats 4-digit expiry input as MM/YY
 * without mutating the underlying text buffer or causing IME cursor jumps.
 */
class ExpiryDateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.take(4)
        val out = if (digits.length > 2) {
            "${digits.substring(0, 2)}/${digits.substring(2)}"
        } else {
            digits
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return if (digits.length > 2 && clamped > 2) {
                    clamped + 1
                } else {
                    clamped
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, out.length)
                return if (digits.length > 2 && clamped > 2) {
                    (clamped - 1).coerceAtMost(digits.length)
                } else {
                    clamped.coerceAtMost(digits.length)
                }
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}
