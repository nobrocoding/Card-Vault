package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.CardRepository
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.CardFormDraft
import com.example.ui.CardVaultViewModel
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CardVaultSettingsAndSecurityTests {

    @Test
    fun commonNamesAddNormalizeDeduplicatePersistAndRemove() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = CardVaultViewModel(app)

        // Blank inputs are rejected
        assertFalse(vm.addCommonName("   "))
        assertTrue(vm.commonNames.value.isEmpty())

        // Trims, collapses whitespace, and uppercases
        assertTrue(vm.addCommonName("  alex   johnson  "))
        assertEquals(listOf("ALEX JOHNSON"), vm.commonNames.value)

        // Case-insensitive duplicate is rejected
        assertFalse(vm.addCommonName("Alex Johnson"))
        assertEquals(listOf("ALEX JOHNSON"), vm.commonNames.value)

        // Second unique name is appended
        assertTrue(vm.addCommonName("Priya Sharma"))
        assertEquals(listOf("ALEX JOHNSON", "PRIYA SHARMA"), vm.commonNames.value)

        // Persists across ViewModel reload
        val vmReloaded = CardVaultViewModel(app)
        assertEquals(listOf("ALEX JOHNSON", "PRIYA SHARMA"), vmReloaded.commonNames.value)

        // Removing works case-insensitively and persists
        vmReloaded.removeCommonName("alex johnson")
        assertEquals(listOf("PRIYA SHARMA"), vmReloaded.commonNames.value)

        val vmAfterRemove = CardVaultViewModel(app)
        assertEquals(listOf("PRIYA SHARMA"), vmAfterRemove.commonNames.value)
    }

    @Test
    fun deleteAllCardsClearsDatabaseAndBackupWithoutReseeding() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repository = CardRepository(app)
        repository.deleteAllCards()

        // Save two cards and verify backup snapshot exists
        repository.saveCard(
            CreditCard(
                nickname = "Main Visa",
                bankName = "Chase",
                holderName = "ALEX JOHNSON",
                rawNumber = "4111222233334444",
                expiryDate = "12/28",
                cvv = "842",
                colorTheme = CardColorTheme.BLUE,
                network = CardNetwork.VISA,
                cardType = CardType.CREDIT
            )
        )
        repository.saveCard(
            CreditCard(
                nickname = "Daily Debit",
                bankName = "HDFC Bank",
                holderName = "ALEX JOHNSON",
                rawNumber = "5241893411206432",
                expiryDate = "07/29",
                cvv = "319",
                colorTheme = CardColorTheme.ORANGE,
                network = CardNetwork.MASTERCARD,
                cardType = CardType.DEBIT
            )
        )

        val initialCards = repository.cards.first()
        assertEquals(2, initialCards.size)

        val prefs = app.getSharedPreferences("cardvault_backup_store", Context.MODE_PRIVATE)
        assertTrue(prefs.contains("vault_cards_json_backup"))

        // Delete all cards
        repository.deleteAllCards()

        val afterDelete = repository.cards.first()
        assertTrue(afterDelete.isEmpty())
        assertEquals(0, AppDatabase.getInstance(app).cardDao().getCount())
        assertNull(prefs.getString("vault_cards_json_backup", null))

        // Re-running seedInitialCardsIfEmpty must NOT resurrect backup or demo cards
        repository.seedInitialCardsIfEmpty()
        assertEquals(0, AppDatabase.getInstance(app).cardDao().getCount())
    }

    @Test
    fun cardFormDraftHolderNameDefaultsToEmpty() {
        val draft = CardFormDraft()
        assertEquals("", draft.holderName)
    }

    @Test
    fun themeModeDefaultsToSystemAndPersistsAcrossReload() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = app.getSharedPreferences("cardvault_backup_store", Context.MODE_PRIVATE)
        prefs.edit().remove("vault_theme_mode").commit()

        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromId(null))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromId("UNKNOWN"))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromId("LIGHT"))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromId("DARK"))

        val vm = CardVaultViewModel(app)
        assertEquals(AppThemeMode.SYSTEM, vm.themeMode.value)

        vm.setThemeMode(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, vm.themeMode.value)
        assertEquals(AppThemeMode.DARK, CardVaultViewModel(app).themeMode.value)

        vm.setThemeMode(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, vm.themeMode.value)
        assertEquals(AppThemeMode.LIGHT, CardVaultViewModel(app).themeMode.value)

        vm.setThemeMode(AppThemeMode.SYSTEM)
        assertEquals(AppThemeMode.SYSTEM, CardVaultViewModel(app).themeMode.value)
    }
}
