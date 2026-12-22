package com.example.widget

import androidx.compose.ui.graphics.toArgb
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CreditCard

/**
 * Security-safe display state for the CardVault Home Screen widget.
 * Never holds or exposes the full card number, expiry date, holder name, or CVV.
 */
data class WidgetDisplayState(
    val cardId: Long?,
    val isPinned: Boolean,
    val isFallbackUnpinned: Boolean,
    val pillLabel: String,
    val bankName: String = "",
    val cardTypeLabel: String = "",
    val tagLabel: String = "",
    val maskedLast4: String,
    val maskedFullGroups: String = maskedLast4,
    val network: CardNetwork? = null,
    val networkLabel: String,
    val colorTheme: CardColorTheme? = null,
    val backgroundColorArgb: Int,
    val foregroundColorArgb: Int,
    val secondaryColorArgb: Int,
    val pinIconColorArgb: Int
)

object CardVaultWidgetResolver {
    const val NEOBRUTALIST_PAPER_ARGB: Int = 0xFFF5F5F3.toInt()
    const val NEOBRUTALIST_INK_ARGB: Int = 0xFF111111.toInt()
    const val NEOBRUTALIST_MUTED_ARGB: Int = 0xFF555555.toInt()
    const val NEOBRUTALIST_ACCENT_ORANGE_ARGB: Int = 0xFFFF5A2B.toInt()
    const val NEOBRUTALIST_MUTED_PIN_ARGB: Int = 0xFF6B6B6B.toInt()

    const val EMPTY_PILL_LABEL: String = "No Pinned Card"
    const val EMPTY_SUBTITLE: String = "Tap to pin a card"
    const val EMPTY_NETWORK_LABEL: String = "CARDVAULT"

    fun resolve(cards: List<CreditCard>, selectedCardId: Long? = null): WidgetDisplayState {
        // 0. If the user explicitly picked a card for this widget instance, display it
        if (selectedCardId != null && selectedCardId > 0L) {
            val chosenCard = cards.firstOrNull { it.id == selectedCardId }
            if (chosenCard != null) {
                return buildThemedState(card = chosenCard, isPinned = chosenCard.isPinned)
            }
        }

        // 1. Prefer top pinned non-demo card (or any pinned card if user explicitly pinned one)
        val pinnedCard = cards.firstOrNull { it.isPinned && !it.isDemo }
            ?: cards.firstOrNull { it.isPinned }

        if (pinnedCard != null) {
            return buildThemedState(card = pinnedCard, isPinned = true)
        }

        // 2. Fallback to the first non-demo card with a prompt to pin a card
        val fallbackCard = cards.firstOrNull { !it.isDemo }
        if (fallbackCard != null) {
            return WidgetDisplayState(
                cardId = fallbackCard.id,
                isPinned = false,
                isFallbackUnpinned = true,
                pillLabel = resolveNicknameLabel(fallbackCard),
                bankName = fallbackCard.bankName.trim().uppercase(),
                cardTypeLabel = fallbackCard.cardType.badgeLabel,
                tagLabel = fallbackCard.normalizedTag,
                maskedLast4 = formatMaskedLast4(fallbackCard.last4),
                maskedFullGroups = formatMaskedFullGroups(fallbackCard.last4),
                network = fallbackCard.network,
                networkLabel = formatNetworkLabel(fallbackCard.network),
                colorTheme = null,
                backgroundColorArgb = NEOBRUTALIST_PAPER_ARGB,
                foregroundColorArgb = NEOBRUTALIST_INK_ARGB,
                secondaryColorArgb = NEOBRUTALIST_MUTED_ARGB,
                pinIconColorArgb = NEOBRUTALIST_MUTED_PIN_ARGB
            )
        }

        // 3. Empty state when no pinned or real cards exist yet
        return WidgetDisplayState(
            cardId = null,
            isPinned = false,
            isFallbackUnpinned = false,
            pillLabel = EMPTY_PILL_LABEL,
            bankName = "",
            cardTypeLabel = "",
            tagLabel = "",
            maskedLast4 = EMPTY_SUBTITLE,
            maskedFullGroups = EMPTY_SUBTITLE,
            network = null,
            networkLabel = EMPTY_NETWORK_LABEL,
            colorTheme = null,
            backgroundColorArgb = NEOBRUTALIST_PAPER_ARGB,
            foregroundColorArgb = NEOBRUTALIST_INK_ARGB,
            secondaryColorArgb = NEOBRUTALIST_MUTED_ARGB,
            pinIconColorArgb = NEOBRUTALIST_MUTED_PIN_ARGB
        )
    }

    fun formatMaskedLast4(last4: String): String {
        val digits = last4.filter { it.isDigit() }.takeLast(4).ifEmpty { "0000" }
        return "•••• $digits"
    }

    fun formatMaskedFullGroups(last4: String): String {
        val digits = last4.filter { it.isDigit() }.takeLast(4).ifEmpty { "0000" }
        return "••••  ••••  ••••  $digits"
    }

    private fun buildThemedState(card: CreditCard, isPinned: Boolean): WidgetDisplayState {
        val fgArgb = card.colorTheme.textColor.toArgb()
        val secondaryArgb = applyAlpha(fgArgb, alpha = 0.78f)
        return WidgetDisplayState(
            cardId = card.id,
            isPinned = isPinned,
            isFallbackUnpinned = false,
            pillLabel = resolveNicknameLabel(card),
            bankName = card.bankName.trim().uppercase(),
            cardTypeLabel = card.cardType.badgeLabel,
            tagLabel = card.normalizedTag,
            maskedLast4 = formatMaskedLast4(card.last4),
            maskedFullGroups = formatMaskedFullGroups(card.last4),
            network = card.network,
            networkLabel = formatNetworkLabel(card.network),
            colorTheme = card.colorTheme,
            backgroundColorArgb = card.colorTheme.primaryColor.toArgb(),
            foregroundColorArgb = fgArgb,
            secondaryColorArgb = secondaryArgb,
            pinIconColorArgb = if (isPinned) NEOBRUTALIST_ACCENT_ORANGE_ARGB else NEOBRUTALIST_MUTED_PIN_ARGB
        )
    }

    private fun resolveNicknameLabel(card: CreditCard): String {
        return card.nickname.trim().ifEmpty { card.displayBankOrNetwork }
    }

    private fun formatNetworkLabel(network: CardNetwork): String {
        return if (network == CardNetwork.AMERICAN_EXPRESS) {
            network.shortCode
        } else {
            network.displayName.uppercase()
        }
    }

    private fun applyAlpha(argb: Int, alpha: Float): Int {
        val clamped = (alpha.coerceIn(0f, 1f) * 255f).toInt()
        return (clamped shl 24) or (argb and 0x00FFFFFF)
    }
}
