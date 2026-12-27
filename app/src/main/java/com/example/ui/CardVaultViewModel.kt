package com.example.ui

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CardRepository
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CardVisibilityConfig
import com.example.model.CreditCard
import com.example.model.PassBarcodeFormat
import com.example.model.PassCategory
import com.example.model.PassColorTheme
import com.example.model.VaultPass
import com.example.security.SecureClipboardManager
import com.example.ui.theme.AppThemeMode
import com.example.ui.tour.TourStep
import com.example.util.CardExpiryAlert
import com.example.util.CardExpiryEvaluator
import com.example.util.YearMonthValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AutoLockTimeout(
    val id: String,
    val label: String,
    val shortLabel: String,
    val durationMs: Long
) {
    INSTANT("INSTANT", "Instant", "Instant", 0L),
    THIRTY_SECONDS("30_SECONDS", "30 Seconds", "30s", 30_000L),
    ONE_MINUTE("1_MINUTE", "1 Minute", "1 min", 60_000L),
    TWO_MINUTES("2_MINUTES", "2 Minutes", "2 min", 120_000L);

    companion object {
        fun fromId(id: String?): AutoLockTimeout {
            return entries.firstOrNull { it.id == id } ?: INSTANT
        }
    }
}

enum class QuickPreviewDelay(
    val id: String,
    val label: String,
    val shortLabel: String,
    val durationMs: Long
) {
    OFF("OFF", "Off", "Off", 0L),
    HALF_SECOND("0_5_SEC", "0.5 Seconds", "0.5s", 500L),
    ONE_SECOND("1_SEC", "1 Second", "1s", 1_000L),
    TWO_SECONDS("2_SEC", "2 Seconds", "2s", 2_000L),
    THREE_SECONDS("3_SEC", "3 Seconds", "3s", 3_000L);

    companion object {
        fun fromId(id: String?): QuickPreviewDelay {
            return entries.firstOrNull { it.id == id } ?: HALF_SECOND
        }
    }
}

enum class QuickPreviewStayDuration(
    val id: String,
    val label: String,
    val shortLabel: String,
    val durationSeconds: Int
) {
    THREE_SECONDS("3_SEC", "3 Seconds", "3s", 3),
    FIVE_SECONDS("5_SEC", "5 Seconds", "5s", 5),
    TEN_SECONDS("10_SEC", "10 Seconds", "10s", 10),
    FIFTEEN_SECONDS("15_SEC", "15 Seconds", "15s", 15),
    THIRTY_SECONDS("30_SEC", "30 Seconds", "30s", 30);

    val durationMs: Long
        get() = durationSeconds * 1_000L

    companion object {
        fun fromId(id: String?): QuickPreviewStayDuration {
            return entries.firstOrNull { it.id == id } ?: FIVE_SECONDS
        }
    }
}

enum class ClipboardClearTimeout(
    val id: String,
    val label: String,
    val shortLabel: String,
    val durationSeconds: Int
) {
    OFF("OFF", "Never (Off)", "Off", 0),
    FORTY_FIVE_SECONDS("45_SEC", "45 Seconds", "45s", 45),
    SIXTY_SECONDS("60_SEC", "60 Seconds", "60s", 60),
    TWO_MINUTES("2_MIN", "2 Minutes", "2 min", 120),
    THREE_MINUTES("3_MIN", "3 Minutes", "3 min", 180),
    FIVE_MINUTES("5_MIN", "5 Minutes", "5 min", 300);

    val isAutoClearEnabled: Boolean
        get() = durationSeconds > 0

    fun copyToastSuffix(): String {
        return if (isAutoClearEnabled) " (Clears in $shortLabel)" else ""
    }

    companion object {
        fun fromId(id: String?): ClipboardClearTimeout {
            return entries.firstOrNull { it.id == id } ?: FORTY_FIVE_SECONDS
        }

        fun formatCountdown(seconds: Int): String {
            return if (seconds >= 60) {
                "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
            } else {
                "${seconds}s"
            }
        }
    }
}

enum class LockReason {
    INITIAL,
    AUTO,
    MANUAL
}

enum class CardSortMode(
    val id: String,
    val label: String,
    val shortLabel: String
) {
    PINNED_FIRST("PINNED_FIRST", "Pinned First", "Sort"),
    BANK("BANK", "Bank A–Z", "Bank A-Z"),
    EXPIRING_SOON("EXPIRING_SOON", "Expiring Soon", "Expiring")
}

enum class VaultBrowseTab {
    CARDS,
    PASSES
}

data class CardFormDraft(
    val editingCardId: Long? = null,
    val nickname: String = "",
    val bankName: String = "",
    val holderName: String = "",
    val rawCardNumber: String = "",
    val expiryDate: String = "",
    val cvv: String = "",
    val colorTheme: CardColorTheme = CardColorTheme.BLUE,
    val network: CardNetwork = CardNetwork.VISA,
    val cardType: CardType = CardType.CREDIT,
    val isPinned: Boolean = false,
    val tag: String = "",
    val billingDay: Int? = null,
    val creditLimit: String = "",
    val bankId: String = "",
    val customImagePath: String = "",
    val blurRadius: Float = 0f
)

