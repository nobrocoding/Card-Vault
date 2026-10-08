package com.example.model

enum class CardNetwork(val displayName: String, val shortCode: String) {
    VISA("Visa", "VISA"),
    MASTERCARD("Mastercard", "MC"),
    AMERICAN_EXPRESS("American Express", "AMEX"),
    RUPAY("RuPay", "RUPAY");

    companion object {
        fun detect(cardNumber: String): CardNetwork {
            val clean = cardNumber.replace(" ", "").replace("-", "")
            return when {
                clean.startsWith("4") -> VISA
                clean.startsWith("51") || clean.startsWith("52") ||
                        clean.startsWith("53") || clean.startsWith("54") ||
                        clean.startsWith("55") || (clean.length >= 4 && clean.substring(0, 4).toIntOrNull() in 2221..2720) -> MASTERCARD
                clean.startsWith("34") || clean.startsWith("37") -> AMERICAN_EXPRESS
                clean.startsWith("60") || clean.startsWith("6521") ||
                        clean.startsWith("6522") || clean.startsWith("508") ||
                        clean.startsWith("81") || clean.startsWith("82") ||
                        clean.startsWith("353") || clean.startsWith("356") -> RUPAY
                else -> VISA
            }
        }

        fun fromName(name: String?): CardNetwork {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.displayName.equals(name, ignoreCase = true) } ?: VISA
        }
    }
}
