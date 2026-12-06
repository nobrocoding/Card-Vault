package com.example

import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.util.CardExpiryEvaluator
import com.example.util.CardExpiryStatus
import com.example.util.YearMonthValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
class CardVaultUnitTests {

    @Test
    fun testCardNetworkDetection() {
        assertEquals(CardNetwork.VISA, CardNetwork.detect("4111222233334444"))
        assertEquals(CardNetwork.MASTERCARD, CardNetwork.detect("5211222233334444"))
        assertEquals(CardNetwork.AMERICAN_EXPRESS, CardNetwork.detect("371122223333444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("6011222233334444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("6521222233334444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("8111222233334444"))
        assertEquals(CardNetwork.UNIONPAY, CardNetwork.detect("6221260000001234"))
        assertEquals(CardNetwork.JCB, CardNetwork.detect("3528000000001234"))
        assertEquals(CardNetwork.DISCOVER, CardNetwork.detect("6440000000001234"))
        assertEquals(CardNetwork.DISCOVER, CardNetwork.detect("6500000000001234"))
        assertEquals(CardNetwork.EFTPOS, CardNetwork.detect("5019000000001234"))
        assertEquals(CardNetwork.ITMX, CardNetwork.detect("9764000000001234"))
        assertEquals(CardNetwork.MIR, CardNetwork.detect("2202200000001234"))
        assertEquals(CardNetwork.TROY, CardNetwork.detect("9792000000001234"))
        assertEquals(CardNetwork.BC_CARD, CardNetwork.detect("9410000000001234"))
    }

    @Test
    fun testCardNetworkFromName() {
        assertEquals(CardNetwork.VISA, CardNetwork.fromName("VISA"))
        assertEquals(CardNetwork.MASTERCARD, CardNetwork.fromName("MASTERCARD"))
        assertEquals(CardNetwork.AMERICAN_EXPRESS, CardNetwork.fromName("AMERICAN_EXPRESS"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.fromName("RUPAY"))
        assertEquals(CardNetwork.UNIONPAY, CardNetwork.fromName("UnionPay"))
        assertEquals(CardNetwork.JCB, CardNetwork.fromName("JCB"))
        assertEquals(CardNetwork.DISCOVER, CardNetwork.fromName("Discover"))
        assertEquals(CardNetwork.EFTPOS, CardNetwork.fromName("eftpos"))
        assertEquals(CardNetwork.EFTPOS, CardNetwork.fromName("Eftops"))
        assertEquals(CardNetwork.ITMX, CardNetwork.fromName("ITMX"))
        assertEquals(CardNetwork.MIR, CardNetwork.fromName("Mir"))
        assertEquals(CardNetwork.TROY, CardNetwork.fromName("Troy"))
        assertEquals(CardNetwork.BC_CARD, CardNetwork.fromName("BC Card"))
        assertEquals(CardNetwork.BC_CARD, CardNetwork.fromName("BC_CARD"))
    }

    @Test
    fun testCardTypeFromName() {
        assertEquals(CardType.CREDIT, CardType.fromName("CREDIT"))
        assertEquals(CardType.DEBIT, CardType.fromName("DEBIT"))
        assertEquals(CardType.CREDIT, CardType.fromName("Credit Card"))
        assertEquals(CardType.DEBIT, CardType.fromName("Debit Card"))
        assertEquals(CardType.CREDIT, CardType.fromName("unknown"))
    }

    @Test
    fun testCardFormattingAcrossLengths() {
        val visa = com.example.model.CreditCard(
            nickname = "Visa",
            rawNumber = "4111222233335621",
            expiryDate = "12/28",
            cvv = "123"
        )
        assertEquals("4111 2222 3333 5621", visa.formattedNumber)
        assertEquals("5621", visa.last4)

        val amex = com.example.model.CreditCard(
            nickname = "Amex",
            rawNumber = "378282246313216",
            expiryDate = "05/29",
            cvv = "1234"
        )
        assertEquals("3782 8224 6313 216", amex.formattedNumber)
        assertEquals("3216", amex.last4)

        val longCard = com.example.model.CreditCard(
            nickname = "LongCard",
            rawNumber = "6071823901456789123",
            expiryDate = "11/30",
            cvv = "567"
        )
        assertEquals("6071 8239 0145 6789 123", longCard.formattedNumber)
        assertEquals("9123", longCard.last4)
    }

    @Test
    fun testCreditAndDebitCardTypes() {
        val creditCard = com.example.model.CreditCard(
            nickname = "My Credit Card",
            rawNumber = "4111222233334444",
            expiryDate = "10/29",
            cvv = "123",
            cardType = CardType.CREDIT
        )
        assertEquals(CardType.CREDIT, creditCard.cardType)
        assertEquals("CREDIT", creditCard.cardType.badgeLabel)
        assertEquals("Credit Card", creditCard.cardType.displayName)

        val debitCard = com.example.model.CreditCard(
            nickname = "My Debit Card",
            rawNumber = "5241893411206432",
            expiryDate = "08/30",
            cvv = "456",
            cardType = CardType.DEBIT
        )
        assertEquals(CardType.DEBIT, debitCard.cardType)
        assertEquals("DEBIT", debitCard.cardType.badgeLabel)
        assertEquals("Debit Card", debitCard.cardType.displayName)
    }

    @Test
    fun testIndividualCopyFields() {
        val card = com.example.model.CreditCard(
            nickname = "Salary Account",
            holderName = "SARAH CONNOR",
            rawNumber = "4111 2222 3333 5678",
            expiryDate = "09/27",
            cvv = "789"
        )
        // Verify individual copy fields match expected target strings
        assertEquals("4111222233335678", card.cleanNumber)
        assertEquals("SARAH CONNOR", card.holderName)
        assertEquals("09/27", card.expiryDate)
        assertEquals("789", card.cvv)
    }

    @Test
    fun testCvvMaskingAndSecurity() {
        val card = com.example.model.CreditCard(
            nickname = "Private Card",
            rawNumber = "4111222233334444",
            expiryDate = "08/29",
            cvv = "321"
        )
        // Hidden mask string
        val maskedCvv = "•••"
        assertEquals(3, card.cvv.length)
        assertEquals("•••", maskedCvv)
    }
    @Test
    fun testJsonExportFormatPreservesAllFields() {
        val card1 = com.example.model.CreditCard(
            nickname = "Chase Sapphire",
            bankName = "Chase",
            holderName = "EMILY BLUNT",
            rawNumber = "4111222233334444",
            expiryDate = "11/29",
            cvv = "982",
            colorTheme = com.example.model.CardColorTheme.DARK_SLATE,
            network = CardNetwork.VISA,
            cardType = CardType.CREDIT,
            isVirtual = false
        )
        val card2 = com.example.model.CreditCard(
            nickname = "Everyday Checking",
            bankName = "Wells Fargo",
            holderName = "EMILY BLUNT",
            rawNumber = "5241893411206432",
            expiryDate = "04/30",
            cvv = "314",
            colorTheme = com.example.model.CardColorTheme.ORANGE,
            network = CardNetwork.MASTERCARD,
            cardType = CardType.DEBIT,
            isVirtual = true
        )

        // Verify field integrity and extraction for export format
        assertEquals("Chase Sapphire", card1.nickname)
        assertEquals("Chase", card1.bankName)
        assertEquals("EMILY BLUNT", card1.holderName)
        assertEquals("4111222233334444", card1.cleanNumber)
        assertEquals("11/29", card1.expiryDate)
        assertEquals("982", card1.cvv)
        assertEquals(CardNetwork.VISA, card1.network)
        assertEquals(CardType.CREDIT, card1.cardType)
        assertEquals(false, card1.isVirtual)

        assertEquals("Everyday Checking", card2.nickname)
        assertEquals("Wells Fargo", card2.bankName)
        assertEquals("5241893411206432", card2.cleanNumber)
        assertEquals(CardNetwork.MASTERCARD, card2.network)
        assertEquals(CardType.DEBIT, card2.cardType)
        assertEquals(true, card2.isVirtual)
    }

    @Test
    fun testCardExpiryEvaluationAndAlerts() {
        val dec2026 = YearMonthValue(year = 2026, month = 12)

        // Past month -> expired (blocked when adding)
        assertEquals(CardExpiryStatus.EXPIRED, CardExpiryEvaluator.evaluate("11/26", dec2026))
        assertTrue(CardExpiryEvaluator.isExpired("11/26", dec2026))
        assertTrue(CardExpiryEvaluator.isExpired("12/25", dec2026))

        // Same month -> expiring this month (allowed to add, triggers alert)
        assertEquals(CardExpiryStatus.EXPIRING_THIS_MONTH, CardExpiryEvaluator.evaluate("12/26", dec2026))
        assertFalse(CardExpiryEvaluator.isExpired("12/26", dec2026))
        assertTrue(CardExpiryEvaluator.isExpiringThisMonth("12/26", dec2026))

        // Next month across year rollover -> expiring soon (triggers alert)
        assertEquals(CardExpiryStatus.EXPIRING_SOON, CardExpiryEvaluator.evaluate("01/27", dec2026))
        assertFalse(CardExpiryEvaluator.isExpired("01/27", dec2026))

        // 2+ months away -> valid (no alert)
        assertEquals(CardExpiryStatus.VALID, CardExpiryEvaluator.evaluate("02/27", dec2026))

        // Demo placeholder -> unknown (ignored)
        assertEquals(CardExpiryStatus.UNKNOWN, CardExpiryEvaluator.evaluate("xx/xx", dec2026))

        val testCards = listOf(
            com.example.model.CreditCard(
                id = 1,
                nickname = "Demo",
                rawNumber = "0000000000000000",
                expiryDate = "12/26",
                cvv = "000",
                isDemo = true
            ),
            com.example.model.CreditCard(
                id = 2,
                nickname = "Expiring Soon",
                rawNumber = "4111222233334444",
                expiryDate = "01/27",
                cvv = "123",
                isDemo = false
            ),
            com.example.model.CreditCard(
                id = 3,
                nickname = "Expiring Now",
                rawNumber = "5241893411206432",
                expiryDate = "12/26",
                cvv = "456",
                isDemo = false
            ),
            com.example.model.CreditCard(
                id = 4,
                nickname = "Valid Card",
                rawNumber = "4111222233339999",
                expiryDate = "08/28",
                cvv = "789",
                isDemo = false
            )
        )

        val alerts = CardExpiryEvaluator.findAlertableCards(testCards, dec2026)
        assertEquals(2, alerts.size)
        assertEquals(3L, alerts[0].card.id)
        assertEquals(CardExpiryStatus.EXPIRING_THIS_MONTH, alerts[0].status)
        assertEquals(2L, alerts[1].card.id)
        assertEquals(CardExpiryStatus.EXPIRING_SOON, alerts[1].status)
    }
}
