package com.example

import androidx.compose.ui.text.AnnotatedString
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CreditCard
import com.example.ui.screens.CreditCardVisualTransformation
import com.example.ui.screens.ExpiryDateVisualTransformation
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
    fun testExpiryDateVisualTransformationAndOffsetMapping() {
        val transformer = ExpiryDateVisualTransformation()

        val empty = transformer.filter(AnnotatedString(""))
        assertEquals("", empty.text.text)
        assertEquals(0, empty.offsetMapping.originalToTransformed(0))
        assertEquals(0, empty.offsetMapping.transformedToOriginal(0))

        val twoDigits = transformer.filter(AnnotatedString("12"))
        assertEquals("12", twoDigits.text.text)
        assertEquals(2, twoDigits.offsetMapping.originalToTransformed(2))
        assertEquals(2, twoDigits.offsetMapping.transformedToOriginal(2))

        val threeDigits = transformer.filter(AnnotatedString("128"))
        assertEquals("12/8", threeDigits.text.text)
        assertEquals(2, threeDigits.offsetMapping.originalToTransformed(2))
        assertEquals(4, threeDigits.offsetMapping.originalToTransformed(3))
        assertEquals(2, threeDigits.offsetMapping.transformedToOriginal(2))
        assertEquals(2, threeDigits.offsetMapping.transformedToOriginal(3))
        assertEquals(3, threeDigits.offsetMapping.transformedToOriginal(4))

        val fourDigits = transformer.filter(AnnotatedString("1228"))
        assertEquals("12/28", fourDigits.text.text)
        assertEquals(0, fourDigits.offsetMapping.originalToTransformed(0))
        assertEquals(2, fourDigits.offsetMapping.originalToTransformed(2))
        assertEquals(4, fourDigits.offsetMapping.originalToTransformed(3))
        assertEquals(5, fourDigits.offsetMapping.originalToTransformed(4))
        assertEquals(3, fourDigits.offsetMapping.transformedToOriginal(4))
        assertEquals(4, fourDigits.offsetMapping.transformedToOriginal(5))
    }

    @Test
    fun testColorThemeFromEnum() {
        assertEquals(CardColorTheme.BLUE, CardColorTheme.fromName("BLUE"))
        assertEquals(CardColorTheme.ORANGE, CardColorTheme.fromName("orange"))
        assertEquals(CardColorTheme.DARK_SLATE, CardColorTheme.fromName("DARK_SLATE"))
        assertEquals(CardColorTheme.PATTERNED, CardColorTheme.fromName("PATTERNED"))
    }
}
