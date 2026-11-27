package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.AutoLockTimeout
import com.example.ui.CardFormDraft
import com.example.ui.CardVaultViewModel
import com.example.ui.LockReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CardVaultAutoLockTests {

    private fun createSampleCard(): CreditCard = CreditCard(
        id = 10L,
        nickname = "Travel Card",
        bankName = "Chase",
        holderName = "JANE DOE",
        rawNumber = "4111222233339999",
        expiryDate = "12/29",
        cvv = "321",
        colorTheme = CardColorTheme.BLUE,
        network = CardNetwork.VISA,
        cardType = CardType.CREDIT
    )

    @Test
    fun autoLockTimeoutsCoverInstantToTwoMinutesAndPersist() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)

        assertEquals(0L, AutoLockTimeout.INSTANT.durationMs)
        assertEquals(30_000L, AutoLockTimeout.THIRTY_SECONDS.durationMs)
        assertEquals(60_000L, AutoLockTimeout.ONE_MINUTE.durationMs)
        assertEquals(120_000L, AutoLockTimeout.TWO_MINUTES.durationMs)

        vm.setAutoLockTimeout(AutoLockTimeout.TWO_MINUTES)
        assertEquals(AutoLockTimeout.TWO_MINUTES, vm.autoLockTimeout.value)

        // New ViewModel reads persisted timeout from SharedPreferences
        val vmReloaded = CardVaultViewModel(app)
        assertEquals(AutoLockTimeout.TWO_MINUTES, vmReloaded.autoLockTimeout.value)

        // Reset back to INSTANT
        vmReloaded.setAutoLockTimeout(AutoLockTimeout.INSTANT)
        assertEquals(AutoLockTimeout.INSTANT, vmReloaded.autoLockTimeout.value)
    }

    @Test
    fun autoLockPreservesCurrentMenuAndDraftWhileHidingCvv() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)
        val sampleCard = createSampleCard()

        vm.setAutoLockTimeout(AutoLockTimeout.INSTANT)
        vm.dismissWelcomeScreen()
        assertFalse(vm.showWelcomeScreen.value)

        // User opens card modal, reveals CVV, opens Edit screen, and modifies draft
        vm.setFocusedCardIndex(2)
        vm.selectCard(sampleCard)
        vm.revealCvv()
        vm.openEditCard(sampleCard)
        vm.updateCardFormDraft(
            CardFormDraft(
                editingCardId = sampleCard.id,
                nickname = "Updated Travel",
                bankName = "Chase",
                holderName = "JANE DOE",
                rawCardNumber = "4111222233339999",
                expiryDate = "12/29",
                cvv = "321"
            )
        )

        // Trigger auto-lock via backgrounding with Instant timeout
        vm.onAppBackgrounded()

        assertTrue(vm.showWelcomeScreen.value)
        assertEquals(LockReason.AUTO, vm.lastLockReason.value)
        // CVV must be masked on lock for security
        assertFalse(vm.isCvvRevealed.value)
        // Open menu, selected card, focused index, and form draft must remain intact
        assertEquals(2, vm.focusedCardIndex.value)
        assertEquals(sampleCard, vm.selectedCard.value)
        assertTrue(vm.isAddEditScreenOpen.value)
        assertNotNull(vm.cardFormDraft.value)
        assertEquals("Updated Travel", vm.cardFormDraft.value?.nickname)

        // Unlocking resumes directly where the user left off
        vm.dismissWelcomeScreen()
        assertFalse(vm.showWelcomeScreen.value)
        assertTrue(vm.isAddEditScreenOpen.value)
        assertEquals("Updated Travel", vm.cardFormDraft.value?.nickname)
        assertEquals(sampleCard, vm.selectedCard.value)
    }

    @Test
    fun autoLockPreservesSettingsMenuState() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)

        vm.setAutoLockTimeout(AutoLockTimeout.INSTANT)
        vm.dismissWelcomeScreen()
        vm.openSettings()
        vm.updateSettingsUiState { it.copy(showPasteImportDialog = true, pasteJsonText = "{\"cards\":[]}") }

        vm.autoLockVault()
        assertTrue(vm.showWelcomeScreen.value)
        assertEquals(LockReason.AUTO, vm.lastLockReason.value)
        assertTrue(vm.isSettingsOpen.value)
        assertTrue(vm.settingsUiState.value.showPasteImportDialog)
        assertEquals("{\"cards\":[]}", vm.settingsUiState.value.pasteJsonText)

        vm.dismissWelcomeScreen()
        assertFalse(vm.showWelcomeScreen.value)
        assertTrue(vm.isSettingsOpen.value)
        assertTrue(vm.settingsUiState.value.showPasteImportDialog)
    }

    @Test
    fun manualLockResetsMenusAndOpensDefaultPage() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)
        val sampleCard = createSampleCard()

        vm.dismissWelcomeScreen()
        vm.setFocusedCardIndex(3)
        vm.selectCard(sampleCard)
        vm.revealCvv()
        vm.openSettings()

        // Manual lock via lock icon
        vm.manualLockVault()

        assertTrue(vm.showWelcomeScreen.value)
        assertEquals(LockReason.MANUAL, vm.lastLockReason.value)
        assertNull(vm.selectedCard.value)
        assertFalse(vm.isCvvRevealed.value)
        assertFalse(vm.isAddEditScreenOpen.value)
        assertNull(vm.cardFormDraft.value)
        assertFalse(vm.isSettingsOpen.value)
        assertEquals(0, vm.focusedCardIndex.value)

        // Unlocking after manual lock opens on default BrowseScreen
        vm.dismissWelcomeScreen()
        assertFalse(vm.showWelcomeScreen.value)
        assertNull(vm.selectedCard.value)
        assertFalse(vm.isSettingsOpen.value)
        assertFalse(vm.isAddEditScreenOpen.value)
        assertEquals(0, vm.focusedCardIndex.value)
    }

    @Test
    fun backgroundWindowAllowsImmediateReturnWithinTwoMinutes() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)

        vm.setAutoLockTimeout(AutoLockTimeout.TWO_MINUTES)
        vm.dismissWelcomeScreen()
        vm.openSettings()

        vm.onAppBackgrounded()
        // Immediate return before 2 mins elapse
        vm.onAppForegrounded()

        assertFalse(vm.showWelcomeScreen.value)
        assertTrue(vm.isSettingsOpen.value)
    }
}
