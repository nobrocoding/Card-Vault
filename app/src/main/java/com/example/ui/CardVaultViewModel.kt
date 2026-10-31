package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CardRepository
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.security.SecureClipboardManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CardVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CardRepository(application)

    private val rawCards: StateFlow<List<CreditCard>> = repository.cards
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isSortedByBank = MutableStateFlow(false)
    val isSortedByBank: StateFlow<Boolean> = _isSortedByBank.asStateFlow()

    // Cards stream sorted by bank name if enabled
    val cards: StateFlow<List<CreditCard>> = combine(rawCards, _isSortedByBank) { list, sortByBank ->
        if (sortByBank) {
            list.sortedBy { card ->
                val key = if (card.bankName.isNotBlank()) card.bankName else card.network.displayName
                key.lowercase()
            }
        } else {
            list
        }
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

    private val _showWelcomeScreen = MutableStateFlow(true)
    val showWelcomeScreen: StateFlow<Boolean> = _showWelcomeScreen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isCvvRevealed = MutableStateFlow(false)
    val isCvvRevealed: StateFlow<Boolean> = _isCvvRevealed.asStateFlow()

    private val _focusedCardIndex = MutableStateFlow(0)
    val focusedCardIndex: StateFlow<Int> = _focusedCardIndex.asStateFlow()

    val clipboardCountdown = SecureClipboardManager.countdownSeconds

    init {
        viewModelScope.launch {
            repository.seedInitialCardsIfEmpty()
        }
    }

    fun toggleSortByBank() {
        _isSortedByBank.value = !_isSortedByBank.value
    }

    fun openWelcomeScreen() {
        _showWelcomeScreen.value = true
    }

    fun dismissWelcomeScreen() {
        _showWelcomeScreen.value = false
    }

    fun lockVault() {
        _showWelcomeScreen.value = true
        _selectedCard.value = null
        _isCvvRevealed.value = false
        _isAddEditScreenOpen.value = false
        _isSettingsOpen.value = false
    }

    fun openSettings() {
        _isSettingsOpen.value = true
    }

    fun dismissSettings() {
        _isSettingsOpen.value = false
    }

    fun exportCardsJson(): String {
        return repository.exportCardsToJson(cards.value)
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

    fun openAddCard() {
        _cardBeingEdited.value = null
        _isAddEditScreenOpen.value = true
    }

    fun openEditCard(card: CreditCard) {
        _cardBeingEdited.value = card
        _isAddEditScreenOpen.value = true
    }

    fun dismissAddEditScreen() {
        _isAddEditScreenOpen.value = false
        _cardBeingEdited.value = null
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
        isVirtual: Boolean
    ) {
        viewModelScope.launch {
            val existing = _cardBeingEdited.value
            val cardToSave = CreditCard(
                id = existing?.id ?: 0,
                nickname = nickname.trim().ifEmpty { "My Card" },
                bankName = bankName.trim(),
                holderName = holderName.trim().ifEmpty { "CARDHOLDER" },
                rawNumber = cardNumber.filter { it.isDigit() },
                expiryDate = expiryDate.trim(),
                cvv = cvv.trim(),
                colorTheme = colorTheme,
                network = network,
                cardType = cardType,
                isVirtual = isVirtual,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.saveCard(cardToSave)
            _isAddEditScreenOpen.value = false
            _cardBeingEdited.value = null

            // If we were viewing this card, update selected card
            if (_selectedCard.value?.id == cardToSave.id) {
                _selectedCard.value = cardToSave
            }
        }
    }

    fun deleteCard(card: CreditCard) {
        viewModelScope.launch {
            repository.deleteCard(card.id)
            if (_selectedCard.value?.id == card.id) {
                _selectedCard.value = null
            }
        }
    }

    fun copyCardNumber(context: Context, card: CreditCard) {
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Number",
            content = card.cleanNumber,
            toastMessage = "Card number copied! (Clears in 45s)"
        )
    }

    fun copyCardholder(context: Context, card: CreditCard) {
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Cardholder Name",
            content = card.holderName,
            toastMessage = "Cardholder name copied! (Clears in 45s)"
        )
    }

    fun copyExpiry(context: Context, card: CreditCard) {
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Expiry",
            content = card.expiryDate,
            toastMessage = "Expiry date copied! (Clears in 45s)"
        )
    }

    fun copyCvv(context: Context, card: CreditCard) {
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card CVV",
            content = card.cvv,
            toastMessage = "CVV copied! (Clears in 45s)"
        )
    }

    fun copyExpiryAndCvv(context: Context, card: CreditCard) {
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Expiry & CVV",
            content = "${card.expiryDate} ${card.cvv}",
            toastMessage = "Expiry & CVV copied! (Clears in 45s)"
        )
    }

    fun copyAllCardDetails(context: Context, card: CreditCard) {
        val details = """
            ${card.network.displayName} - ${card.nickname} (${card.bankName})
            Number: ${card.formattedNumber}
            Holder: ${card.holderName}
            Exp: ${card.expiryDate} | CVV: ${card.cvv}
        """.trimIndent()
        SecureClipboardManager.copyToClipboard(
            context = context,
            label = "Card Details",
            content = details,
            toastMessage = "All card details copied! (Clears in 45s)"
        )
    }
}
