package com.example.model

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Controls which visual elements are displayed on credit/debit/virtual cards
 * across the home stack, expanded modal, and live add/edit preview.
 */
data class CardVisibilityConfig(
    val showNetworkLogo: Boolean = true,
    val showBankLogo: Boolean = true,
    val showContactless: Boolean = true,
    val showCardType: Boolean = true,
    val showNickname: Boolean = true,
    val showCardNumber: Boolean = true,
    val showHolderName: Boolean = true,
    val showExpiryDate: Boolean = true
)

val LocalCardVisibilityConfig = staticCompositionLocalOf { CardVisibilityConfig() }
