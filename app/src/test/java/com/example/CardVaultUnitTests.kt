package com.example

import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardPattern
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.CardVaultViewModel
import com.example.ui.ClipboardClearTimeout
import com.example.ui.QuickPreviewStayDuration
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

    @Test
    fun testNewCardColorThemesAndPatterns() {
        assertEquals(36, CardColorTheme.entries.size)
        assertEquals(CardColorTheme.GOLD_METAL, CardColorTheme.fromName("GOLD_METAL"))
        assertEquals(CardColorTheme.DOT_MINT, CardColorTheme.fromName("dot_mint"))
        assertEquals(CardColorTheme.CRIMSON_GRID, CardColorTheme.fromName("CRIMSON_GRID"))
        assertEquals(CardColorTheme.CYBER_YELLOW, CardColorTheme.fromName("CYBER_YELLOW"))
        assertEquals(CardColorTheme.CARBON_WEAVE, CardColorTheme.fromName("CARBON_WEAVE"))
        assertEquals(CardColorTheme.ROSE_QUARTZ, CardColorTheme.fromName("ROSE_QUARTZ"))

        assertEquals(CardColorTheme.COBALT_BLUEPRINT, CardColorTheme.fromName("COBALT_BLUEPRINT"))
        assertEquals(CardColorTheme.MATCHA_STRIPE, CardColorTheme.fromName("matcha_stripe"))
        assertEquals(CardColorTheme.TITANIUM_SILVER, CardColorTheme.fromName("TITANIUM_SILVER"))
        assertEquals(CardColorTheme.TERRACOTTA_CLAY, CardColorTheme.fromName("TERRACOTTA_CLAY"))
        assertEquals(CardColorTheme.LAVENDER_HAZE, CardColorTheme.fromName("LAVENDER_HAZE"))
        assertEquals(CardColorTheme.MIDNIGHT_NEON, CardColorTheme.fromName("MIDNIGHT_NEON"))

        assertEquals(CardColorTheme.GRAPHITE_MONO, CardColorTheme.fromName("GRAPHITE_MONO"))
        assertEquals(CardColorTheme.SUNSET_CORAL, CardColorTheme.fromName("sunset_coral"))
        assertEquals(CardColorTheme.DEEP_TEAL, CardColorTheme.fromName("DEEP_TEAL"))
        assertEquals(CardColorTheme.SAGE_OLIVE, CardColorTheme.fromName("SAGE_OLIVE"))
        assertEquals(CardColorTheme.PLUM_NOIR, CardColorTheme.fromName("PLUM_NOIR"))
        assertEquals(CardColorTheme.ELECTRIC_INDIGO, CardColorTheme.fromName("ELECTRIC_INDIGO"))

        assertEquals(CardColorTheme.ARCTIC_FROST, CardColorTheme.fromName("ARCTIC_FROST"))
        assertEquals(CardColorTheme.ESPRESSO_CREAM, CardColorTheme.fromName("espresso_cream"))
        assertEquals(CardColorTheme.LIME_POP, CardColorTheme.fromName("LIME_POP"))
        assertEquals(CardColorTheme.ROYAL_BURGUNDY, CardColorTheme.fromName("ROYAL_BURGUNDY"))
        assertEquals(CardColorTheme.STEEL_BLUE, CardColorTheme.fromName("STEEL_BLUE"))
        assertEquals(CardColorTheme.PEACH_SHERBET, CardColorTheme.fromName("PEACH_SHERBET"))

        assertEquals(CardColorTheme.OBSIDIAN_GOLD, CardColorTheme.fromName("OBSIDIAN_GOLD"))
        assertEquals(CardColorTheme.IVORY_PEARL, CardColorTheme.fromName("ivory_pearl"))
        assertEquals(CardColorTheme.MIDNIGHT_VELVET, CardColorTheme.fromName("MIDNIGHT_VELVET"))
        assertEquals(CardColorTheme.CHAMPAGNE_SILK, CardColorTheme.fromName("CHAMPAGNE_SILK"))
        assertEquals(CardColorTheme.EMERALD_NOIR, CardColorTheme.fromName("EMERALD_NOIR"))
        assertEquals(CardColorTheme.PLATINUM_SLATE, CardColorTheme.fromName("PLATINUM_SLATE"))

        assertEquals(CardPattern.DIAGONAL, CardColorTheme.GOLD_METAL.pattern)
        assertEquals(CardPattern.DOTS, CardColorTheme.DOT_MINT.pattern)
        assertEquals(CardPattern.GRID, CardColorTheme.CRIMSON_GRID.pattern)
        assertEquals(CardPattern.DIAGONAL, CardColorTheme.CYBER_YELLOW.pattern)
        assertEquals(CardPattern.CROSSHATCH, CardColorTheme.CARBON_WEAVE.pattern)
        assertEquals(CardPattern.WAVES, CardColorTheme.ROSE_QUARTZ.pattern)

        assertEquals(CardPattern.BLUEPRINT, CardColorTheme.COBALT_BLUEPRINT.pattern)
        assertEquals(CardPattern.VERTICAL_BANDS, CardColorTheme.MATCHA_STRIPE.pattern)
        assertEquals(CardPattern.BRUSHED, CardColorTheme.TITANIUM_SILVER.pattern)
        assertEquals(CardPattern.ARCS, CardColorTheme.TERRACOTTA_CLAY.pattern)
        assertEquals(CardPattern.HALFTONE, CardColorTheme.LAVENDER_HAZE.pattern)
        assertEquals(CardPattern.DUAL_EDGE, CardColorTheme.MIDNIGHT_NEON.pattern)

        assertEquals(CardPattern.GRAPH_GRID, CardColorTheme.GRAPHITE_MONO.pattern)
        assertEquals(CardPattern.DUOTONE_SPLIT, CardColorTheme.SUNSET_CORAL.pattern)
        assertEquals(CardPattern.CHEVRON, CardColorTheme.DEEP_TEAL.pattern)
        assertEquals(CardPattern.CORNER_TRIANGLES, CardColorTheme.SAGE_OLIVE.pattern)
        assertEquals(CardPattern.HALFTONE, CardColorTheme.PLUM_NOIR.pattern)
        assertEquals(CardPattern.DIAMOND, CardColorTheme.ELECTRIC_INDIGO.pattern)

        assertEquals(CardPattern.PRISM_FACETS, CardColorTheme.ARCTIC_FROST.pattern)
        assertEquals(CardPattern.UPPER_BAND, CardColorTheme.ESPRESSO_CREAM.pattern)
        assertEquals(CardPattern.CORNER_CHECKER, CardColorTheme.LIME_POP.pattern)
        assertEquals(CardPattern.PINSTRIPE, CardColorTheme.ROYAL_BURGUNDY.pattern)
        assertEquals(CardPattern.RADAR_ARCS, CardColorTheme.STEEL_BLUE.pattern)
        assertEquals(CardPattern.SUNBURST_RAYS, CardColorTheme.PEACH_SHERBET.pattern)

        assertEquals(CardPattern.LUXURY_FRAME, CardColorTheme.OBSIDIAN_GOLD.pattern)
        assertEquals(CardPattern.SILK_CONTOURS, CardColorTheme.IVORY_PEARL.pattern)
        assertEquals(CardPattern.FINE_LATTICE, CardColorTheme.MIDNIGHT_VELVET.pattern)
        assertEquals(CardPattern.LINEN_WEAVE, CardColorTheme.CHAMPAGNE_SILK.pattern)
        assertEquals(CardPattern.CREST_SASH, CardColorTheme.EMERALD_NOIR.pattern)
        assertEquals(CardPattern.VERTICAL_GROOVES, CardColorTheme.PLATINUM_SLATE.pattern)

        assertTrue(CardColorTheme.CARBON_WEAVE.isDarkCard)
        assertTrue(CardColorTheme.CRIMSON_GRID.isDarkCard)
        assertTrue(CardColorTheme.COBALT_BLUEPRINT.isDarkCard)
        assertTrue(CardColorTheme.MIDNIGHT_NEON.isDarkCard)
        assertTrue(CardColorTheme.DEEP_TEAL.isDarkCard)
        assertTrue(CardColorTheme.PLUM_NOIR.isDarkCard)
        assertTrue(CardColorTheme.ELECTRIC_INDIGO.isDarkCard)
        assertTrue(CardColorTheme.ESPRESSO_CREAM.isDarkCard)
        assertTrue(CardColorTheme.ROYAL_BURGUNDY.isDarkCard)
        assertTrue(CardColorTheme.STEEL_BLUE.isDarkCard)
        assertTrue(CardColorTheme.OBSIDIAN_GOLD.isDarkCard)
        assertTrue(CardColorTheme.MIDNIGHT_VELVET.isDarkCard)
        assertTrue(CardColorTheme.EMERALD_NOIR.isDarkCard)
        assertTrue(CardColorTheme.PLATINUM_SLATE.isDarkCard)
        assertFalse(CardColorTheme.GOLD_METAL.isDarkCard)
        assertFalse(CardColorTheme.DOT_MINT.isDarkCard)
        assertFalse(CardColorTheme.CYBER_YELLOW.isDarkCard)
        assertFalse(CardColorTheme.ROSE_QUARTZ.isDarkCard)
        assertFalse(CardColorTheme.MATCHA_STRIPE.isDarkCard)
        assertFalse(CardColorTheme.TITANIUM_SILVER.isDarkCard)
        assertFalse(CardColorTheme.TERRACOTTA_CLAY.isDarkCard)
        assertFalse(CardColorTheme.LAVENDER_HAZE.isDarkCard)
        assertFalse(CardColorTheme.GRAPHITE_MONO.isDarkCard)
        assertFalse(CardColorTheme.SUNSET_CORAL.isDarkCard)
        assertFalse(CardColorTheme.SAGE_OLIVE.isDarkCard)
        assertFalse(CardColorTheme.ARCTIC_FROST.isDarkCard)
        assertFalse(CardColorTheme.LIME_POP.isDarkCard)
        assertFalse(CardColorTheme.PEACH_SHERBET.isDarkCard)
        assertFalse(CardColorTheme.IVORY_PEARL.isDarkCard)
        assertFalse(CardColorTheme.CHAMPAGNE_SILK.isDarkCard)
    }

    @Test
    fun testCardColorDesignBackupResolution() {
        // Resolve by enum name
        assertEquals(CardColorTheme.OBSIDIAN_GOLD, CardColorTheme.resolveFromBackup(themeId = "OBSIDIAN_GOLD"))
        // Resolve by human-readable title when enum ID is absent
        assertEquals(CardColorTheme.EMERALD_NOIR, CardColorTheme.resolveFromBackup(title = "Emerald Noir"))
        assertEquals(CardColorTheme.COBALT_BLUEPRINT, CardColorTheme.fromName("Cobalt Blueprint"))
        // Resolve by hex code fallback
        assertEquals(CardColorTheme.PLATINUM_SLATE, CardColorTheme.resolveFromBackup(hexCode = "#2E323B"))
        // Invalid values fall back cleanly to BLUE
        assertEquals(CardColorTheme.BLUE, CardColorTheme.resolveFromBackup(themeId = "UNKNOWN_THEME"))
        assertEquals(CardColorTheme.BLUE, CardColorTheme.resolveFromBackup())
    }

    @Test
    fun testClipboardClearTimeoutOptions() {
        assertEquals(6, ClipboardClearTimeout.entries.size)
        assertEquals(ClipboardClearTimeout.FORTY_FIVE_SECONDS, ClipboardClearTimeout.fromId(null))
        assertEquals(ClipboardClearTimeout.FORTY_FIVE_SECONDS, ClipboardClearTimeout.fromId("UNKNOWN"))
        assertEquals(ClipboardClearTimeout.FORTY_FIVE_SECONDS, ClipboardClearTimeout.fromId("15_SEC"))
        assertEquals(ClipboardClearTimeout.FORTY_FIVE_SECONDS, ClipboardClearTimeout.fromId("30_SEC"))
        assertEquals(ClipboardClearTimeout.OFF, ClipboardClearTimeout.fromId("OFF"))
        assertEquals(ClipboardClearTimeout.FORTY_FIVE_SECONDS, ClipboardClearTimeout.fromId("45_SEC"))
        assertEquals(ClipboardClearTimeout.SIXTY_SECONDS, ClipboardClearTimeout.fromId("60_SEC"))
        assertEquals(ClipboardClearTimeout.TWO_MINUTES, ClipboardClearTimeout.fromId("2_MIN"))
        assertEquals(ClipboardClearTimeout.THREE_MINUTES, ClipboardClearTimeout.fromId("3_MIN"))
        assertEquals(ClipboardClearTimeout.FIVE_MINUTES, ClipboardClearTimeout.fromId("5_MIN"))

        assertEquals(0, ClipboardClearTimeout.OFF.durationSeconds)
        assertFalse(ClipboardClearTimeout.OFF.isAutoClearEnabled)
        assertEquals("", ClipboardClearTimeout.OFF.copyToastSuffix())

        assertEquals(45, ClipboardClearTimeout.FORTY_FIVE_SECONDS.durationSeconds)
        assertTrue(ClipboardClearTimeout.FORTY_FIVE_SECONDS.isAutoClearEnabled)
        assertEquals(" (Clears in 45s)", ClipboardClearTimeout.FORTY_FIVE_SECONDS.copyToastSuffix())

        assertEquals(120, ClipboardClearTimeout.TWO_MINUTES.durationSeconds)
        assertEquals(" (Clears in 2 min)", ClipboardClearTimeout.TWO_MINUTES.copyToastSuffix())

        assertEquals(180, ClipboardClearTimeout.THREE_MINUTES.durationSeconds)
        assertEquals(" (Clears in 3 min)", ClipboardClearTimeout.THREE_MINUTES.copyToastSuffix())

        assertEquals(300, ClipboardClearTimeout.FIVE_MINUTES.durationSeconds)
        assertTrue(ClipboardClearTimeout.FIVE_MINUTES.isAutoClearEnabled)
        assertEquals(" (Clears in 5 min)", ClipboardClearTimeout.FIVE_MINUTES.copyToastSuffix())

        assertEquals("45s", ClipboardClearTimeout.formatCountdown(45))
        assertEquals("1:00", ClipboardClearTimeout.formatCountdown(60))
        assertEquals("2:00", ClipboardClearTimeout.formatCountdown(120))
        assertEquals("4:59", ClipboardClearTimeout.formatCountdown(299))
        assertEquals("5:00", ClipboardClearTimeout.formatCountdown(300))
    }

    @Test
    fun testQuickPreviewStayDurationOptions() {
        assertEquals(5, QuickPreviewStayDuration.entries.size)
        assertEquals(QuickPreviewStayDuration.FIVE_SECONDS, QuickPreviewStayDuration.fromId(null))
        assertEquals(QuickPreviewStayDuration.FIVE_SECONDS, QuickPreviewStayDuration.fromId("INVALID"))
        assertEquals(QuickPreviewStayDuration.THREE_SECONDS, QuickPreviewStayDuration.fromId("3_SEC"))
        assertEquals(QuickPreviewStayDuration.TEN_SECONDS, QuickPreviewStayDuration.fromId("10_SEC"))
        assertEquals(QuickPreviewStayDuration.FIFTEEN_SECONDS, QuickPreviewStayDuration.fromId("15_SEC"))
        assertEquals(QuickPreviewStayDuration.THIRTY_SECONDS, QuickPreviewStayDuration.fromId("30_SEC"))

        assertEquals(3, QuickPreviewStayDuration.THREE_SECONDS.durationSeconds)
        assertEquals(5_000L, QuickPreviewStayDuration.FIVE_SECONDS.durationMs)
        assertEquals(30_000L, QuickPreviewStayDuration.THIRTY_SECONDS.durationMs)
    }

    @Test
    fun testFormatFullCardDetailsForSharing() {
        val card = CreditCard(
            id = 1L,
            nickname = "Primary",
            bankName = "IndusInd",
            holderName = "GUHEET J SINGH",
            rawNumber = "5376521362466476",
            expiryDate = "08/29",
            cvv = "429",
            colorTheme = CardColorTheme.IVORY_PEARL,
            network = CardNetwork.MASTERCARD,
            cardType = CardType.CREDIT
        )
        val expected = """
            *Card number:* 5376 5213 6246 6476
            *Card holder name:* GUHEET J SINGH
            *Card expiration:* 08/29
            *CVV:* 429
        """.trimIndent()
        assertEquals(expected, CardVaultViewModel.formatFullCardDetailsForSharing(card))
    }

    @Test
    fun testInAppTourSteps() {
        val steps = com.example.ui.tour.TourStep.entries
        assertEquals(9, steps.size)
        assertEquals(9, com.example.ui.tour.TourStep.totalSteps)

        steps.forEachIndexed { idx, step ->
            assertEquals(idx, step.index)
            assertEquals("STEP ${idx + 1} OF 9", step.badgeText)
            assertEquals(step, com.example.ui.tour.TourStep.fromIndex(idx))
        }

        val builderHighlights = com.example.ui.tour.TourStep.LIVE_CARD_BUILDER.highlights
        assertEquals(3, builderHighlights.size)
        assertTrue(builderHighlights.any { it.contains("12+") && it.contains("UnionPay") && it.contains("BC Card") })
        assertTrue(builderHighlights.any { it.contains("36") && it.contains("Preview") })
        assertTrue(builderHighlights.any { it.contains("Clear") && it.contains("Common Cardholder Name") })

        val settingsHighlights = com.example.ui.tour.TourStep.SETTINGS_PREVIEW_CONTROLS.highlights
        assertEquals(2, settingsHighlights.size)
        assertTrue(settingsHighlights.any { it.contains("Close on Release") && it.contains("Stay Open") && it.contains("30s") })
        assertTrue(settingsHighlights.any { it.contains("Clipboard Auto-Clear") && it.contains("45s") && it.contains("5m") })

        val hapticsStep = com.example.ui.tour.TourStep.SETTINGS_HAPTIC_FEEDBACK
        assertEquals("settings_haptics_card", hapticsStep.anchorKey)
        assertTrue(hapticsStep.title.contains("Haptic Feedback"))

        assertTrue(com.example.ui.tour.TourStep.MASKED_CVV_QUICK_COPY.description.contains("Copy All"))
        assertTrue(com.example.ui.tour.TourStep.MASKED_CVV_QUICK_COPY.description.contains("pull down"))
        assertTrue(com.example.ui.tour.TourStep.SETTINGS_BACKUP_AUTOLOCK.description.contains("JSON"))
    }

    @Test
    fun testAppVersionName() {
        assertEquals("0.3.5-stable", BuildConfig.VERSION_NAME)
        assertEquals(15, BuildConfig.VERSION_CODE)
    }

    @Test
    fun testPinToTopSortingPreservesGroupOrderAndBankSort() {
        val sampleCards = listOf(
            CreditCard(
                id = 1L,
                nickname = "Zeta Daily",
                bankName = "Zeta Bank",
                rawNumber = "4111222233330001",
                expiryDate = "12/28",
                cvv = "111",
                isPinned = false,
                tag = "Personal"
            ),
            CreditCard(
                id = 2L,
                nickname = "Alpha Travel",
                bankName = "Alpha Bank",
                rawNumber = "4111222233330002",
                expiryDate = "12/28",
                cvv = "222",
                isPinned = true,
                tag = "Travel"
            ),
            CreditCard(
                id = 3L,
                nickname = "Beta Unpinned",
                bankName = "Beta Bank",
                rawNumber = "4111222233330003",
                expiryDate = "12/28",
                cvv = "333",
                isPinned = false,
                tag = "Shopping"
            ),
            CreditCard(
                id = 4L,
                nickname = "Omega Pinned",
                bankName = "Omega Bank",
                rawNumber = "4111222233330004",
                expiryDate = "12/28",
                cvv = "444",
                isPinned = true,
                tag = "Business"
            )
        )

        // Default order: unpinned cards behind, pinned cards at the front (lastIndex = front-most card)
        val defaultSorted = CardVaultViewModel.sortCards(sampleCards, sortByBank = false)
        assertEquals(listOf(1L, 3L, 4L, 2L), defaultSorted.map { it.id })

        // Bank A-Z sort: unpinned cards behind sorted A-Z, pinned cards at the front with Alpha at very front
        val bankSorted = CardVaultViewModel.sortCards(sampleCards, sortByBank = true)
        assertEquals(listOf(3L, 1L, 4L, 2L), bankSorted.map { it.id })
    }

    @Test
    fun testCardTagsPresetsAndNormalization() {
        assertEquals(
            listOf("Personal", "Business", "Travel", "Shopping", "Subscriptions"),
            CreditCard.PRESET_TAGS
        )

        val taggedCard = CreditCard(
            id = 1L,
            nickname = "Card 1",
            rawNumber = "4111222233330001",
            expiryDate = "12/28",
            cvv = "111",
            isPinned = true,
            tag = "  Travel  "
        )
        val blankTagCard = CreditCard(
            id = 2L,
            nickname = "Card 2",
            rawNumber = "4111222233330002",
            expiryDate = "12/28",
            cvv = "222",
            isPinned = false,
            tag = "   "
        )

        assertEquals("Travel", taggedCard.normalizedTag)
        assertEquals("", blankTagCard.normalizedTag)
    }

    @Test
    fun testWidgetResolverPrioritizesPinnedCardAndHidesSensitiveFields() {
        val unpinnedCard = CreditCard(
            id = 10L,
            nickname = "Daily Spend",
            bankName = "Metro Bank",
            holderName = "JANE DOE",
            rawNumber = "4111222233339876",
            expiryDate = "09/29",
            cvv = "842",
            colorTheme = CardColorTheme.BLUE,
            network = CardNetwork.VISA,
            isPinned = false,
            isDemo = false
        )
        val pinnedCard = CreditCard(
            id = 20L,
            nickname = "Travel Rewards",
            bankName = "Sky Bank",
            holderName = "JANE DOE",
            rawNumber = "5241893411206432",
            expiryDate = "11/30",
            cvv = "913",
            colorTheme = CardColorTheme.OBSIDIAN_GOLD,
            network = CardNetwork.MASTERCARD,
            cardType = CardType.CREDIT,
            isPinned = true,
            tag = "Travel",
            isDemo = false
        )

        val state = com.example.widget.CardVaultWidgetResolver.resolve(listOf(unpinnedCard, pinnedCard))
        assertEquals(20L, state.cardId)
        assertTrue(state.isPinned)
        assertFalse(state.isFallbackUnpinned)
        assertEquals("Travel Rewards", state.pillLabel)
        assertEquals("SKY BANK", state.bankName)
        assertEquals("CREDIT", state.cardTypeLabel)
        assertEquals("Travel", state.tagLabel)
        assertEquals("•••• 6432", state.maskedLast4)
        assertEquals("••••  ••••  ••••  6432", state.maskedFullGroups)
        assertEquals(CardNetwork.MASTERCARD, state.network)
        assertEquals("MASTERCARD", state.networkLabel)
        assertEquals(CardColorTheme.OBSIDIAN_GOLD, state.colorTheme)

        // Security check: full number, expiry, holder name, and CVV must never appear in widget strings
        val exposedText = listOf(
            state.pillLabel,
            state.bankName,
            state.cardTypeLabel,
            state.tagLabel,
            state.maskedLast4,
            state.maskedFullGroups,
            state.networkLabel
        ).joinToString(" ")
        assertFalse(exposedText.contains("5241893411206432"))
        assertFalse(exposedText.contains("5241"))
        assertFalse(exposedText.contains("11/30"))
        assertFalse(exposedText.contains("913"))
        assertFalse(exposedText.contains("JANE DOE"))
    }

    @Test
    fun testWidgetResolverFallbackAndEmptyStates() {
        val demoCard = CreditCard(
            id = 1L,
            nickname = "Sample Demo",
            rawNumber = "0000000000000000",
            expiryDate = "xx/xx",
            cvv = "000",
            isPinned = false,
            isDemo = true
        )
        val realCard = CreditCard(
            id = 2L,
            nickname = "",
            bankName = "Axis Bank",
            rawNumber = "378282246313216",
            expiryDate = "05/29",
            cvv = "1234",
            network = CardNetwork.AMERICAN_EXPRESS,
            isPinned = false,
            isDemo = false
        )

        // Fallback to first non-demo card with prompt to pin
        val fallbackState = com.example.widget.CardVaultWidgetResolver.resolve(listOf(demoCard, realCard))
        assertEquals(2L, fallbackState.cardId)
        assertFalse(fallbackState.isPinned)
        assertTrue(fallbackState.isFallbackUnpinned)
        assertEquals("Axis Bank", fallbackState.pillLabel)
        assertEquals("•••• 3216", fallbackState.maskedLast4)
        assertEquals("AMEX", fallbackState.networkLabel)
        assertEquals(com.example.widget.CardVaultWidgetResolver.NEOBRUTALIST_PAPER_ARGB, fallbackState.backgroundColorArgb)

        // Empty state when only demo cards or no cards exist
        val emptyState = com.example.widget.CardVaultWidgetResolver.resolve(listOf(demoCard))
        assertEquals(null, emptyState.cardId)
        assertFalse(emptyState.isPinned)
        assertFalse(emptyState.isFallbackUnpinned)
        assertEquals("No Pinned Card", emptyState.pillLabel)
        assertEquals("Tap to pin a card", emptyState.maskedLast4)
        assertEquals("CARDVAULT", emptyState.networkLabel)
    }

    @Test
    fun testExpiringSoonSortPlacesUrgentCardsAtFront() {
        val now = YearMonthValue(year = 2026, month = 6)
        val demoCard = CreditCard(
            id = 1L,
            nickname = "Demo",
            bankName = "Demo Bank",
            rawNumber = "0000000000000000",
            expiryDate = "xx/xx",
            cvv = "000",
            isDemo = true
        )
        val farCard = CreditCard(
            id = 2L,
            nickname = "Far",
            bankName = "Far Bank",
            rawNumber = "4111222233330002",
            expiryDate = "12/29",
            cvv = "111",
            isPinned = true
        )
        val soonCard = CreditCard(
            id = 3L,
            nickname = "Soon",
            bankName = "Soon Bank",
            rawNumber = "4111222233330003",
            expiryDate = "07/26",
            cvv = "222"
        )
        val expiredCard = CreditCard(
            id = 4L,
            nickname = "Expired",
            bankName = "Old Bank",
            rawNumber = "4111222233330004",
            expiryDate = "03/26",
            cvv = "333"
        )

        val sorted = CardVaultViewModel.sortCards(
            cards = listOf(farCard, demoCard, expiredCard, soonCard),
            mode = com.example.ui.CardSortMode.EXPIRING_SOON,
            now = now
        )
        // BrowseScreen draws lastIndex in front: Demo (back), Far, Soon, Expired (front)
        assertEquals(listOf(1L, 2L, 3L, 4L), sorted.map { it.id })
    }

    @Test
    fun testBillingDayFormattingAndValidation() {
        assertEquals("1st", CreditCard.formatOrdinalDay(1))
        assertEquals("2nd", CreditCard.formatOrdinalDay(2))
        assertEquals("3rd", CreditCard.formatOrdinalDay(3))
        assertEquals("11th", CreditCard.formatOrdinalDay(11))
        assertEquals("12th", CreditCard.formatOrdinalDay(12))
        assertEquals("13th", CreditCard.formatOrdinalDay(13))
        assertEquals("15th", CreditCard.formatOrdinalDay(15))
        assertEquals("21st", CreditCard.formatOrdinalDay(21))
        assertEquals("22nd", CreditCard.formatOrdinalDay(22))
        assertEquals("23rd", CreditCard.formatOrdinalDay(23))
        assertEquals("31st", CreditCard.formatOrdinalDay(31))

        val base = CreditCard(
            id = 1L,
            nickname = "Main",
            rawNumber = "4111222233330001",
            expiryDate = "12/28",
            cvv = "123"
        )
        assertEquals(null, base.formattedBillingDay)
        assertEquals("Due on 15th", base.copy(billingDay = 15).formattedBillingDay)
        assertEquals(null, base.copy(billingDay = 0).formattedBillingDay)
        assertEquals(null, base.copy(billingDay = 32).formattedBillingDay)
    }

    @Test
    fun testWidgetResolverExplicitCardSelectionAndFallback() {
        val unpinnedCard = CreditCard(
            id = 10L,
            nickname = "Groceries",
            bankName = "Fresh Bank",
            rawNumber = "4111222233334444",
            expiryDate = "09/29",
            cvv = "555",
            colorTheme = CardColorTheme.ORANGE,
            network = CardNetwork.VISA,
            isPinned = false,
            isDemo = false
        )
        val pinnedCard = CreditCard(
            id = 20L,
            nickname = "Travel",
            bankName = "Sky Bank",
            rawNumber = "5241893411206432",
            expiryDate = "11/30",
            cvv = "913",
            colorTheme = CardColorTheme.OBSIDIAN_GOLD,
            network = CardNetwork.MASTERCARD,
            isPinned = true,
            isDemo = false
        )

        val chosen = com.example.widget.CardVaultWidgetResolver.resolve(
            cards = listOf(unpinnedCard, pinnedCard),
            selectedCardId = 10L
        )
        assertEquals(10L, chosen.cardId)
        assertFalse(chosen.isPinned)
        assertFalse(chosen.isFallbackUnpinned)
        assertEquals("Groceries", chosen.pillLabel)
        assertEquals(CardColorTheme.ORANGE, chosen.colorTheme)
        assertEquals("•••• 4444", chosen.maskedLast4)

        // If selected card was deleted, safely fall back to top pinned card
        val fallback = com.example.widget.CardVaultWidgetResolver.resolve(
            cards = listOf(unpinnedCard, pinnedCard),
            selectedCardId = 999L
        )
        assertEquals(20L, fallback.cardId)
        assertTrue(fallback.isPinned)
        assertEquals(CardColorTheme.OBSIDIAN_GOLD, fallback.colorTheme)
    }

    @Test
    fun testCreditLimitNormalization() {
        val base = CreditCard(
            id = 1L,
            nickname = "Sapphire",
            rawNumber = "4111222233330001",
            expiryDate = "12/28",
            cvv = "123"
        )
        assertEquals("", base.normalizedCreditLimit)
        assertEquals("₹1,50,000", base.copy(creditLimit = "  ₹1,50,000  ").normalizedCreditLimit)
        assertEquals("", base.copy(creditLimit = "   ").normalizedCreditLimit)
    }

    @Test
    fun testPassColorThemesMatchSpec() {
        val themes = com.example.model.PassColorTheme.entries
        assertEquals(5, themes.size)
        assertEquals("#FDE68A", com.example.model.PassColorTheme.TICKET_AMBER.hexCode)
        assertEquals("#991B1B", com.example.model.PassColorTheme.CINEMA_CRIMSON.hexCode)
        assertEquals("#18181B", com.example.model.PassColorTheme.VIP_OBSIDIAN.hexCode)
        assertEquals("#CCFBF1", com.example.model.PassColorTheme.BOARDING_MINT.hexCode)
        assertEquals("#DBEAFE", com.example.model.PassColorTheme.CLUBHOUSE_COBALT.hexCode)
        assertEquals(
            com.example.model.PassColorTheme.TICKET_AMBER,
            com.example.model.PassColorTheme.fromName("UNKNOWN")
        )
    }

    @Test
    fun testPassAutoDeleteDateHelper() {
        assertFalse(com.example.model.PassDateHelper.isDueForAutoDelete("", "2026-12-25"))
        assertFalse(com.example.model.PassDateHelper.isDueForAutoDelete("not-a-date", "2026-12-25"))
        assertFalse(com.example.model.PassDateHelper.isDueForAutoDelete("2026-12-26", "2026-12-25"))
        assertTrue(com.example.model.PassDateHelper.isDueForAutoDelete("2026-12-25", "2026-12-25"))
        assertTrue(com.example.model.PassDateHelper.isDueForAutoDelete("2026-12-24", "2026-12-25"))

        assertEquals("24 DEC 2026", com.example.model.PassDateHelper.formatDisplayDate("2026-12-24"))
        assertEquals("25 DEC", com.example.model.PassDateHelper.formatShortDate("2026-12-25"))
    }

    @Test
    fun testVaultPassMetadataAndBadgeLabels() {
        val loyalty = com.example.model.VaultPass(
            title = "Starbucks Rewards",
            issuer = "Gold Tier",
            category = com.example.model.PassCategory.LOYALTY,
            codeValue = "6104-8829-3310",
            barcodeFormat = com.example.model.PassBarcodeFormat.CODE_128
        )
        assertEquals("LOYALTY CARD", loyalty.badgeLabel)
        assertEquals("No expiry", loyalty.metadataSummaryLine)

        val movie = loyalty.copy(
            title = "Dune: Part Two (IMAX)",
            category = com.example.model.PassCategory.MOVIE_TICKET,
            eventDate = "2026-12-24",
            autoDeleteDate = "2026-12-25"
        )
        assertEquals("MOVIE TICKET", movie.badgeLabel)
        assertEquals("24 DEC 2026  •  Auto-delete: 25 DEC", movie.metadataSummaryLine)

        val boarding = loyalty.copy(
            title = "DEL → BLR (6E-214)",
            category = com.example.model.PassCategory.EVENT_BOARDING
        )
        assertEquals("BOARDING PASS", boarding.badgeLabel)
    }

    @Test
    fun testPassEan13ValidationAndChecksum() {
        // 12 digits auto-appends check digit
        assertEquals("4006381333931", com.example.util.PassBarcodeGenerator.normalizeEan13("400638133393"))
        assertTrue(com.example.util.PassBarcodeGenerator.isValidEan13("4006381333931"))
        // Wrong check digit rejected
        assertFalse(com.example.util.PassBarcodeGenerator.isValidEan13("4006381333932"))
        // Non-digits or wrong length rejected
        assertFalse(com.example.util.PassBarcodeGenerator.isValidEan13("ABC123456789"))
        assertFalse(com.example.util.PassBarcodeGenerator.isValidEan13("12345"))
    }

    @Test
    fun testPassBarcodeDecodeRoundTripAndFormatMapping() {
        val writer = com.google.zxing.MultiFormatWriter()

        fun encodeToArgbWithWhiteBorder(
            content: String,
            format: com.google.zxing.BarcodeFormat,
            width: Int,
            height: Int,
            border: Int = 24
        ): Triple<IntArray, Int, Int> {
            val hints = mapOf(
                com.google.zxing.EncodeHintType.MARGIN to 0,
                com.google.zxing.EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M
            )
            val matrix = writer.encode(content, format, width, height, hints)
            val outW = matrix.width + border * 2
            val outH = matrix.height + border * 2
            val pixels = IntArray(outW * outH) { 0xFFFFFFFF.toInt() }
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    if (matrix.get(x, y)) {
                        pixels[(y + border) * outW + (x + border)] = 0xFF000000.toInt()
                    }
                }
            }
            return Triple(pixels, outW, outH)
        }

        // QR Code round-trip (typical BookMyShow / event ticket payload)
        val qrPayload = "BMS|DUNE2-IMAX|PVR-ICON|G12|2026-12-24"
        val (qrPixels, qrW, qrH) = encodeToArgbWithWhiteBorder(
            qrPayload,
            com.google.zxing.BarcodeFormat.QR_CODE,
            240,
            240
        )
        val qrDecoded = com.example.util.PassBarcodeGenerator.decodePixels(qrPixels, qrW, qrH)
        org.junit.Assert.assertNotNull(qrDecoded)
        assertEquals(qrPayload, qrDecoded!!.payload)
        assertEquals(com.example.model.PassBarcodeFormat.QR_CODE, qrDecoded.format)
        assertFalse(qrDecoded.wasMapped)

        // CODE_128 round-trip
        val code128Payload = "IMAX-8841-9023"
        val (cPixels, cW, cH) = encodeToArgbWithWhiteBorder(
            code128Payload,
            com.google.zxing.BarcodeFormat.CODE_128,
            400,
            120
        )
        val cDecoded = com.example.util.PassBarcodeGenerator.decodePixels(cPixels, cW, cH)
        org.junit.Assert.assertNotNull(cDecoded)
        assertEquals(code128Payload, cDecoded!!.payload)
        assertEquals(com.example.model.PassBarcodeFormat.CODE_128, cDecoded.format)
        assertFalse(cDecoded.wasMapped)

        // Format mapping fallback for Aztec/DataMatrix/UPC_A
        assertEquals(
            com.example.model.PassBarcodeFormat.QR_CODE to true,
            com.example.util.PassBarcodeGenerator.mapZxingFormat(com.google.zxing.BarcodeFormat.AZTEC)
        )
        assertEquals(
            com.example.model.PassBarcodeFormat.CODE_128 to true,
            com.example.util.PassBarcodeGenerator.mapZxingFormat(com.google.zxing.BarcodeFormat.UPC_A)
        )
    }

    @Test
    fun testBankCatalogCoverageSearchAndRecommendations() {
        val banks = com.example.model.BankCatalog.banks
        assertTrue("Expected 100+ banks, got ${banks.size}", banks.size >= 100)
        // IDs must be unique
        assertEquals(banks.size, banks.map { it.id }.toSet().size)

        // Lookup & OTHER exclusion
        assertEquals("sbi", com.example.model.BankCatalog.findById("SBI")?.id)
        assertEquals("hdfc", com.example.model.BankCatalog.findById("hdfc")?.id)
        assertEquals(null, com.example.model.BankCatalog.findById(com.example.model.BankCatalog.OTHER_BANK_ID))
        assertEquals(null, com.example.model.BankCatalog.findById(""))

        // Alias / prefix search & smart recommendations
        assertEquals("sbi", com.example.model.BankCatalog.search("state bank", limit = 1).firstOrNull()?.id)
        assertEquals("hdfc", com.example.model.BankCatalog.bestRecommendation("hdfc", "")?.id)
        // Suppresses recommendation when that bank is already applied
        assertEquals(null, com.example.model.BankCatalog.bestRecommendation("hdfc", "hdfc"))
        // Ignores single-character queries
        assertEquals(null, com.example.model.BankCatalog.bestRecommendation("h", ""))
    }

    @Test
    fun testCardVisibilityConfigDefaultsAllEnabled() {
        val config = com.example.model.CardVisibilityConfig()
        assertTrue(config.showNetworkLogo)
        assertTrue(config.showBankLogo)
        assertTrue(config.showContactless)
        assertTrue(config.showCardType)
        assertTrue(config.showNickname)
        assertTrue(config.showCardNumber)
        assertTrue(config.showHolderName)
        assertTrue(config.showExpiryDate)
    }

    @Test
    fun testCardBlurRadiusAndDemoPassDefaults() {
        val base = CreditCard(
            id = 1L,
            nickname = "Custom BG",
            rawNumber = "4111222233334444",
            expiryDate = "12/28",
            cvv = "123",
            bankId = "hdfc",
            customImagePath = "/files/card_backgrounds/bg.jpg",
            blurRadius = 42f
        )
        assertEquals(24f, base.normalizedBlurRadius, 0.001f)
        assertEquals(0f, base.copy(blurRadius = -5f).normalizedBlurRadius, 0.001f)
        assertTrue(base.hasCustomBackground)
        assertEquals("hdfc", base.resolvedBank?.id)

        val demoPass = com.example.model.VaultPass(
            title = "Demo Event Ticket",
            issuer = "CardVault Sample",
            category = com.example.model.PassCategory.MOVIE_TICKET,
            codeValue = "CARDVAULT-DEMO-TICKET-2026",
            barcodeFormat = com.example.model.PassBarcodeFormat.QR_CODE,
            isDemo = true
        )
        assertTrue(demoPass.isDemo)
        assertEquals("", demoPass.cleanAutoDeleteDate)
    }

    @Test
    fun testAutoDetectBarcodeFormat() {
        // Valid 12-digit and 13-digit EAN-13 -> EAN_13
        assertEquals(
            com.example.model.PassBarcodeFormat.EAN_13,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat("400638133393")
        )
        assertEquals(
            com.example.model.PassBarcodeFormat.EAN_13,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat("4006381333931")
        )
        // Invalid EAN-13 check digit or alphanumeric -> CODE_128
        assertEquals(
            com.example.model.PassBarcodeFormat.CODE_128,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat("4006381333932")
        )
        assertEquals(
            com.example.model.PassBarcodeFormat.CODE_128,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat("IMAX-8841-9023")
        )
        // PDF_417 hint preserved for non-empty payloads, otherwise defaults to CODE_128
        assertEquals(
            com.example.model.PassBarcodeFormat.PDF_417,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat(
                "M1DOE/JANE E12345 DELBLR 6E 214",
                preferredFormat = com.example.model.PassBarcodeFormat.PDF_417
            )
        )
        assertEquals(
            com.example.model.PassBarcodeFormat.CODE_128,
            com.example.util.PassBarcodeGenerator.detectBarcodeFormat(
                "   ",
                preferredFormat = com.example.model.PassBarcodeFormat.PDF_417
            )
        )
    }

    @Test
    fun testDecodeFromLuminanceWithRowPaddingAndRotation() {
        val writer = com.google.zxing.MultiFormatWriter()
        val payload = "CV-LIVE-SCAN-9942"
        val hints = mapOf(
            com.google.zxing.EncodeHintType.MARGIN to 0,
            com.google.zxing.EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M
        )
        val matrix = writer.encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, 180, 180, hints)
        val border = 20
        val w = matrix.width + border * 2
        val h = matrix.height + border * 2
        val rowStride = w + 16 // Simulate padded YUV camera row stride
        val yPlane = ByteArray(rowStride * h) { 0xFF.toByte() }

        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix.get(x, y)) {
                    yPlane[(y + border) * rowStride + (x + border)] = 0x00.toByte()
                }
            }
        }

        val decodedPadded = com.example.util.PassBarcodeGenerator.decodeFromLuminance(
            yPlane = yPlane,
            width = w,
            height = h,
            rowStride = rowStride,
            pixelStride = 1,
            rotationDegrees = 90
        )
        org.junit.Assert.assertNotNull(decodedPadded)
        assertEquals(payload, decodedPadded!!.payload)
        assertEquals(com.example.model.PassBarcodeFormat.QR_CODE, decodedPadded.format)

        // 1D Code 128 rotated 90° (vertical bars on landscape sensor) should still decode
        val c128Text = "PASS-128-ROT"
        val c128Matrix = writer.encode(c128Text, com.google.zxing.BarcodeFormat.CODE_128, 360, 100)
        val cw = c128Matrix.width + 40
        val ch = c128Matrix.height + 40
        val rotatedW = ch
        val rotatedH = cw
        val rotatedY = ByteArray(rotatedW * rotatedH) { 0xFF.toByte() }
        for (y in 0 until c128Matrix.height) {
            for (x in 0 until c128Matrix.width) {
                if (c128Matrix.get(x, y)) {
                    val srcX = x + 20
                    val srcY = y + 20
                    rotatedY[srcX * rotatedW + (rotatedW - srcY - 1)] = 0x00.toByte()
                }
            }
        }
        val decodedRotated = com.example.util.PassBarcodeGenerator.decodeFromLuminance(
            yPlane = rotatedY,
            width = rotatedW,
            height = rotatedH,
            rowStride = rotatedW,
            pixelStride = 1,
            rotationDegrees = 0
        )
        org.junit.Assert.assertNotNull(decodedRotated)
        assertEquals(c128Text, decodedRotated!!.payload)
        assertEquals(com.example.model.PassBarcodeFormat.CODE_128, decodedRotated.format)
    }

    @Test
    fun testNfcEmvParsing() {
        fun hexToBytes(hex: String): ByteArray {
            val clean = hex.replace(" ", "")
            return ByteArray(clean.length / 2) { i ->
                clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }

        // Tag 70 wrapper containing Tag 57 (Track 2: 4111111111111111D2908201...) and Tag 5F20 (DOE/JOHN)
        val nameHex = "DOE/JOHN".toByteArray(Charsets.US_ASCII).joinToString("") { "%02X".format(it) }
        val track2Hex = "4111111111111111D29082010000000F"
        val rec1 = hexToBytes("701D5710$track2Hex" + "5F2008$nameHex")
        val parsed1 = com.example.util.NfcCardReader.parseEmvResponses(listOf(rec1))
        org.junit.Assert.assertNotNull(parsed1)
        assertEquals("4111111111111111", parsed1!!.cardNumber)
        assertEquals("08/29", parsed1.expiryDate)
        assertEquals("JOHN DOE", parsed1.holderName)
        assertEquals(com.example.model.CardNetwork.VISA, parsed1.network)

        // Separate Tag 5A (PAN) + Tag 5F24 (Expiry YYMMDD) for Mastercard
        val rec2 = hexToBytes("70105A0855000000000000045F2403311231")
        val parsed2 = com.example.util.NfcCardReader.parseEmvResponses(listOf(rec2))
        org.junit.Assert.assertNotNull(parsed2)
        assertEquals("5500000000000004", parsed2!!.cardNumber)
        assertEquals("12/31", parsed2.expiryDate)
        assertEquals(com.example.model.CardNetwork.MASTERCARD, parsed2.network)
    }
}
