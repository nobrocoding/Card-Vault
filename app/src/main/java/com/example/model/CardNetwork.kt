package com.example.model

enum class CardNetwork(val displayName: String, val shortCode: String) {
    VISA("Visa", "VISA"),
    MASTERCARD("Mastercard", "MC"),
    AMERICAN_EXPRESS("American Express", "AMEX"),
    RUPAY("RuPay", "RUPAY"),
    UNIONPAY("UnionPay", "UNION"),
    JCB("JCB", "JCB"),
    DISCOVER("Discover", "DISC"),
    EFTPOS("eftpos", "EFTPOS"),
    ITMX("ITMX", "ITMX"),
    MIR("Mir", "MIR"),
    TROY("Troy", "TROY"),
    BC_CARD("BC Card", "BC");

    companion object {
        fun detectOrNull(cardNumber: String): CardNetwork? {
            val clean = cardNumber.filter { it.isDigit() }
            if (clean.isEmpty()) return null

            val prefix3 = if (clean.length >= 3) clean.substring(0, 3).toIntOrNull() else null
            val prefix4 = if (clean.length >= 4) clean.substring(0, 4).toIntOrNull() else null

            return when {
                // Mir (2200–2204) — checked before Mastercard 2221–2720
                prefix4 != null && prefix4 in 2200..2204 -> MIR

                // Visa
                clean.startsWith("4") -> VISA

                // Mastercard (51–55, 2221–2720)
                clean.startsWith("51") || clean.startsWith("52") ||
                    clean.startsWith("53") || clean.startsWith("54") ||
                    clean.startsWith("55") ||
                    (prefix4 != null && prefix4 in 2221..2720) -> MASTERCARD

                // American Express (34, 37)
                clean.startsWith("34") || clean.startsWith("37") -> AMERICAN_EXPRESS

                // RuPay (60, 6521, 6522, 508, 81, 82, 353, 356)
                clean.startsWith("60") || clean.startsWith("6521") ||
                    clean.startsWith("6522") || clean.startsWith("508") ||
                    clean.startsWith("81") || clean.startsWith("82") ||
                    clean.startsWith("353") || clean.startsWith("356") -> RUPAY

                // JCB (3528–3589)
                prefix4 != null && prefix4 in 3528..3589 -> JCB

                // UnionPay (62)
                clean.startsWith("62") -> UNIONPAY

                // Discover (644–649, 65 excluding RuPay 6521/6522)
                (prefix3 != null && prefix3 in 644..649) || clean.startsWith("65") -> DISCOVER

                // Troy (9792)
                clean.startsWith("9792") -> TROY

                // ITMX (Thailand national domestic prefix 9764)
                clean.startsWith("9764") -> ITMX

                // BC Card (South Korea domestic prefix 94)
                clean.startsWith("94") -> BC_CARD

                // eftpos (Australia domestic BIN prefixes)
                clean.startsWith("5019") || clean.startsWith("5893") ||
                    clean.startsWith("639") -> EFTPOS

                else -> null
            }
        }

        fun detect(cardNumber: String): CardNetwork {
            return detectOrNull(cardNumber) ?: VISA
        }

        fun fromName(name: String?): CardNetwork {
            if (name.isNullOrBlank()) return VISA
            val normalized = name.trim()
            val compact = normalized.lowercase().replace("_", "").replace("-", "").replace(" ", "")
            if (compact == "eftops" || compact == "eftpos") return EFTPOS
            if (compact == "bccard" || compact == "bc") return BC_CARD
            if (compact == "unionpay" || compact == "chinaunionpay") return UNIONPAY

            return entries.firstOrNull {
                it.name.equals(normalized, ignoreCase = true) ||
                    it.displayName.equals(normalized, ignoreCase = true) ||
                    it.shortCode.equals(normalized, ignoreCase = true)
            } ?: VISA
        }
    }
}
