package com.example.util

import com.example.model.CreditCard
import java.util.Calendar

data class YearMonthValue(
    val year: Int,
    val month: Int
) : Comparable<YearMonthValue> {
    override fun compareTo(other: YearMonthValue): Int {
        return when {
            year != other.year -> year.compareTo(other.year)
            else -> month.compareTo(other.month)
        }
    }

    fun monthsUntil(target: YearMonthValue): Int {
        return (target.year - year) * 12 + (target.month - month)
    }

    fun formatMmYy(): String {
        val mm = month.toString().padStart(2, '0')
        val yy = (year % 100).toString().padStart(2, '0')
        return "$mm/$yy"
    }
}

enum class CardExpiryStatus {
    EXPIRED,
    EXPIRING_THIS_MONTH,
    EXPIRING_SOON,
    VALID,
    UNKNOWN
}

data class CardExpiryAlert(
    val card: CreditCard,
    val status: CardExpiryStatus,
    val monthsUntilExpiry: Int
)

object CardExpiryEvaluator {

    /**
     * Fetches the current device calendar year and month (1..12).
     * Works offline across all Android API levels (API 24+).
     */
    fun currentYearMonth(): YearMonthValue {
        val cal = Calendar.getInstance()
        return YearMonthValue(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1
        )
    }

    /**
     * Parses MM/YY or MM/YYYY expiry strings into a [YearMonthValue].
     * Returns null for placeholders like "xx/xx" or malformed dates.
     */
    fun parseExpiry(expiryDate: String): YearMonthValue? {
        val trimmed = expiryDate.trim()
        val parts = trimmed.split("/")
        if (parts.size != 2) return null

        val month = parts[0].trim().toIntOrNull() ?: return null
        if (month !in 1..12) return null

        val yearRaw = parts[1].trim()
        if (yearRaw.length != 2 && yearRaw.length != 4) return null
        val parsedYear = yearRaw.toIntOrNull() ?: return null
        val fullYear = if (yearRaw.length == 2) 2000 + parsedYear else parsedYear

        return YearMonthValue(year = fullYear, month = month)
    }

    fun monthsUntilExpiry(
        expiryDate: String,
        now: YearMonthValue = currentYearMonth()
    ): Int? {
        val expiry = parseExpiry(expiryDate) ?: return null
        return now.monthsUntil(expiry)
    }

    /**
     * Evaluates card expiry relative to [now]:
     * - Strictly before current month (< 0 months): EXPIRED (cannot be added)
     * - Same month as current month (== 0 months): EXPIRING_THIS_MONTH (can be added; triggers popup)
     * - Next month (== 1 month): EXPIRING_SOON (triggers popup)
     * - 2+ months ahead (> 1 month): VALID
     */
    fun evaluate(
        expiryDate: String,
        now: YearMonthValue = currentYearMonth()
    ): CardExpiryStatus {
        val diff = monthsUntilExpiry(expiryDate, now) ?: return CardExpiryStatus.UNKNOWN
        return when {
            diff < 0 -> CardExpiryStatus.EXPIRED
            diff == 0 -> CardExpiryStatus.EXPIRING_THIS_MONTH
            diff == 1 -> CardExpiryStatus.EXPIRING_SOON
            else -> CardExpiryStatus.VALID
        }
    }

    fun isExpired(
        expiryDate: String,
        now: YearMonthValue = currentYearMonth()
    ): Boolean = evaluate(expiryDate, now) == CardExpiryStatus.EXPIRED

    fun isExpiringThisMonth(
        expiryDate: String,
        now: YearMonthValue = currentYearMonth()
    ): Boolean = evaluate(expiryDate, now) == CardExpiryStatus.EXPIRING_THIS_MONTH

    fun findAlertableCards(
        cards: List<CreditCard>,
        now: YearMonthValue = currentYearMonth()
    ): List<CardExpiryAlert> {
        return cards.mapNotNull { card ->
            if (card.isDemo) return@mapNotNull null
            val diff = monthsUntilExpiry(card.expiryDate, now) ?: return@mapNotNull null
            val status = when {
                diff < 0 -> CardExpiryStatus.EXPIRED
                diff == 0 -> CardExpiryStatus.EXPIRING_THIS_MONTH
                diff == 1 -> CardExpiryStatus.EXPIRING_SOON
                else -> return@mapNotNull null
            }
            CardExpiryAlert(card = card, status = status, monthsUntilExpiry = diff)
        }.sortedBy { it.monthsUntilExpiry }
    }

    fun alertKey(alert: CardExpiryAlert): String {
        return "${alert.card.id}|${alert.card.expiryDate}|${alert.status.name}"
    }
}
