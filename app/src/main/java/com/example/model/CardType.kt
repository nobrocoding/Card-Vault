package com.example.model

enum class CardType(val displayName: String, val badgeLabel: String) {
    CREDIT("Credit Card", "CREDIT"),
    DEBIT("Debit Card", "DEBIT");

    companion object {
        fun fromName(name: String?): CardType {
            return entries.firstOrNull {
                it.name.equals(name, ignoreCase = true) ||
                it.displayName.equals(name, ignoreCase = true) ||
                it.badgeLabel.equals(name, ignoreCase = true)
            } ?: CREDIT
        }
    }
}
