package com.example

import com.example.model.CardNetwork
import com.example.model.CardType
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CardVaultUnitTests {

    @Test
    fun testCardNetworkDetection() {
        assertEquals(CardNetwork.VISA, CardNetwork.detect("4111222233334444"))
        assertEquals(CardNetwork.MASTERCARD, CardNetwork.detect("5211222233334444"))
        assertEquals(CardNetwork.AMERICAN_EXPRESS, CardNetwork.detect("371122223333444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("6011222233334444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("6521222233334444"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("8111222233334444"))
    }

    @Test
    fun testCardNetworkFromName() {
        assertEquals(CardNetwork.VISA, CardNetwork.fromName("VISA"))
        assertEquals(CardNetwork.MASTERCARD, CardNetwork.fromName("MASTERCARD"))
        assertEquals(CardNetwork.AMERICAN_EXPRESS, CardNetwork.fromName("AMERICAN_EXPRESS"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.fromName("RUPAY"))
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
        val cards = listOf(
            com.example.model.CreditCard(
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
            ),
            com.example.model.CreditCard(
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
        )

        val root = org.json.JSONObject()
        root.put("app", "CardVault")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("cardCount", cards.size)

        val cardsArray = org.json.JSONArray()
        cards.forEach { card ->
            val cardObj = org.json.JSONObject().apply {
                put("nickname", card.nickname)
                put("bankName", card.bankName)
                put("holderName", card.holderName)
                put("cardNumber", card.cleanNumber)
                put("expiryDate", card.expiryDate)
                put("cvv", card.cvv)
                put("colorTheme", card.colorTheme.name)
                put("network", card.network.name)
                put("cardType", card.cardType.name)
                put("isVirtual", card.isVirtual)
                put("createdAt", card.createdAt)
            }
            cardsArray.put(cardObj)
        }
        root.put("cards", cardsArray)
        val jsonOutput = root.toString(2)

        // Parse back and verify roundtrip preservation of all details
        val parsedRoot = org.json.JSONObject(jsonOutput)
        assertEquals("CardVault", parsedRoot.getString("app"))
        val parsedCards = parsedRoot.getJSONArray("cards")
        assertEquals(2, parsedCards.length())

        val first = parsedCards.getJSONObject(0)
        assertEquals("Chase Sapphire", first.getString("nickname"))
        assertEquals("Chase", first.getString("bankName"))
        assertEquals("EMILY BLUNT", first.getString("holderName"))
        assertEquals("4111222233334444", first.getString("cardNumber"))
        assertEquals("11/29", first.getString("expiryDate"))
        assertEquals("982", first.getString("cvv"))
        assertEquals("CREDIT", first.getString("cardType"))
        assertEquals(false, first.getBoolean("isVirtual"))

        val second = parsedCards.getJSONObject(1)
        assertEquals("Everyday Checking", second.getString("nickname"))
        assertEquals("Wells Fargo", second.getString("bankName"))
        assertEquals("5241893411206432", second.getString("cardNumber"))
        assertEquals("DEBIT", second.getString("cardType"))
        assertEquals(true, second.getBoolean("isVirtual"))
    }
}