enum class ExportType(
    val fileName: String,
    val title: String,
    val authTitle: String,
    val authSubtitle: String,
    val shareSubject: String,
    val itemSingular: String,
    val itemPlural: String
) {
    CARDS(
        fileName = com.example.util.ExportManager.CARDS_BACKUP_FILE_NAME,
        title = "Cards Export Ready",
        authTitle = "Export Vault Cards",
        authSubtitle = "Confirm identity to export card credentials to JSON",
        shareSubject = "CardVault Cards Backup",
        itemSingular = "Card",
        itemPlural = "Cards"
    ),
    PASSES(
        fileName = com.example.util.ExportManager.PASSES_BACKUP_FILE_NAME,
        title = "Passes Export Ready",
        authTitle = "Export Passes & Tickets",
        authSubtitle = "Confirm identity to export your passes and tickets to JSON",
        shareSubject = "CardVault Passes & Tickets Backup",
        itemSingular = "Pass",
        itemPlural = "Passes"
    )
}

data class SettingsUiState(
    val showExportResultDialog: Boolean = false,
    val exportType: ExportType = ExportType.CARDS,
    val exportItemCount: Int = 0,
    val exportedJsonData: String = "",
    val showPasteImportDialog: Boolean = false,
    val pasteJsonText: String = "",
    val showDeleteAllConfirmDialog: Boolean = false,
    val newCommonNameInput: String = "",
    val statusMessage: String? = null,
    val isStatusSuccess: Boolean = true
)

class CardVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CardRepository(application)

    private val rawCards: StateFlow<List<CreditCard>> = repository.cards
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _sortMode = MutableStateFlow(CardSortMode.PINNED_FIRST)
    val sortMode: StateFlow<CardSortMode> = _sortMode.asStateFlow()

    val isSortedByBank: StateFlow<Boolean> = _sortMode
        .map { it == CardSortMode.BANK }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    // Cards stream: later indices draw in front in BrowseScreen's stack and bottom tabs.
    val cards: StateFlow<List<CreditCard>> = combine(rawCards, _sortMode) { list, mode ->
        sortCards(list, mode)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedCard = MutableStateFlow<CreditCard?>(null)
    val selectedCard: StateFlow<CreditCard?> = _selectedCard.asStateFlow()

    private val _isAddEditScreenOpen = MutableStateFlow(false)
    val isAddEditScreenOpen: StateFlow<Boolean> = _isAddEditScreenOpen.asStateFlow()

    private val _cardBeingEdited = MutableStateFlow<CreditCard?>(null)
    val cardBeingEdited: StateFlow<CreditCard?> = _cardBeingEdited.asStateFlow()

    private val _cardFormDraft = MutableStateFlow<CardFormDraft?>(null)
    val cardFormDraft: StateFlow<CardFormDraft?> = _cardFormDraft.asStateFlow()

    private val _showWelcomeScreen = MutableStateFlow(true)
    val showWelcomeScreen: StateFlow<Boolean> = _showWelcomeScreen.asStateFlow()

    private val _lastLockReason = MutableStateFlow(LockReason.INITIAL)
    val lastLockReason: StateFlow<LockReason> = _lastLockReason.asStateFlow()

    private val _autoLockTimeout = MutableStateFlow(
        AutoLockTimeout.fromId(repository.getAutoLockTimeoutId())
    )
    val autoLockTimeout: StateFlow<AutoLockTimeout> = _autoLockTimeout.asStateFlow()

    private val _commonNames = MutableStateFlow(repository.getCommonNames())
    val commonNames: StateFlow<List<String>> = _commonNames.asStateFlow()

    private val _themeMode = MutableStateFlow(
        AppThemeMode.fromId(repository.getThemeModeId())
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _quickPreviewDelay = MutableStateFlow(
        QuickPreviewDelay.fromId(repository.getQuickPreviewDelayId())
    )
    val quickPreviewDelay: StateFlow<QuickPreviewDelay> = _quickPreviewDelay.asStateFlow()

    private val _quickPreviewStayOpen = MutableStateFlow(repository.isQuickPreviewStayOpen())
    val quickPreviewStayOpen: StateFlow<Boolean> = _quickPreviewStayOpen.asStateFlow()

    private val _quickPreviewStayDuration = MutableStateFlow(
        QuickPreviewStayDuration.fromId(repository.getQuickPreviewStayDurationId())
    )
    val quickPreviewStayDuration: StateFlow<QuickPreviewStayDuration> = _quickPreviewStayDuration.asStateFlow()

    private val _isHapticsEnabled = MutableStateFlow(repository.isHapticsEnabled())
    val isHapticsEnabled: StateFlow<Boolean> = _isHapticsEnabled.asStateFlow()

    private val _clipboardClearTimeout = MutableStateFlow(
        ClipboardClearTimeout.fromId(repository.getClipboardClearTimeoutId())
    )
    val clipboardClearTimeout: StateFlow<ClipboardClearTimeout> = _clipboardClearTimeout.asStateFlow()

    val passes: StateFlow<List<VaultPass>> = repository.passes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeBrowseTab = MutableStateFlow(VaultBrowseTab.CARDS)
    val activeBrowseTab: StateFlow<VaultBrowseTab> = _activeBrowseTab.asStateFlow()

    private val _isAddTypeChooserOpen = MutableStateFlow(false)
    val isAddTypeChooserOpen: StateFlow<Boolean> = _isAddTypeChooserOpen.asStateFlow()

    private val _isAddEditPassOpen = MutableStateFlow(false)
    val isAddEditPassOpen: StateFlow<Boolean> = _isAddEditPassOpen.asStateFlow()

    private val _passBeingEdited = MutableStateFlow<VaultPass?>(null)
    val passBeingEdited: StateFlow<VaultPass?> = _passBeingEdited.asStateFlow()

    private val _selectedPass = MutableStateFlow<VaultPass?>(null)
    val selectedPass: StateFlow<VaultPass?> = _selectedPass.asStateFlow()

    private val _isAutoDeleteExpiredPassesEnabled = MutableStateFlow(
        repository.isAutoDeleteExpiredPassesEnabled()
    )
    val isAutoDeleteExpiredPassesEnabled: StateFlow<Boolean> =
        _isAutoDeleteExpiredPassesEnabled.asStateFlow()

    private val _isScreenshotProtectionEnabled = MutableStateFlow(
        repository.isScreenshotProtectionEnabled()
    )
    val isScreenshotProtectionEnabled: StateFlow<Boolean> = _isScreenshotProtectionEnabled.asStateFlow()

    private val _cardVisibilityConfig = MutableStateFlow(repository.getCardVisibilityConfig())
    val cardVisibilityConfig: StateFlow<CardVisibilityConfig> = _cardVisibilityConfig.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _settingsUiState = MutableStateFlow(SettingsUiState())
    val settingsUiState: StateFlow<SettingsUiState> = _settingsUiState.asStateFlow()

    private val _isCvvRevealed = MutableStateFlow(false)
    val isCvvRevealed: StateFlow<Boolean> = _isCvvRevealed.asStateFlow()

    private val _focusedCardIndex = MutableStateFlow(0)
    val focusedCardIndex: StateFlow<Int> = _focusedCardIndex.asStateFlow()

    val clipboardCountdown = SecureClipboardManager.countdownSeconds

    private val _isTourActive = MutableStateFlow(!repository.hasCompletedTour())
    val isTourActive: StateFlow<Boolean> = _isTourActive.asStateFlow()

    private val _currentTourStep = MutableStateFlow(TourStep.HARDWARE_LOCKED_VAULT)
    val currentTourStep: StateFlow<TourStep> = _currentTourStep.asStateFlow()

    private val _dismissedExpiryAlertKeys = MutableStateFlow<Set<String>>(emptySet())
    val dismissedExpiryAlertKeys: StateFlow<Set<String>> = _dismissedExpiryAlertKeys.asStateFlow()

    private val _dismissedBankLogoPromptCardIds = MutableStateFlow(
        repository.getDismissedBankLogoPromptCardIds()
    )
    val dismissedBankLogoPromptCardIds: StateFlow<Set<Long>> = _dismissedBankLogoPromptCardIds.asStateFlow()

    private val _pendingDeepLinkCardId = MutableStateFlow<Long?>(null)
    val pendingDeepLinkCardId: StateFlow<Long?> = _pendingDeepLinkCardId.asStateFlow()

    private var tourStartedFromUnlockedState: Boolean = false
    private var tourSnapshotIsSettingsOpen: Boolean = false

    private var backgroundTimestampMs: Long? = null
    private var backgroundLockJob: Job? = null
    private var inactivityLockJob: Job? = null
    private var suppressNextAutoLockForPicker: Boolean = false

    init {
        viewModelScope.launch {
            repository.seedInitialCardsIfEmpty()
            repository.seedDemoPassIfNeeded()
            repository.purgeExpiredPassesIfEnabled()
        }
    }

    private fun nowElapsedMs(): Long {
        return try {
            SystemClock.elapsedRealtime()
        } catch (_: Throwable) {
            System.currentTimeMillis()
        }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        _autoLockTimeout.value = timeout
        repository.setAutoLockTimeoutId(timeout.id)
        if (!_showWelcomeScreen.value) {
            restartInactivityTimer()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        repository.setThemeModeId(mode.id)
    }

    fun dismissBankLogoPrompt(cardId: Long) {
        repository.dismissBankLogoPromptForCard(cardId)
        _dismissedBankLogoPromptCardIds.value = _dismissedBankLogoPromptCardIds.value + cardId
    }

    fun setQuickPreviewDelay(delay: QuickPreviewDelay) {
        _quickPreviewDelay.value = delay
        repository.setQuickPreviewDelayId(delay.id)
    }

    fun setQuickPreviewStayOpen(stayOpen: Boolean) {
        _quickPreviewStayOpen.value = stayOpen
        repository.setQuickPreviewStayOpen(stayOpen)
    }

    fun setQuickPreviewStayDuration(duration: QuickPreviewStayDuration) {
        _quickPreviewStayDuration.value = duration
        repository.setQuickPreviewStayDurationId(duration.id)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _isHapticsEnabled.value = enabled
        repository.setHapticsEnabled(enabled)
    }

    fun setClipboardClearTimeout(timeout: ClipboardClearTimeout) {
        _clipboardClearTimeout.value = timeout
        repository.setClipboardClearTimeoutId(timeout.id)
        if (!timeout.isAutoClearEnabled) {
            SecureClipboardManager.cancelAutoClear()
        }
    }

    fun setScreenshotProtectionEnabled(enabled: Boolean) {
        _isScreenshotProtectionEnabled.value = enabled
        repository.setScreenshotProtectionEnabled(enabled)
    }

    fun setAutoDeleteExpiredPassesEnabled(enabled: Boolean) {
        _isAutoDeleteExpiredPassesEnabled.value = enabled
        repository.setAutoDeleteExpiredPassesEnabled(enabled)
        if (enabled) {
            viewModelScope.launch {
                repository.purgeExpiredPassesIfEnabled()
            }
        }
    }

    fun updateCardVisibilityConfig(transform: (CardVisibilityConfig) -> CardVisibilityConfig) {
        val updated = transform(_cardVisibilityConfig.value)
        _cardVisibilityConfig.value = updated
        repository.saveCardVisibilityConfig(updated)
    }

    fun setActiveBrowseTab(tab: VaultBrowseTab) {
        _activeBrowseTab.value = tab
    }

    fun acknowledgeExpiryAlerts(alerts: List<CardExpiryAlert>) {
        if (alerts.isEmpty()) return
        val newKeys = alerts.map { CardExpiryEvaluator.alertKey(it) }
        _dismissedExpiryAlertKeys.value = _dismissedExpiryAlertKeys.value + newKeys
    }

    fun suppressAutoLockForSystemPicker() {
        suppressNextAutoLockForPicker = true
    }

    fun onUserActivity() {
        if (!_showWelcomeScreen.value) {
            restartInactivityTimer()
        }
    }

    fun onAppBackgrounded() {
        if (_showWelcomeScreen.value) return

        inactivityLockJob?.cancel()
        inactivityLockJob = null

        if (suppressNextAutoLockForPicker) {
            // Do not auto-lock immediately while an in-app system file picker / share sheet is open
            backgroundTimestampMs = nowElapsedMs()
            return
        }

        val timeoutMs = _autoLockTimeout.value.durationMs
        backgroundTimestampMs = nowElapsedMs()

        backgroundLockJob?.cancel()
        if (timeoutMs == 0L) {
            autoLockVault()
        } else {
            backgroundLockJob = viewModelScope.launch {
                delay(timeoutMs)
                autoLockVault()
            }
        }
    }

    fun onAppForegrounded() {
        val wasPickerFlow = suppressNextAutoLockForPicker
        suppressNextAutoLockForPicker = false

        backgroundLockJob?.cancel()
        backgroundLockJob = null

        val bgTs = backgroundTimestampMs
        backgroundTimestampMs = null

        if (_showWelcomeScreen.value) return

        val timeoutMs = _autoLockTimeout.value.durationMs
        if (bgTs != null && !wasPickerFlow) {
            val elapsed = nowElapsedMs() - bgTs
            if (elapsed >= timeoutMs) {
                autoLockVault()
                return
            }
        }

        restartInactivityTimer()
    }

    private fun restartInactivityTimer() {
        inactivityLockJob?.cancel()
        if (_isTourActive.value) {
            inactivityLockJob = null
            return
        }
        val timeoutMs = _autoLockTimeout.value.durationMs
        if (timeoutMs > 0L && !_showWelcomeScreen.value) {
            inactivityLockJob = viewModelScope.launch {
                delay(timeoutMs)
                autoLockVault()
            }
        } else {
            inactivityLockJob = null
        }
    }

    fun setSortMode(mode: CardSortMode) {
        _sortMode.value = mode
    }

    fun toggleSortByBank() {
        _sortMode.value = when (_sortMode.value) {
            CardSortMode.PINNED_FIRST -> CardSortMode.BANK
            CardSortMode.BANK -> CardSortMode.EXPIRING_SOON
            CardSortMode.EXPIRING_SOON -> CardSortMode.PINNED_FIRST
        }
    }

    fun openWelcomeScreen() {
        manualLockVault()
    }

    fun dismissWelcomeScreen() {
        _showWelcomeScreen.value = false
        backgroundTimestampMs = null
        backgroundLockJob?.cancel()
        backgroundLockJob = null
        if (_isTourActive.value && _currentTourStep.value == TourStep.HARDWARE_LOCKED_VAULT) {
            tourStartedFromUnlockedState = true
            _currentTourStep.value = TourStep.SWIPE_CARD_STACK
            syncScreenForTourStep(TourStep.SWIPE_CARD_STACK)
        }
        restartInactivityTimer()
    }

    /**
     * Auto-lock: locks the vault and hides sensitive CVV, while preserving the exact
     * screen, menu, card modal, or draft form state so the user resumes where they left off.
     */
    fun autoLockVault() {
        backgroundLockJob?.cancel()
        backgroundLockJob = null
        inactivityLockJob?.cancel()
        inactivityLockJob = null
        backgroundTimestampMs = null

        if (_showWelcomeScreen.value) return

        _showWelcomeScreen.value = true
        _lastLockReason.value = LockReason.AUTO
        _isCvvRevealed.value = false
        _dismissedExpiryAlertKeys.value = emptySet()
    }

    /**
     * Manual lock (via lock icon or back exit): locks the vault and resets all open menus
     * and overlays so the next unlock opens on the default page (BrowseScreen).
     */
    fun manualLockVault() {
        backgroundLockJob?.cancel()
        backgroundLockJob = null
        inactivityLockJob?.cancel()
        inactivityLockJob = null
        backgroundTimestampMs = null
        suppressNextAutoLockForPicker = false

        _showWelcomeScreen.value = true
        _lastLockReason.value = LockReason.MANUAL
        _selectedCard.value = null
        _isCvvRevealed.value = false
        _isAddEditScreenOpen.value = false
        _cardBeingEdited.value = null
        _cardFormDraft.value = null
        _isAddTypeChooserOpen.value = false
        _isAddEditPassOpen.value = false
        _passBeingEdited.value = null
        _selectedPass.value = null
        _isSettingsOpen.value = false
        _settingsUiState.value = SettingsUiState()
        _focusedCardIndex.value = 0
        _dismissedExpiryAlertKeys.value = emptySet()
        _pendingDeepLinkCardId.value = null
    }

    fun requestOpenCardAfterUnlock(cardId: Long) {
        if (cardId <= 0L) return
        _pendingDeepLinkCardId.value = cardId
        if (!_showWelcomeScreen.value) {
            consumePendingDeepLinkIfReady(cards.value)
        }
    }

    fun consumePendingDeepLinkIfReady(availableCards: List<CreditCard>) {
        if (_showWelcomeScreen.value) return
        val targetId = _pendingDeepLinkCardId.value ?: return
        if (availableCards.isEmpty()) return

        val targetIndex = availableCards.indexOfFirst { it.id == targetId }
        _pendingDeepLinkCardId.value = null
        if (targetIndex >= 0) {
            val targetCard = availableCards[targetIndex]
            _isSettingsOpen.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _focusedCardIndex.value = targetIndex
            _selectedCard.value = targetCard
            _isCvvRevealed.value = false
        }
    }

    fun lockVault() {
        manualLockVault()
    }

    fun openSettings() {
        _isSettingsOpen.value = true
    }

    fun dismissSettings() {
        _isSettingsOpen.value = false
        _settingsUiState.value = SettingsUiState()
    }

    fun updateSettingsUiState(transform: (SettingsUiState) -> SettingsUiState) {
        _settingsUiState.value = transform(_settingsUiState.value)
    }

    fun exportCardsJson(): String {
        return repository.exportCardsToJson(cards.value, emptyList())
    }

    fun exportPassesJson(): String {
        return repository.exportPassesToJson(passes.value)
    }

    suspend fun importVaultJson(jsonString: String): Result<CardRepository.VaultImportSummary> {
        return repository.importVaultFromJson(jsonString)
    }

    suspend fun importCardsJson(jsonString: String): Result<Int> {
        return repository.importCardsFromJson(jsonString)
    }

    fun selectCard(card: CreditCard) {
        _selectedCard.value = card
        _isCvvRevealed.value = false
    }

    fun dismissExpandedView() {
        _selectedCard.value = null
        _isCvvRevealed.value = false
    }

    fun toggleCvvReveal(authenticateRequired: Boolean = true) {
        if (_isCvvRevealed.value) {
            _isCvvRevealed.value = false
        } else {
            // Unmask
            _isCvvRevealed.value = true
        }
    }

    fun revealCvv() {
        _isCvvRevealed.value = true
    }

    fun setFocusedCardIndex(index: Int) {
        _focusedCardIndex.value = index
    }

    fun openAddTypeChooser() {
        _isAddTypeChooserOpen.value = true
    }

    fun dismissAddTypeChooser() {
        _isAddTypeChooserOpen.value = false
    }

    fun chooseAddPaymentCard() {
        _isAddTypeChooserOpen.value = false
        openAddCard()
    }

    fun chooseAddPass() {
        _isAddTypeChooserOpen.value = false
        _passBeingEdited.value = null
        _isAddEditPassOpen.value = true
    }

    fun openEditPass(pass: VaultPass) {
        if (pass.isDemo) return
        _passBeingEdited.value = pass
        _selectedPass.value = null
        _isAddEditPassOpen.value = true
    }

    fun dismissAddEditPass() {
        _isAddEditPassOpen.value = false
        _passBeingEdited.value = null
    }

    fun selectPass(pass: VaultPass) {
        _selectedPass.value = pass
    }

    fun dismissExpandedPass() {
        _selectedPass.value = null
    }

    fun savePass(
        title: String,
        issuer: String,
        category: PassCategory,
        codeValue: String,
        barcodeFormat: PassBarcodeFormat,
        eventDate: String,
        autoDeleteDate: String,
        colorTheme: PassColorTheme,
        isPinned: Boolean
    ) {
        viewModelScope.launch {
            val existing = _passBeingEdited.value
            val passToSave = VaultPass(
                id = existing?.id ?: 0L,
                title = title.trim(),
                issuer = issuer.trim(),
                category = category,
                codeValue = codeValue.trim(),
                barcodeFormat = barcodeFormat,
                eventDate = eventDate.trim(),
                autoDeleteDate = autoDeleteDate.trim(),
                colorTheme = colorTheme,
                isPinned = isPinned,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.savePass(passToSave)
            _isAddEditPassOpen.value = false
            _passBeingEdited.value = null
            _activeBrowseTab.value = VaultBrowseTab.PASSES
        }
    }

    fun togglePinPass(pass: VaultPass) {
        val nextPinned = !pass.isPinned
        viewModelScope.launch {
            repository.setPassPinned(pass.id, nextPinned)
            if (_selectedPass.value?.id == pass.id) {
                _selectedPass.value = _selectedPass.value?.copy(isPinned = nextPinned)
            }
        }
    }

    fun deletePass(pass: VaultPass) {
        viewModelScope.launch {
            repository.deletePass(pass.id)
            if (_selectedPass.value?.id == pass.id) {
                _selectedPass.value = null
            }
        }
    }

    fun copyPassCode(context: Context, pass: VaultPass) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Pass Code",
            content = pass.cleanCode,
            toastMessage = "Pass code copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun openAddCard() {
        _cardBeingEdited.value = null
        _cardFormDraft.value = CardFormDraft()
        _isAddEditScreenOpen.value = true
    }

    fun openEditCard(card: CreditCard) {
        if (card.isDemo) return
        _cardBeingEdited.value = card
        _cardFormDraft.value = CardFormDraft(
            editingCardId = card.id,
            nickname = card.nickname,
            bankName = card.bankName,
            holderName = card.holderName,
            rawCardNumber = card.cleanNumber,
            expiryDate = card.expiryDate,
            cvv = card.cvv,
            colorTheme = card.colorTheme,
            network = card.network,
            cardType = card.cardType,
            isPinned = card.isPinned,
            tag = card.tag,
            billingDay = card.normalizedBillingDay,
            creditLimit = card.normalizedCreditLimit,
            bankId = card.bankId,
            customImagePath = card.customImagePath,
            blurRadius = card.normalizedBlurRadius
        )
        _isAddEditScreenOpen.value = true
    }

    fun updateCardFormDraft(draft: CardFormDraft) {
        _cardFormDraft.value = draft
    }

    fun dismissAddEditScreen() {
        _isAddEditScreenOpen.value = false
        _cardBeingEdited.value = null
        _cardFormDraft.value = null
    }

    fun togglePinCard(card: CreditCard) {
        val newPinnedState = !card.isPinned
        viewModelScope.launch {
            repository.setCardPinned(card.id, newPinnedState)
            if (_selectedCard.value?.id == card.id) {
                _selectedCard.value = _selectedCard.value?.copy(isPinned = newPinnedState)
            }
        }
    }

    fun saveCard(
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
        isPinned: Boolean = false,
        tag: String = "",
        billingDay: Int? = null,
        creditLimit: String = "",
        bankId: String = "",
        customImagePath: String = "",
        blurRadius: Float = 0f
    ) {
        viewModelScope.launch {
            val existing = _cardBeingEdited.value
            if (existing?.isDemo == true) return@launch
            val cleanExpiry = expiryDate.trim()
            if (CardExpiryEvaluator.isExpired(cleanExpiry)) return@launch
            val cardToSave = CreditCard(
                id = existing?.id ?: 0,
                nickname = nickname.trim(),
                bankName = bankName.trim(),
                holderName = holderName.trim().ifEmpty { "CARDHOLDER" },
                rawNumber = cardNumber.filter { it.isDigit() },
                expiryDate = expiryDate.trim(),
                cvv = cvv.trim(),
                colorTheme = colorTheme,
                network = network,
                cardType = cardType,
                isVirtual = isVirtual,
                isDemo = existing?.isDemo ?: false,
                isPinned = isPinned,
                tag = tag.trim(),
                billingDay = billingDay?.takeIf { it in 1..31 },
                creditLimit = creditLimit.trim().take(32),
                bankId = bankId.trim(),
                customImagePath = customImagePath.trim(),
                blurRadius = blurRadius.coerceIn(0f, 24f),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.saveCard(cardToSave)
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null

            // If we were viewing this card, update selected card
            if (_selectedCard.value?.id == cardToSave.id) {
                _selectedCard.value = cardToSave
            }
        }
    }

    fun addCommonName(rawName: String): Boolean {
        val normalized = rawName.trim().replace(Regex("\\s+"), " ").uppercase()
        if (normalized.isEmpty()) return false
        val current = _commonNames.value
        if (current.any { it.equals(normalized, ignoreCase = true) }) {
            return false
        }
        val updated = current + normalized
        _commonNames.value = updated
        repository.saveCommonNames(updated)
        return true
    }

    fun removeCommonName(name: String) {
        val updated = _commonNames.value.filterNot { it.equals(name, ignoreCase = true) }
        _commonNames.value = updated
        repository.saveCommonNames(updated)
    }

    fun deleteCard(card: CreditCard) {
        viewModelScope.launch {
            repository.deleteCard(card.id)
            if (_selectedCard.value?.id == card.id) {
                _selectedCard.value = null
            }
        }
    }

    fun deleteAllCards() {
        viewModelScope.launch {
            repository.deleteAllCards()
            _selectedCard.value = null
            _isCvvRevealed.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _focusedCardIndex.value = 0
        }
    }

    fun copyCardNumber(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Number",
            content = card.cleanNumber,
            toastMessage = "Card number copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun copyCardholder(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Cardholder Name",
            content = card.holderName,
            toastMessage = "Cardholder name copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun copyExpiry(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Expiry",
            content = card.expiryDate,
            toastMessage = "Expiry date copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun copyCvv(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card CVV",
            content = card.cvv,
            toastMessage = "CVV copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun copyExpiryAndCvv(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Expiry & CVV",
            content = "${card.expiryDate} ${card.cvv}",
            toastMessage = "Expiry & CVV copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    fun copyAllCardDetails(context: Context, card: CreditCard) {
        val timeout = _clipboardClearTimeout.value
        val details = formatFullCardDetailsForSharing(card)
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Details",
            content = details,
            toastMessage = "Full card details copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
    }

    companion object {
        fun sortCards(cards: List<CreditCard>, sortByBank: Boolean): List<CreditCard> {
            return sortCards(
                cards = cards,
                mode = if (sortByBank) CardSortMode.BANK else CardSortMode.PINNED_FIRST
            )
        }

        fun sortCards(
            cards: List<CreditCard>,
            mode: CardSortMode,
            now: YearMonthValue = CardExpiryEvaluator.currentYearMonth()
        ): List<CreditCard> {
            return when (mode) {
                CardSortMode.PINNED_FIRST -> {
                    val (pinned, unpinned) = cards.partition { it.isPinned }
                    // Later items draw in FRONT in BrowseScreen's stack and HorizontalWalletBottomStack.
                    unpinned + pinned.reversed()
                }
                CardSortMode.BANK -> {
                    val (pinned, unpinned) = cards.partition { it.isPinned }
                    val bankComparator = compareBy<CreditCard> { card ->
                        (if (card.bankName.isNotBlank()) card.bankName else card.network.displayName).lowercase()
                    }
                    unpinned.sortedWith(bankComparator) + pinned.sortedWith(bankComparator).reversed()
                }
                CardSortMode.EXPIRING_SOON -> {
                    val expiryComparator = compareBy<CreditCard>(
                        { card ->
                            if (card.isDemo) {
                                Int.MAX_VALUE
                            } else {
                                CardExpiryEvaluator.monthsUntilExpiry(card.expiryDate, now) ?: Int.MAX_VALUE
                            }
                        },
                        { card -> (if (card.bankName.isNotBlank()) card.bankName else card.network.displayName).lowercase() },
                        { card -> card.id }
                    )
                    // Reverse ascending urgency so already-expired / soonest-expiring cards sit at lastIndex (front).
                    cards.sortedWith(expiryComparator).reversed()
                }
            }
        }

        fun formatFullCardDetailsForSharing(card: CreditCard): String {
            return """
                *Card number:* ${card.formattedNumber}
                *Card holder name:* ${card.holderName.trim()}
                *Card expiration:* ${card.expiryDate.trim()}
                *CVV:* ${card.cvv.trim()}
            """.trimIndent()
        }
    }

    fun sampleTourCard(): CreditCard = CreditCard(
        id = -1L,
        nickname = "Travel Rewards",
        bankName = "State Bank",
        holderName = CardRepository.DEMO_HOLDER_NAME,
        rawNumber = CardRepository.DEMO_CARD_NUMBER,
        expiryDate = CardRepository.DEMO_EXPIRY_DATE,
        cvv = CardRepository.DEMO_CVV,
        colorTheme = CardColorTheme.PATTERNED,
        network = CardNetwork.RUPAY,
        cardType = CardType.DEBIT,
        isVirtual = false,
        isDemo = true
    )

    fun startTour(fromReplay: Boolean = false) {
        tourStartedFromUnlockedState = !_showWelcomeScreen.value
        tourSnapshotIsSettingsOpen = _isSettingsOpen.value
        inactivityLockJob?.cancel()
        inactivityLockJob = null
        _isTourActive.value = true
        _currentTourStep.value = TourStep.HARDWARE_LOCKED_VAULT
        syncScreenForTourStep(TourStep.HARDWARE_LOCKED_VAULT)
    }

    fun nextTourStep() {
        if (!_isTourActive.value) return
        val current = _currentTourStep.value
        if (current.index >= TourStep.entries.lastIndex) {
            completeTour()
            return
        }
        val next = TourStep.fromIndex(current.index + 1)
        _currentTourStep.value = next
        syncScreenForTourStep(next)
    }

    fun previousTourStep() {
        if (!_isTourActive.value) return
        val current = _currentTourStep.value
        if (current.index <= 0) {
            skipTour()
            return
        }
        val prev = TourStep.fromIndex(current.index - 1)
        _currentTourStep.value = prev
        syncScreenForTourStep(prev)
    }

    fun skipTour() {
        repository.setHasCompletedTour(true)
        _isTourActive.value = false
        val current = _currentTourStep.value
        _currentTourStep.value = TourStep.HARDWARE_LOCKED_VAULT

        if (!tourStartedFromUnlockedState) {
            _showWelcomeScreen.value = true
            _selectedCard.value = null
            _isCvvRevealed.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _isSettingsOpen.value = false
        } else {
            _showWelcomeScreen.value = false
            _selectedCard.value = null
            _isCvvRevealed.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _isSettingsOpen.value =
                if (current == TourStep.SETTINGS_PREVIEW_CONTROLS ||
                    current == TourStep.SETTINGS_HAPTIC_FEEDBACK ||
                    current == TourStep.SETTINGS_BACKUP_AUTOLOCK
                ) {
                    true
                } else {
                    tourSnapshotIsSettingsOpen
                }
            restartInactivityTimer()
        }
        tourSnapshotIsSettingsOpen = false
    }

    fun completeTour() {
        repository.setHasCompletedTour(true)
        _isTourActive.value = false
        _currentTourStep.value = TourStep.HARDWARE_LOCKED_VAULT

        if (!tourStartedFromUnlockedState) {
            _showWelcomeScreen.value = true
            _selectedCard.value = null
            _isCvvRevealed.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _isSettingsOpen.value = false
        } else {
            _showWelcomeScreen.value = false
            _selectedCard.value = null
            _isCvvRevealed.value = false
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null
            _cardFormDraft.value = null
            _isSettingsOpen.value = true
            restartInactivityTimer()
        }
        tourSnapshotIsSettingsOpen = false
    }

    private fun syncScreenForTourStep(step: TourStep) {
        inactivityLockJob?.cancel()
        inactivityLockJob = null

        when (step) {
            TourStep.HARDWARE_LOCKED_VAULT -> {
                _showWelcomeScreen.value = true
                _selectedCard.value = null
                _isCvvRevealed.value = false
                _isAddEditScreenOpen.value = false
                _cardBeingEdited.value = null
                _cardFormDraft.value = null
                _isSettingsOpen.value = false
            }
            TourStep.SWIPE_CARD_STACK,
            TourStep.INSTANT_BANK_SORT,
            TourStep.ADD_NEW_CARD -> {
                _showWelcomeScreen.value = false
                _selectedCard.value = null
                _isCvvRevealed.value = false
                _isAddEditScreenOpen.value = false
                _cardBeingEdited.value = null
                _cardFormDraft.value = null
                _isSettingsOpen.value = false
            }
            TourStep.MASKED_CVV_QUICK_COPY -> {
                _showWelcomeScreen.value = false
                _isAddEditScreenOpen.value = false
                _cardBeingEdited.value = null
                _cardFormDraft.value = null
                _isSettingsOpen.value = false
                val currentCards = cards.value
                val targetCard = currentCards.getOrNull(_focusedCardIndex.value)
                    ?: currentCards.firstOrNull()
                    ?: sampleTourCard()
                _selectedCard.value = targetCard
                _isCvvRevealed.value = false
            }
            TourStep.LIVE_CARD_BUILDER -> {
                _showWelcomeScreen.value = false
                _selectedCard.value = null
                _isCvvRevealed.value = false
                _isSettingsOpen.value = false
                _cardBeingEdited.value = null
                if (_cardFormDraft.value == null) {
                    _cardFormDraft.value = CardFormDraft()
                }
                _isAddEditScreenOpen.value = true
            }
            TourStep.SETTINGS_PREVIEW_CONTROLS,
            TourStep.SETTINGS_HAPTIC_FEEDBACK,
            TourStep.SETTINGS_BACKUP_AUTOLOCK -> {
                _showWelcomeScreen.value = false
                _selectedCard.value = null
                _isCvvRevealed.value = false
                _isAddEditScreenOpen.value = false
                _cardBeingEdited.value = null
                _cardFormDraft.value = null
                _isSettingsOpen.value = true
            }
        }
    }
}
