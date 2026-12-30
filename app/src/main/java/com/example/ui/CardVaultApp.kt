package com.example.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LocalCardVisibilityConfig
import com.example.security.BiometricHelper
import com.example.ui.components.AddTypeChooserSheet
import com.example.ui.components.CardExpiryAlertDialog
import com.example.ui.screens.AddEditCardScreen
import com.example.ui.screens.AddEditPassScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.ExpandedCardModal
import com.example.ui.screens.ExpandedPassModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.tour.InAppTourOverlay
import com.example.ui.tour.LocalTourAnchors
import com.example.ui.tour.TourAnchorRegistry
import com.example.ui.tour.TourStep
import com.example.util.CardExpiryEvaluator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CardVaultApp(
    viewModel: CardVaultViewModel = viewModel(),
    activity: FragmentActivity? = null
) {
    val context = LocalContext.current
    val systemHaptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val selectedCard by viewModel.selectedCard.collectAsStateWithLifecycle()
    val isAddEditOpen by viewModel.isAddEditScreenOpen.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val editingCard by viewModel.cardBeingEdited.collectAsStateWithLifecycle()
    val cardFormDraft by viewModel.cardFormDraft.collectAsStateWithLifecycle()
    val showWelcomeScreen by viewModel.showWelcomeScreen.collectAsStateWithLifecycle()
    val lastLockReason by viewModel.lastLockReason.collectAsStateWithLifecycle()
    val autoLockTimeout by viewModel.autoLockTimeout.collectAsStateWithLifecycle()
    val quickPreviewDelay by viewModel.quickPreviewDelay.collectAsStateWithLifecycle()
    val quickPreviewStayOpen by viewModel.quickPreviewStayOpen.collectAsStateWithLifecycle()
    val quickPreviewStayDuration by viewModel.quickPreviewStayDuration.collectAsStateWithLifecycle()
    val isHapticsEnabled by viewModel.isHapticsEnabled.collectAsStateWithLifecycle()
    val clipboardClearTimeout by viewModel.clipboardClearTimeout.collectAsStateWithLifecycle()
    val isScreenshotProtectionEnabled by viewModel.isScreenshotProtectionEnabled.collectAsStateWithLifecycle()
    val passes by viewModel.passes.collectAsStateWithLifecycle()
    val activeBrowseTab by viewModel.activeBrowseTab.collectAsStateWithLifecycle()
    val isAddTypeChooserOpen by viewModel.isAddTypeChooserOpen.collectAsStateWithLifecycle()
    val isAddEditPassOpen by viewModel.isAddEditPassOpen.collectAsStateWithLifecycle()
    val passBeingEdited by viewModel.passBeingEdited.collectAsStateWithLifecycle()
    val selectedPass by viewModel.selectedPass.collectAsStateWithLifecycle()
    val isAutoDeleteExpiredPassesEnabled by viewModel.isAutoDeleteExpiredPassesEnabled.collectAsStateWithLifecycle()
    val cardVisibilityConfig by viewModel.cardVisibilityConfig.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val commonNames by viewModel.commonNames.collectAsStateWithLifecycle()
    var addFabBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var isAddTypeChooserMorphActive by remember { mutableStateOf(false) }
    var openOcrOnAddCard by remember { mutableStateOf(false) }

    val haptic = remember(systemHaptic, isHapticsEnabled) {
        if (isHapticsEnabled) {
            systemHaptic
        } else {
            object : HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
            }
        }
    }
    val settingsUiState by viewModel.settingsUiState.collectAsStateWithLifecycle()
    val isCvvRevealed by viewModel.isCvvRevealed.collectAsStateWithLifecycle()
    val focusedCardIndex by viewModel.focusedCardIndex.collectAsStateWithLifecycle()
    val clipboardCountdown by viewModel.clipboardCountdown.collectAsStateWithLifecycle()
    val isTourActive by viewModel.isTourActive.collectAsStateWithLifecycle()
    val currentTourStep by viewModel.currentTourStep.collectAsStateWithLifecycle()
    val dismissedExpiryAlertKeys by viewModel.dismissedExpiryAlertKeys.collectAsStateWithLifecycle()
    val dismissedBankLogoPromptCardIds by viewModel.dismissedBankLogoPromptCardIds.collectAsStateWithLifecycle()
    val pendingDeepLinkCardId by viewModel.pendingDeepLinkCardId.collectAsStateWithLifecycle()

    LaunchedEffect(showWelcomeScreen, cards, pendingDeepLinkCardId) {
        if (!showWelcomeScreen && pendingDeepLinkCardId != null) {
            viewModel.consumePendingDeepLinkIfReady(cards)
        }
    }

    val tourAnchors = remember { TourAnchorRegistry() }
    val displayCards = remember(cards, isTourActive) {
        if (cards.isEmpty() && isTourActive) {
            listOf(viewModel.sampleTourCard())
        } else {
            cards
        }
    }
    val pendingExpiryAlerts = remember(cards, dismissedExpiryAlertKeys, showWelcomeScreen) {
        if (showWelcomeScreen) {
            emptyList()
        } else {
            CardExpiryEvaluator.findAlertableCards(cards).filterNot { alert ->
                dismissedExpiryAlertKeys.contains(CardExpiryEvaluator.alertKey(alert))
            }
        }
    }

    var cachedSelectedCard by remember { mutableStateOf(selectedCard) }
    if (selectedCard != null) {
        cachedSelectedCard = selectedCard
    }
    var cachedSelectedPass by remember { mutableStateOf(selectedPass) }
    if (selectedPass != null) {
        cachedSelectedPass = selectedPass
    }
    var cachedEditingPass by remember { mutableStateOf(passBeingEdited) }
    if (isAddEditPassOpen) {
        cachedEditingPass = passBeingEdited
    }
    var cachedEditingCard by remember { mutableStateOf(editingCard) }
    var cachedCardFormDraft by remember { mutableStateOf(cardFormDraft) }
    if (isAddEditOpen) {
        cachedEditingCard = editingCard
        cachedCardFormDraft = cardFormDraft
    }

    // Register SAF launchers at root so results are never dropped if the vault locks mid-picker
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            val activeExportType = settingsUiState.exportType
            val jsonToSave = settingsUiState.exportedJsonData.ifBlank {
                if (activeExportType == ExportType.PASSES) viewModel.exportPassesJson()
                else viewModel.exportCardsJson()
            }
            scope.launch {
                val writeResult = withContext(Dispatchers.IO) {
                    try {
                        val outputStream = context.contentResolver.openOutputStream(uri)
                            ?: return@withContext Result.failure<Unit>(
                                IllegalStateException("Could not open selected location for writing.")
                            )
                        outputStream.use { os ->
                            os.write(jsonToSave.toByteArray(Charsets.UTF_8))
                            os.flush()
                        }
                        Result.success(Unit)
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
                writeResult.onSuccess {
                    viewModel.updateSettingsUiState {
                        it.copy(
                            isStatusSuccess = true,
                            statusMessage = "Saved ${activeExportType.fileName} successfully!",
                            showExportResultDialog = false
                        )
                    }
                    Toast.makeText(context, "Backup file saved successfully!", Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    val errMsg = e.localizedMessage ?: "Unable to save backup file."
                    viewModel.updateSettingsUiState {
                        it.copy(
                            isStatusSuccess = false,
                            statusMessage = "Save error: $errMsg"
                        )
                    }
                    Toast.makeText(context, "Save error: $errMsg", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val readResult = withContext(Dispatchers.IO) {
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                            ?: return@withContext Result.failure<String>(
                                IllegalStateException("Unable to open the selected file.")
                            )
                        val content = inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                            reader.readText()
                        }
                        if (content.isBlank()) {
                            return@withContext Result.failure<String>(
                                IllegalArgumentException("Selected file is empty.")
                            )
                        }
                        Result.success(content)
                    } catch (e: SecurityException) {
                        Result.failure(
                            IllegalStateException("Permission denied while reading the selected file.")
                        )
                    } catch (e: Exception) {
                        Result.failure(
                            IllegalStateException(e.localizedMessage ?: "Could not read the selected file.")
                        )
                    }
                }

                readResult.onSuccess { jsonString ->
                    val result = try {
                        viewModel.importVaultJson(jsonString)
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                    result.onSuccess { summary ->
                        viewModel.updateSettingsUiState {
                            it.copy(
                                isStatusSuccess = true,
                                statusMessage = summary.formatStatusMessage()
                            )
                        }
                        Toast.makeText(context, summary.formatShortToast(), Toast.LENGTH_SHORT).show()
                    }.onFailure { err ->
                        val msg = err.message ?: "Invalid backup JSON file."
                        viewModel.updateSettingsUiState {
                            it.copy(
                                isStatusSuccess = false,
                                statusMessage = "Import failed: $msg"
                            )
                        }
                        Toast.makeText(context, "Import failed: $msg", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { err ->
                    val msg = err.message ?: "Could not read the selected file."
                    viewModel.updateSettingsUiState {
                        it.copy(
                            isStatusSuccess = false,
                            statusMessage = "Import failed: $msg"
                        )
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Observe app lifecycle to run auto-lock timer window (Instant to 2 mins) on background/foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (activity?.isChangingConfigurations != true) {
                        viewModel.onAppBackgrounded()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    viewModel.onAppForegrounded()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle back button presses gracefully ONLY when unlocked for unlocked menus
    BackHandler(enabled = !showWelcomeScreen && isSettingsOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissSettings()
    }

    BackHandler(enabled = !showWelcomeScreen && isAddEditOpen && !isSettingsOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissAddEditScreen()
    }

    BackHandler(enabled = !showWelcomeScreen && selectedCard != null && !isAddEditOpen && !isSettingsOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissExpandedView()
    }

    // When on welcome/lock screen, pressing back exits the app instead of bypassing the lock
    BackHandler(enabled = showWelcomeScreen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        activity?.finish()
    }

    // When on unlocked BrowseScreen, pressing back locks the vault and finishes activity
    BackHandler(
        enabled = !showWelcomeScreen &&
            !isAddEditOpen &&
            !isAddEditPassOpen &&
            !isAddTypeChooserOpen &&
            !isSettingsOpen &&
            selectedCard == null &&
            selectedPass == null
    ) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.manualLockVault()
        activity?.finish()
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides haptic,
        LocalCardVisibilityConfig provides cardVisibilityConfig,
        LocalTourAnchors provides tourAnchors
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = showWelcomeScreen,
                transitionSpec = {
                    if (!targetState) {
                        // Unlock: HomeScreen -> BrowseScreen
                        (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = spring(
                                    dampingRatio = 0.86f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )) togetherWith
                            (fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 1.03f,
                                    animationSpec = tween(150, easing = FastOutSlowInEasing)
                                ))
                    } else {
                        // Lock: BrowseScreen -> HomeScreen
                        (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.97f,
                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                            )) togetherWith
                            (fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 0.96f,
                                    animationSpec = tween(140, easing = FastOutSlowInEasing)
                                ))
                    }
                },
                label = "welcomeBrowseTransition"
            ) { isLocked ->
                if (isLocked) {
                    HomeScreen(
                        cards = displayCards,
                        lockReason = lastLockReason,
                        onGetStarted = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Unlock CardVault",
                                    subtitle = "Authenticate to access payment cards",
                                    onSuccess = { viewModel.dismissWelcomeScreen() },
                                    onError = { msg ->
                                        Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                viewModel.dismissWelcomeScreen()
                            }
                        }
                    )
                } else {
                    BrowseScreen(
                        cards = displayCards,
                        passes = passes,
                        activeTab = activeBrowseTab,
                        onTabChange = { tab ->
                            viewModel.setActiveBrowseTab(tab)
                        },
                        onCardClick = { card ->
                            if (!isTourActive) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.selectCard(card)
                            }
                        },
                        onPassClick = { pass ->
                            if (!isTourActive) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.selectPass(pass)
                            }
                        },
                        onAddCardClick = {
                            if (isTourActive) {
                                if (currentTourStep == TourStep.PASSES_AND_CODES) {
                                    viewModel.nextTourStep()
                                }
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.openAddTypeChooser()
                            }
                        },
                        onLockVaultClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.manualLockVault()
                        },
                        onSettingsClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.openSettings()
                        },
                        sortMode = sortMode,
                        onSortModeChange = { mode ->
                            viewModel.setSortMode(mode)
                        },
                        focusedIndex = focusedCardIndex,
                        onFocusedIndexChange = { index ->
                            viewModel.setFocusedCardIndex(index)
                        },
                        clipboardCountdown = clipboardCountdown,
                        quickPreviewDelayMs = if (isTourActive) 0L else quickPreviewDelay.durationMs,
                        quickPreviewStayOpen = quickPreviewStayOpen,
                        quickPreviewStayDurationSeconds = quickPreviewStayDuration.durationSeconds,
                        onQuickPreviewActivity = {
                            viewModel.onUserActivity()
                        },
                        isAddTypeChooserActive = isAddTypeChooserOpen || isAddTypeChooserMorphActive,
                        onFabBoundsChanged = { bounds ->
                            addFabBoundsInRoot = bounds
                        }
                    )
                }
            }

            // Overlay: Expanded Card View (Screen 2)
            AnimatedVisibility(
                visible = !showWelcomeScreen && selectedCard != null && !isAddEditOpen && !isSettingsOpen,
                enter = fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                    slideInVertically(
                        initialOffsetY = { (it * 0.12f).toInt() },
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                exit = fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                    slideOutVertically(
                        targetOffsetY = { (it * 0.14f).toInt() },
                        animationSpec = tween(150, easing = FastOutSlowInEasing)
                    ),
                label = "expandedCardTransition"
            ) {
                ExpandedCardModal(
                    card = selectedCard ?: cachedSelectedCard,
                    allCards = displayCards,
                isCvvRevealed = isCvvRevealed,
                onToggleCvv = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (!isCvvRevealed && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "CVV Security Check",
                            subtitle = "Verify identity to reveal CVV",
                            onSuccess = { viewModel.toggleCvvReveal() },
                            onError = {
                                Toast.makeText(context, "Verification needed to reveal CVV", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.toggleCvvReveal()
                    }
                },
                onCopyNumber = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyCardNumber(context, card)
                },
                onCopyAllDetails = { card, onCopied ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "Copy Full Card Details",
                            subtitle = "Verify identity to copy all card details including CVV",
                            onSuccess = {
                                viewModel.copyAllCardDetails(context, card)
                                onCopied()
                            },
                            onError = {
                                Toast.makeText(context, "Verification needed to copy full card details", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.copyAllCardDetails(context, card)
                        onCopied()
                    }
                },
                onCopyCardholder = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyCardholder(context, card)
                },
                onCopyExpiry = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyExpiry(context, card)
                },
                onCopyCvv = { card, onCopied ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!isCvvRevealed && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "CVV Security Check",
                            subtitle = "Verify identity to copy CVV",
                            onSuccess = {
                                viewModel.revealCvv()
                                viewModel.copyCvv(context, card)
                                onCopied()
                            },
                            onError = {
                                Toast.makeText(context, "Verification needed to copy CVV", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.copyCvv(context, card)
                        onCopied()
                    }
                },
                onSelectOtherCard = { otherCard ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectCard(otherCard)
                },
                onTogglePin = { cardToToggle ->
                    viewModel.togglePinCard(cardToToggle)
                    val msg = if (cardToToggle.isPinned) "Card unpinned" else "Card pinned to top"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                onEditCard = { cardToEdit ->
                    if (cardToEdit.isDemo) return@ExpandedCardModal
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "Edit Card",
                            subtitle = "Authenticate to edit ${cardToEdit.nickname.ifBlank { cardToEdit.displayBankOrNetwork }}",
                            onSuccess = { viewModel.openEditCard(cardToEdit) },
                            onError = { msg ->
                                Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.openEditCard(cardToEdit)
                    }
                },
                onDeleteCard = { cardToDelete ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.deleteCard(cardToDelete)
                },
                dismissedBankLogoPromptCardIds = dismissedBankLogoPromptCardIds,
                onDismissBankLogoPrompt = { cardId ->
                    viewModel.dismissBankLogoPrompt(cardId)
                },
                onDismiss = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissExpandedView()
                }
            )
        }

        // Overlay: Add/Edit Card Screen (Screen 3) - Snappy FAB expansion + slide
        AnimatedVisibility(
            visible = !showWelcomeScreen && isAddEditOpen && !isSettingsOpen,
            enter = slideInVertically(
                initialOffsetY = { (it * 0.14f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + scaleIn(
                initialScale = 0.92f,
                transformOrigin = TransformOrigin(0.88f, 0.92f),
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(tween(170, easing = FastOutSlowInEasing)),
            exit = slideOutVertically(
                targetOffsetY = { (it * 0.14f).toInt() },
                animationSpec = tween(160, easing = FastOutSlowInEasing)
            ) + scaleOut(
                targetScale = 0.93f,
                transformOrigin = TransformOrigin(0.88f, 0.92f),
                animationSpec = tween(160, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(140, easing = FastOutSlowInEasing)),
            label = "addEditCardTransition"
        ) {
            AddEditCardScreen(
                initialCard = if (isAddEditOpen) editingCard else cachedEditingCard,
                draft = if (isAddEditOpen) cardFormDraft else cachedCardFormDraft,
                commonNames = commonNames,
                onDraftChange = { draft ->
                    viewModel.updateCardFormDraft(draft)
                },
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissAddEditScreen()
                },
                onBeforePhotoPicker = {
                    viewModel.suppressAutoLockForSystemPicker()
                },
                onSave = { nickname, bankName, holder, number, exp, cvv, color, network, cardType, isVirtual, isPinned, tag, billingDay, creditLimit, bankId, customImagePath, blurRadius ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.saveCard(
                        nickname = nickname,
                        bankName = bankName,
                        holderName = holder,
                        cardNumber = number,
                        expiryDate = exp,
                        cvv = cvv,
                        colorTheme = color,
                        network = network,
                        cardType = cardType,
                        isVirtual = isVirtual,
                        isPinned = isPinned,
                        tag = tag,
                        billingDay = billingDay,
                        creditLimit = creditLimit,
                        bankId = bankId,
                        customImagePath = customImagePath,
                        blurRadius = blurRadius
                    )
                    Toast.makeText(context, "${cardType.displayName} securely saved to vault", Toast.LENGTH_SHORT).show()
                },
                quickPreviewStayOpen = quickPreviewStayOpen,
                quickPreviewStayDurationSeconds = quickPreviewStayDuration.durationSeconds,
                autoOpenOcrScanner = openOcrOnAddCard,
                onAutoOpenOcrConsumed = { openOcrOnAddCard = false }
            )
        }

        // Overlay: Expanded Pass / Ticket Scanner Modal
        AnimatedVisibility(
            visible = !showWelcomeScreen &&
                selectedPass != null &&
                !isAddEditOpen &&
                !isAddEditPassOpen &&
                !isSettingsOpen,
            enter = fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    initialOffsetY = { (it * 0.12f).toInt() },
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                slideOutVertically(
                    targetOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = tween(150, easing = FastOutSlowInEasing)
                ),
            label = "expandedPassTransition"
        ) {
            ExpandedPassModal(
                pass = selectedPass ?: cachedSelectedPass,
                onCopyCode = { passToCopy ->
                    viewModel.copyPassCode(context, passToCopy)
                },
                onTogglePin = { passToToggle ->
                    viewModel.togglePinPass(passToToggle)
                    val msg = if (passToToggle.isPinned) "Pass unpinned" else "Pass pinned to top"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                onEditPass = { passToEdit ->
                    viewModel.openEditPass(passToEdit)
                },
                onDeletePass = { passToDelete ->
                    viewModel.deletePass(passToDelete)
                    Toast.makeText(context, "Pass deleted", Toast.LENGTH_SHORT).show()
                },
                onDismiss = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissExpandedPass()
                }
            )
        }

        // Overlay: Add/Edit Pass & Ticket Screen
        AnimatedVisibility(
            visible = !showWelcomeScreen && isAddEditPassOpen && !isSettingsOpen,
            enter = slideInVertically(
                initialOffsetY = { (it * 0.14f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(tween(170, easing = FastOutSlowInEasing)),
            exit = slideOutVertically(
                targetOffsetY = { (it * 0.14f).toInt() },
                animationSpec = tween(160, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(140, easing = FastOutSlowInEasing)),
            label = "addEditPassTransition"
        ) {
            AddEditPassScreen(
                initialPass = if (isAddEditPassOpen) passBeingEdited else cachedEditingPass,
                onBeforePhotoPicker = {
                    viewModel.suppressAutoLockForSystemPicker()
                },
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissAddEditPass()
                },
                onSave = { title, issuer, category, code, format, eventDate, autoDeleteDate, theme, pinned ->
                    viewModel.savePass(
                        title = title,
                        issuer = issuer,
                        category = category,
                        codeValue = code,
                        barcodeFormat = format,
                        eventDate = eventDate,
                        autoDeleteDate = autoDeleteDate,
                        colorTheme = theme,
                        isPinned = pinned
                    )
                    Toast.makeText(context, "${category.displayName} saved to vault", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Overlay: Shared-bounds FAB-to-Menu Morphing Add Type Chooser
        AddTypeChooserSheet(
            isVisible = !showWelcomeScreen && isAddTypeChooserOpen && !isSettingsOpen,
            fabBoundsInRoot = addFabBoundsInRoot,
            snapHidden = showWelcomeScreen || isSettingsOpen || isAddEditOpen || isAddEditPassOpen,
            onSelectPaymentCard = {
                openOcrOnAddCard = false
                viewModel.chooseAddPaymentCard()
            },
            onSelectPassOrTicket = {
                openOcrOnAddCard = false
                viewModel.chooseAddPass()
            },
            onSelectScanOcr = {
                openOcrOnAddCard = true
                viewModel.chooseAddPaymentCard()
            },
            onDismiss = {
                viewModel.dismissAddTypeChooser()
            },
            onMorphActiveChange = { active ->
                isAddTypeChooserMorphActive = active
            }
        )

        // Overlay: Settings Screen (Screen 4) - Snappy slide + fade
        AnimatedVisibility(
            visible = !showWelcomeScreen && isSettingsOpen,
            enter = slideInHorizontally(
                initialOffsetX = { (it * 0.18f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(tween(170, easing = FastOutSlowInEasing)),
            exit = slideOutHorizontally(
                targetOffsetX = { (it * 0.18f).toInt() },
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(140, easing = FastOutSlowInEasing)),
            label = "settingsTransition"
        ) {
            SettingsScreen(
                cards = cards,
                passes = passes,
                commonNames = commonNames,
                onAddCommonName = { name ->
                    viewModel.addCommonName(name)
                },
                onRemoveCommonName = { name ->
                    viewModel.removeCommonName(name)
                },
                onDeleteAllCards = {
                    viewModel.deleteAllCards()
                },
                autoLockTimeout = autoLockTimeout,
                onAutoLockTimeoutChange = { timeout ->
                    viewModel.setAutoLockTimeout(timeout)
                },
                quickPreviewDelay = quickPreviewDelay,
                onQuickPreviewDelayChange = { delayOption ->
                    viewModel.setQuickPreviewDelay(delayOption)
                },
                quickPreviewStayOpen = quickPreviewStayOpen,
                onQuickPreviewStayOpenChange = { stayOpen ->
                    viewModel.setQuickPreviewStayOpen(stayOpen)
                },
                quickPreviewStayDuration = quickPreviewStayDuration,
                onQuickPreviewStayDurationChange = { duration ->
                    viewModel.setQuickPreviewStayDuration(duration)
                },
                isHapticsEnabled = isHapticsEnabled,
                onHapticsEnabledChange = { enabled ->
                    viewModel.setHapticsEnabled(enabled)
                    if (enabled) {
                        systemHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                },
                clipboardClearTimeout = clipboardClearTimeout,
                onClipboardClearTimeoutChange = { timeout ->
                    viewModel.setClipboardClearTimeout(timeout)
                },
                isScreenshotProtectionEnabled = isScreenshotProtectionEnabled,
                onScreenshotProtectionChange = { enabled ->
                    viewModel.setScreenshotProtectionEnabled(enabled)
                },
                isAutoDeleteExpiredPassesEnabled = isAutoDeleteExpiredPassesEnabled,
                onAutoDeleteExpiredPassesChange = { enabled ->
                    viewModel.setAutoDeleteExpiredPassesEnabled(enabled)
                },
                cardVisibilityConfig = cardVisibilityConfig,
                onCardVisibilityChange = { transform ->
                    viewModel.updateCardVisibilityConfig(transform)
                },
                themeMode = themeMode,
                onThemeModeChange = { mode ->
                    viewModel.setThemeMode(mode)
                },
                uiState = settingsUiState,
                onUpdateUiState = { transform ->
                    viewModel.updateSettingsUiState(transform)
                },
                onLaunchExportDocument = { fileName ->
                    viewModel.suppressAutoLockForSystemPicker()
                    try {
                        exportDocumentLauncher.launch(fileName)
                    } catch (e: Exception) {
                        val msg = "File picker unavailable on this device."
                        viewModel.updateSettingsUiState {
                            it.copy(isStatusSuccess = false, statusMessage = msg)
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onLaunchImportFile = {
                    viewModel.suppressAutoLockForSystemPicker()
                    try {
                        importFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    } catch (e: Exception) {
                        val msg = "Could not open file picker: ${e.localizedMessage ?: "No file manager available."}"
                        viewModel.updateSettingsUiState {
                            it.copy(isStatusSuccess = false, statusMessage = msg)
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                },
                onBeforeSharePicker = {
                    viewModel.suppressAutoLockForSystemPicker()
                },
                onUserActivity = {
                    viewModel.onUserActivity()
                },
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissSettings()
                },
                onExportCards = {
                    viewModel.exportCardsJson()
                },
                onExportPasses = {
                    viewModel.exportPassesJson()
                },
                onImportCards = { jsonString ->
                    viewModel.importCardsJson(jsonString)
                },
                onImportVault = { jsonString ->
                    viewModel.importVaultJson(jsonString)
                },
                onReplayTour = {
                    viewModel.startTour(fromReplay = true)
                },
                activeTourStep = if (isTourActive) currentTourStep else null
            )
        }

        // Expiring / Expiry-Month Card Alert Popup on unlocked home screen
        if (!showWelcomeScreen &&
            !isTourActive &&
            !isAddEditOpen &&
            !isAddEditPassOpen &&
            !isAddTypeChooserOpen &&
            !isSettingsOpen &&
            selectedCard == null &&
            selectedPass == null &&
            pendingExpiryAlerts.isNotEmpty()
        ) {
            CardExpiryAlertDialog(
                alerts = pendingExpiryAlerts,
                onDismiss = {
                    viewModel.acknowledgeExpiryAlerts(pendingExpiryAlerts)
                },
                onViewCard = { card ->
                    viewModel.acknowledgeExpiryAlerts(pendingExpiryAlerts)
                    viewModel.selectCard(card)
                }
            )
        }

        // In-App Spotlight Tour Overlay
        AnimatedVisibility(
            visible = isTourActive,
            enter = fadeIn(tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(180, easing = FastOutSlowInEasing))
        ) {
            BackHandler {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.previousTourStep()
            }
            InAppTourOverlay(
                currentStep = currentTourStep,
                onNextStep = { viewModel.nextTourStep() },
                onSkipTour = { viewModel.skipTour() },
                onCompleteTour = { viewModel.completeTour() },
                isScreenshotProtectionEnabled = isScreenshotProtectionEnabled,
                onScreenshotProtectionChange = { enabled ->
                    viewModel.setScreenshotProtectionEnabled(enabled)
                }
            )
        }
        }
    }
}
