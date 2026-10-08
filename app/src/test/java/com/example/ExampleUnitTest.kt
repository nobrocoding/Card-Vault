package com.example

import androidx.compose.ui.text.AnnotatedString
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CreditCard
import com.example.ui.screens.CreditCardVisualTransformation
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testCardNetworkDetection() {
        assertEquals(CardNetwork.VISA, CardNetwork.detect("4111222233335621"))
        assertEquals(CardNetwork.MASTERCARD, CardNetwork.detect("5241893411206432"))
        assertEquals(CardNetwork.AMERICAN_EXPRESS, CardNetwork.detect("341234567890123"))
        assertEquals(CardNetwork.RUPAY, CardNetwork.detect("607182390145678"))
    }

    @Test
    fun testCreditCardFormattingAndBank() {
        val card = CreditCard(
            id = 1,
            nickname = "Personal",
            bankName = "Chase",
            rawNumber = "4111222233335621",
            expiryDate = "12/28",
            cvv = "842",
            colorTheme = CardColorTheme.BLUE,
            network = CardNetwork.VISA,
            isVirtual = true
        )

        assertEquals("5621", card.last4)
        assertEquals("Chase", card.bankName)
        assertEquals("4111 2222 3333 5621", card.formattedNumber)
        assertEquals("•••• •••• •••• 5621", card.maskedFullNumber)
        assertEquals("Visa *5621", card.displayTag)
        assertEquals("Chase", card.displayBankOrNetwork)
    }

    @Test
    fun testBankSortingLogic() {
        val cardA = CreditCard(id = 1, nickname = "A", bankName = "State Bank", rawNumber = "4111", expiryDate = "12/25", cvv = "123")
        val cardB = CreditCard(id = 2, nickname = "B", bankName = "Barclays", rawNumber = "4222", expiryDate = "12/26", cvv = "234")
        val cardC = CreditCard(id = 3, nickname = "C", bankName = "HDFC Bank", rawNumber = "4333", expiryDate = "12/27", cvv = "345")

        val sorted = listOf(cardA, cardB, cardC).sortedBy { it.bankName.lowercase() }
        assertEquals("Barclays", sorted[0].bankName)
        assertEquals("HDFC Bank", sorted[1].bankName)
        assertEquals("State Bank", sorted[2].bankName)
    }

    @Test
    fun testVisualTransformationSpacing() {
        val transformer = CreditCardVisualTransformation()
        val transformed = transformer.filter(AnnotatedString("4111222233335621"))
        assertEquals("4111 2222 3333 5621", transformed.text.text)
    }

    @Test
    fun testColorThemeFromEnum() {
        assertEquals(CardColorTheme.BLUE, CardColorTheme.fromName("BLUE"))
        assertEquals(CardColorTheme.ORANGE, CardColorTheme.fromName("orange"))
        assertEquals(CardColorTheme.DARK_SLATE, CardColorTheme.fromName("DARK_SLATE"))
        assertEquals(CardColorTheme.PATTERNED, CardColorTheme.fromName("PATTERNED"))
    }
}
