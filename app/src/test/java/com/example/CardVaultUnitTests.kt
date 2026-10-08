package com.example

import com.example.model.CardNetwork
import org.junit.Assert.assertEquals
import org.junit.Test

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
}
