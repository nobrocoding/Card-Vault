package com.example.model

data class CreditCard(
    val id: Long = 0,
    val nickname: String,
    val bankName: String = "",
    val holderName: String = "ALEX JOHNSON",
    val rawNumber: String,
    val expiryDate: String,
    val cvv: String,
    val colorTheme: CardColorTheme = CardColorTheme.BLUE,
    val network: CardNetwork = CardNetwork.detect(rawNumber),
    val cardType: CardType = CardType.CREDIT,
    val isVirtual: Boolean = false,
    val isDemo: Boolean = false,
    val isPinned: Boolean = false,
    val tag: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val cleanNumber: String
        get() = rawNumber.filter { it.isDigit() }

    val last4: String
        get() = if (cleanNumber.length >= 4) cleanNumber.takeLast(4) else cleanNumber.ifEmpty { "0000" }

    val formattedNumber: String
        get() {
            val digits = cleanNumber
            return digits.chunked(4).joinToString(" ")
        }

    val maskedFullNumber: String
        get() {
            val l4 = last4
            return "•••• •••• •••• $l4"
        }

    val displayTag: String
        get() = "${network.displayName} *$last4"

    val normalizedTag: String
        get() = tag.trim()

    val displayBankOrNetwork: String
        get() = if (bankName.isNotBlank()) bankName else network.displayName

    val displayCardType: String
        get() = cardType.badgeLabel

    companion object {
        val PRESET_TAGS: List<String> = listOf(
            "Personal",
            "Business",
            "Travel",
            "Shopping",
            "Subscriptions"
        )
    }
}
