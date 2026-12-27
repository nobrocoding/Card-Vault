package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CardVisibilityConfig
import com.example.model.CreditCard
import com.example.model.PassBarcodeFormat
import com.example.model.PassCategory
import com.example.model.PassColorTheme
import com.example.model.PassDateHelper
import com.example.model.VaultPass
import com.example.security.CryptoManager
import com.example.widget.CardVaultWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class CardRepository(private val context: Context) {
    private val database = AppDatabase.getInstance(context)
    private val cardDao = database.cardDao()
    private val passDao = database.passDao()
    private val prefs: SharedPreferences = context.getSharedPreferences("cardvault_backup_store", Context.MODE_PRIVATE)

    companion object {
        private const val PREF_JSON_BACKUP = "vault_cards_json_backup"
        private const val PREF_PASSES_JSON_BACKUP = "vault_passes_json_backup"
        private const val PREF_HAS_SEEDED = "vault_has_seeded_once"
        private const val PREF_AUTO_LOCK_TIMEOUT = "vault_auto_lock_timeout"
        private const val PREF_COMMON_NAMES = "vault_common_cardholder_names"
        private const val PREF_THEME_MODE = "vault_theme_mode"
        private const val PREF_HAS_COMPLETED_TOUR = "has_completed_tour"
        private const val PREF_QUICK_PREVIEW_DELAY = "vault_quick_preview_delay"
        private const val PREF_QUICK_PREVIEW_STAY_OPEN = "vault_quick_preview_stay_open"
        private const val PREF_QUICK_PREVIEW_STAY_DURATION = "vault_quick_preview_stay_duration"
        private const val PREF_HAPTICS_ENABLED = "vault_haptics_enabled"
        private const val PREF_CLIPBOARD_CLEAR_TIMEOUT = "vault_clipboard_clear_timeout"
        private const val PREF_SCREENSHOT_PROTECTION = "vault_screenshot_protection"
        private const val PREF_AUTO_DELETE_EXPIRED_PASSES = "vault_auto_delete_expired_passes"
        private const val PREF_HAS_SEEDED_DEMO_PASS = "vault_has_seeded_demo_pass_v1"
        private const val PREF_SHOW_NETWORK_LOGO = "vault_show_network_logo"
        private const val PREF_SHOW_BANK_LOGO = "vault_show_bank_logo"
        private const val PREF_SHOW_CONTACTLESS = "vault_show_contactless"
        private const val PREF_SHOW_CARD_TYPE = "vault_show_card_type"
        private const val PREF_SHOW_NICKNAME = "vault_show_nickname"
        private const val PREF_SHOW_CARD_NUMBER = "vault_show_card_number"
        private const val PREF_SHOW_HOLDER_NAME = "vault_show_holder_name"
        private const val PREF_SHOW_EXPIRY_DATE = "vault_show_expiry_date"
        private const val PREF_DISMISSED_BANK_LOGO_PROMPT_IDS = "vault_dismissed_bank_logo_prompt_card_ids"
        private const val PREF_DEMO_BACKFILL_VERSION = "vault_demo_backfill_version"
        private const val CURRENT_DEMO_BACKFILL_VERSION = 7

        const val DEMO_CARD_NUMBER = "0000000000000000"
        const val DEMO_HOLDER_NAME = "Card Vault"
        const val DEMO_EXPIRY_DATE = "xx/xx"
        const val DEMO_CVV = "000"

        const val DEMO_PASS_TITLE = "Demo Event Ticket"
        const val DEMO_PASS_ISSUER = "CardVault Sample • Seat A1"
        const val DEMO_PASS_CODE = "CARDVAULT-DEMO-TICKET-2026"

        // Legacy demo card numbers previously seeded by CardVault (strictly non-real demo samples).
        private val LEGACY_DEMO_NUMBERS = setOf(
            "4111222233335621",
            "5241893411206432",
            "378282246313216",
            "607182390145678"
        )

        // Legacy and current core signatures (cleanNumber|expiry|cvv) of the 4 system-seeded demo cards.
        // Used strictly during upgrade backfill and internal backup recovery — never on user save or JSON import.
        private val BUILT_IN_DEMO_CORE_SIGNATURES = setOf(
            "4111222233335621|12/28|842",
            "5241893411206432|07/29|319",
            "378282246313216|04/27|9051",
            "607182390145678|09/26|461",
            "$DEMO_CARD_NUMBER|$DEMO_EXPIRY_DATE|$DEMO_CVV"
        )

        private val BUILT_IN_DEMO_NICKNAMES = setOf(
            "personal",
            "daily expenses",
            "business obsidian",
            "travel rewards"
        )

        private val BUILT_IN_DEMO_BANKS_BY_NICKNAME = mapOf(
            "personal" to "Chase",
            "daily expenses" to "HDFC Bank",
            "business obsidian" to "Barclays",
            "travel rewards" to "State Bank"
        )

        private val BUILT_IN_DEMO_METADATA_TRIPLETS = setOf(
            "personal|12/28",
            "daily expenses|07/29",
            "business obsidian|04/27",
            "travel rewards|09/26",
            "personal|$DEMO_EXPIRY_DATE",
            "daily expenses|$DEMO_EXPIRY_DATE",
            "business obsidian|$DEMO_EXPIRY_DATE",
            "travel rewards|$DEMO_EXPIRY_DATE"
        )

        private fun matchesBuiltInDemoCard(
            rawNumber: String,
            expiryDate: String,
            cvv: String,
            holderName: String,
            nickname: String,
            bankName: String = ""
        ): Boolean {
            val digits = rawNumber.filter { it.isDigit() }
            val lowerExpiry = expiryDate.trim().lowercase()
            val trimmedHolder = holderName.trim()
            val lowerNickname = nickname.trim().lowercase()
            val lowerBank = bankName.trim().lowercase()
            val isDefaultHolder = trimmedHolder.equals("ALEX JOHNSON", ignoreCase = true) ||
                trimmedHolder.equals("JHON DOE", ignoreCase = true) ||
                trimmedHolder.equals("JOHN DOE", ignoreCase = true) ||
                trimmedHolder.equals(DEMO_HOLDER_NAME, ignoreCase = true)

            // 1. Direct match on any of the 4 legacy seeded fake card numbers
            if (digits in LEGACY_DEMO_NUMBERS) return true

            // 2. Match on canonical current or legacy signature (number|expiry|cvv)
            val coreSig = "$digits|$lowerExpiry|${cvv.trim()}"
            if (coreSig in BUILT_IN_DEMO_CORE_SIGNATURES) return true

            // 3. Match on any legacy/current default demo holder + built-in demo nickname
            if (isDefaultHolder && lowerNickname in BUILT_IN_DEMO_NICKNAMES) return true

            // 4. Fallback match by built-in demo nickname + expiry + expected bank (handles corrupted ciphertext or edited holder)
            val expectedBank = BUILT_IN_DEMO_BANKS_BY_NICKNAME[lowerNickname]?.lowercase()
            if (expectedBank != null &&
                "$lowerNickname|$lowerExpiry" in BUILT_IN_DEMO_METADATA_TRIPLETS &&
                (lowerBank.isEmpty() || lowerBank == expectedBank)
            ) {
                return true
            }

            return false
        }
    }

    init {
        CryptoManager.initialize(context)
    }

    val cards: Flow<List<CreditCard>> = cardDao.getAllCards()
        .map { entities ->
            val domainCards = entities.map { entity ->
                val decryptedNumber = CryptoManager.decrypt(entity.encryptedNumber)
                val decryptedCvv = CryptoManager.decrypt(entity.encryptedCvv)
                val detectedOrSavedNetwork = if (entity.network.isNotBlank()) {
                    CardNetwork.fromName(entity.network)
                } else {
                    CardNetwork.detect(decryptedNumber)
                }

                CreditCard(
                    id = entity.id,
                    nickname = entity.nickname,
                    bankName = entity.bankName,
                    holderName = entity.holderName,
                    rawNumber = decryptedNumber,
                    expiryDate = entity.expiryDate,
                    cvv = decryptedCvv,
                    colorTheme = CardColorTheme.fromName(entity.colorTheme),
                    network = detectedOrSavedNetwork,
                    cardType = CardType.fromName(entity.cardType),
                    isVirtual = entity.isVirtual,
                    isDemo = entity.isDemo,
                    isPinned = entity.isPinned,
                    tag = entity.tag,
                    billingDay = entity.billingDay?.takeIf { it in 1..31 },
                    creditLimit = entity.creditLimit,
                    bankId = entity.bankId,
                    customImagePath = entity.customImagePath,
                    blurRadius = entity.blurRadius,
                    createdAt = entity.createdAt
                )
            }
            // Automatically keep backup snapshot updated in SharedPreferences
            if (domainCards.isNotEmpty()) {
                saveCardsToBackupPrefs(domainCards)
            }
            domainCards
        }
        .flowOn(Dispatchers.IO)

    val passes: Flow<List<VaultPass>> = passDao.getAllPasses()
        .map { entities ->
            val domainPasses = entities.map { entity -> mapPassEntityToDomain(entity) }
            if (domainPasses.isNotEmpty()) {
                savePassesToBackupPrefs(domainPasses)
            }
            domainPasses
        }
        .flowOn(Dispatchers.IO)

    private fun mapPassEntityToDomain(entity: PassEntity): VaultPass {
        return VaultPass(
            id = entity.id,
            title = entity.title,
            issuer = entity.issuer,
            category = PassCategory.fromId(entity.category),
            codeValue = CryptoManager.decrypt(entity.encryptedCodeValue),
            barcodeFormat = PassBarcodeFormat.fromId(entity.barcodeFormat),
            eventDate = entity.eventDate,
            autoDeleteDate = entity.autoDeleteDate,
            colorTheme = PassColorTheme.fromName(entity.colorTheme),
            isPinned = entity.isPinned,
            isDemo = entity.isDemo,
            createdAt = entity.createdAt
        )
    }

    suspend fun getPassesSnapshot(): List<VaultPass> = withContext(Dispatchers.IO) {
        passDao.getPassesList().map { mapPassEntityToDomain(it) }
    }

    suspend fun savePass(pass: VaultPass): Long = withContext(Dispatchers.IO) {
        // Demo passes are read-only templates and cannot be edited by the user
        if (pass.id != 0L && passDao.getPassById(pass.id)?.isDemo == true) {
            return@withContext pass.id
        }
        val entity = PassEntity(
            id = pass.id,
            title = pass.cleanTitle,
            issuer = pass.cleanIssuer,
            category = pass.category.id,
            encryptedCodeValue = CryptoManager.encrypt(pass.cleanCode),
            barcodeFormat = pass.barcodeFormat.id,
            eventDate = pass.cleanEventDate,
            autoDeleteDate = pass.cleanAutoDeleteDate,
            colorTheme = pass.colorTheme.name,
            isPinned = pass.isPinned,
            isDemo = false,
            createdAt = if (pass.createdAt == 0L) System.currentTimeMillis() else pass.createdAt
        )
        val id = if (pass.id == 0L) {
            passDao.insertPass(entity)
        } else {
            passDao.updatePass(entity)
            pass.id
        }
        syncCurrentPassesToBackup()
        id
    }

    suspend fun seedDemoPassIfNeeded() = withContext(Dispatchers.IO) {
        if (prefs.getBoolean(PREF_HAS_SEEDED_DEMO_PASS, false)) return@withContext
        val existing = passDao.getPassesList()
        val hasDemoAlready = existing.any { it.isDemo }
        if (!hasDemoAlready) {
            val demoPass = PassEntity(
                title = DEMO_PASS_TITLE,
                issuer = DEMO_PASS_ISSUER,
                category = PassCategory.MOVIE_TICKET.id,
                encryptedCodeValue = CryptoManager.encrypt(DEMO_PASS_CODE),
                barcodeFormat = PassBarcodeFormat.QR_CODE.id,
                eventDate = "",
                autoDeleteDate = "",
                colorTheme = PassColorTheme.TICKET_AMBER.name,
                isPinned = false,
                isDemo = true,
                createdAt = System.currentTimeMillis()
            )
            passDao.insertPass(demoPass)
            syncCurrentPassesToBackup()
        }
        prefs.edit { putBoolean(PREF_HAS_SEEDED_DEMO_PASS, true) }
    }

    suspend fun setPassPinned(id: Long, isPinned: Boolean) = withContext(Dispatchers.IO) {
        passDao.updatePinned(id = id, isPinned = isPinned)
        syncCurrentPassesToBackup()
    }

    suspend fun deletePass(id: Long) = withContext(Dispatchers.IO) {
        passDao.deletePassById(id)
        syncCurrentPassesToBackup()
    }

    suspend fun deleteAllPasses() = withContext(Dispatchers.IO) {
        passDao.deleteAllPasses()
        prefs.edit { remove(PREF_PASSES_JSON_BACKUP) }
    }

    /**
     * Deletes any passes/tickets whose auto-delete date is today or earlier,
     * provided the user has "Auto-Delete Expired Passes" enabled in Settings.
     */
    suspend fun purgeExpiredPassesIfEnabled(todayIso: String = PassDateHelper.currentIsoDate()): Int =
        withContext(Dispatchers.IO) {
            if (!isAutoDeleteExpiredPassesEnabled()) return@withContext 0
            val existing = passDao.getPassesList()
            var removed = 0
            existing.forEach { entity ->
                if (!entity.isDemo && PassDateHelper.isDueForAutoDelete(entity.autoDeleteDate, todayIso)) {
                    passDao.deletePassById(entity.id)
                    removed++
                }
            }
            if (removed > 0) {
                syncCurrentPassesToBackup()
            }
            removed
        }

    private fun savePassesToBackupPrefs(passesList: List<VaultPass>) {
        try {
            val array = JSONArray()
            passesList.forEach { array.put(passToJsonObject(it)) }
            prefs.edit { putString(PREF_PASSES_JSON_BACKUP, array.toString()) }
        } catch (_: Exception) {}
    }

    private suspend fun syncCurrentPassesToBackup() {
        try {
            val current = passDao.getPassesList().map { mapPassEntityToDomain(it) }
            if (current.isEmpty()) {
                prefs.edit { remove(PREF_PASSES_JSON_BACKUP) }
            } else {
                savePassesToBackupPrefs(current)
            }
        } catch (_: Exception) {}
    }

    data class VaultImportSummary(
        val cardsImported: Int = 0,
        val passesImported: Int = 0
    ) {
        val totalImported: Int get() = cardsImported + passesImported

        fun formatStatusMessage(): String {
            return when {
                cardsImported > 0 && passesImported > 0 ->
                    "Imported $cardsImported card${if (cardsImported == 1) "" else "s"} and $passesImported pass${if (passesImported == 1) "" else "es"} into your vault!"
                cardsImported > 0 ->
                    "Successfully imported $cardsImported card${if (cardsImported == 1) "" else "s"} into your vault!"
                passesImported > 0 ->
                    "Successfully imported $passesImported pass${if (passesImported == 1) "" else "es"} into your vault!"
                else ->
                    "All items in this backup are already in your vault."
            }
        }

        fun formatShortToast(): String {
            return when {
                cardsImported > 0 && passesImported > 0 ->
                    "Imported $cardsImported cards & $passesImported passes"
                cardsImported > 0 ->
                    "Imported $cardsImported card${if (cardsImported == 1) "" else "s"}"
                passesImported > 0 ->
                    "Imported $passesImported pass${if (passesImported == 1) "" else "es"}"
                else ->
                    "No new items (already in vault)"
            }
        }
    }

    private fun passToJsonObject(pass: VaultPass): JSONObject {
        return JSONObject().apply {
            put("title", pass.cleanTitle)
            put("issuer", pass.cleanIssuer)
            put("category", pass.category.id)
            put("code", pass.cleanCode)
            put("barcodeFormat", pass.barcodeFormat.id)
            put("passTheme", pass.colorTheme.name)
            if (pass.cleanEventDate.isNotEmpty()) put("expiryDate", pass.cleanEventDate)
            if (pass.cleanAutoDeleteDate.isNotEmpty()) put("autoDeleteDate", pass.cleanAutoDeleteDate)
            put("isPinned", pass.isPinned)
            if (pass.isDemo) put("isDemo", true)
            put("createdAt", pass.createdAt)
        }
    }

    private fun parsePassEntityFromJson(obj: JSONObject, allowDemoFlag: Boolean = false): PassEntity? {
        val title = obj.optString("title", "").trim()
        val codeValue = obj.optString("code", "").ifBlank {
            obj.optString("codeValue", "")
        }.trim()
        if (title.isEmpty() || codeValue.isEmpty()) return null
        val expiryOrEventDate = obj.optString("expiryDate", "").ifBlank {
            obj.optString("eventDate", "")
        }.trim()
        val autoDelete = obj.optString("autoDeleteDate", "").trim()
        val rawTheme = obj.optString("passTheme", "").ifBlank {
            obj.optString("colorTheme", "")
        }.trim()
        val rawCategory = obj.optString("category", "LOYALTY").trim()
        val rawFormat = obj.optString("barcodeFormat", "QR_CODE").trim()
        return PassEntity(
            title = title,
            issuer = obj.optString("issuer", "").trim(),
            category = PassCategory.fromId(rawCategory).id,
            encryptedCodeValue = CryptoManager.encrypt(codeValue),
            barcodeFormat = PassBarcodeFormat.fromId(rawFormat).id,
            eventDate = expiryOrEventDate,
            autoDeleteDate = if (PassDateHelper.isValidIsoDate(autoDelete)) autoDelete else "",
            colorTheme = PassColorTheme.resolveFromBackup(rawTheme).name,
            isPinned = obj.optBoolean("isPinned", false),
            isDemo = allowDemoFlag && obj.optBoolean("isDemo", false),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    suspend fun getCardsSnapshot(): List<CreditCard> = withContext(Dispatchers.IO) {
        cardDao.getCardsList().map { entity ->
            val decryptedNumber = CryptoManager.decrypt(entity.encryptedNumber)
            val decryptedCvv = CryptoManager.decrypt(entity.encryptedCvv)
            val detectedOrSavedNetwork = if (entity.network.isNotBlank()) {
                CardNetwork.fromName(entity.network)
            } else {
                CardNetwork.detect(decryptedNumber)
            }
            CreditCard(
                id = entity.id,
                nickname = entity.nickname,
                bankName = entity.bankName,
                holderName = entity.holderName,
                rawNumber = decryptedNumber,
                expiryDate = entity.expiryDate,
                cvv = decryptedCvv,
                colorTheme = CardColorTheme.fromName(entity.colorTheme),
                network = detectedOrSavedNetwork,
                cardType = CardType.fromName(entity.cardType),
                isVirtual = entity.isVirtual,
                isDemo = entity.isDemo,
                isPinned = entity.isPinned,
                tag = entity.tag,
                billingDay = entity.billingDay?.takeIf { it in 1..31 },
                creditLimit = entity.creditLimit,
                bankId = entity.bankId,
                customImagePath = entity.customImagePath,
                blurRadius = entity.blurRadius,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun saveCard(card: CreditCard): Long = withContext(Dispatchers.IO) {
        // Demo cards are read-only templates and cannot be edited by the user
        if (card.id != 0L && cardDao.getCardById(card.id)?.isDemo == true) {
            return@withContext card.id
        }
        val encryptedNum = CryptoManager.encrypt(card.cleanNumber)
        val encryptedCvv = CryptoManager.encrypt(card.cvv)
        val preservedIsDemo = false
        val entity = CardEntity(
            id = card.id,
            nickname = card.nickname,
            bankName = card.bankName.trim(),
            holderName = card.holderName,
            encryptedNumber = encryptedNum,
            expiryDate = card.expiryDate,
            encryptedCvv = encryptedCvv,
            colorTheme = card.colorTheme.name,
            network = card.network.name,
            cardType = card.cardType.name,
            isVirtual = card.isVirtual,
            isDemo = preservedIsDemo,
            isPinned = card.isPinned,
            tag = card.tag.trim(),
            billingDay = card.normalizedBillingDay,
            creditLimit = card.normalizedCreditLimit,
            bankId = card.bankId.trim(),
            customImagePath = card.customImagePath.trim(),
            blurRadius = card.normalizedBlurRadius,
            createdAt = if (card.createdAt == 0L) System.currentTimeMillis() else card.createdAt
        )
        val id = if (card.id == 0L) {
            cardDao.insertCard(entity)
        } else {
            cardDao.updateCard(entity)
            card.id
        }
        // Save to persistent backup & refresh Home Screen widget
        syncCurrentCardsToBackup()
        CardVaultWidgetUpdater.requestUpdate(context)
        id
    }

    suspend fun setCardPinned(id: Long, isPinned: Boolean) = withContext(Dispatchers.IO) {
        cardDao.updatePinned(id = id, isPinned = isPinned)
        syncCurrentCardsToBackup()
        CardVaultWidgetUpdater.requestUpdate(context)
    }

    suspend fun deleteCard(id: Long) = withContext(Dispatchers.IO) {
        cardDao.deleteCardById(id)
        if (cardDao.getCount() == 0) {
            prefs.edit {
                remove(PREF_JSON_BACKUP)
                putBoolean(PREF_HAS_SEEDED, true)
            }
        } else {
            syncCurrentCardsToBackup()
        }
        CardVaultWidgetUpdater.requestUpdate(context)
    }

    suspend fun deleteAllCards() = withContext(Dispatchers.IO) {
        cardDao.deleteAllCards()
        prefs.edit {
            remove(PREF_JSON_BACKUP)
            putBoolean(PREF_HAS_SEEDED, true)
        }
        CardVaultWidgetUpdater.requestUpdate(context)
    }

    /**
     * Called on startup.
     * 1. If database has existing cards, keep them untouched.
     * 2. If database is empty, check if we have a persistent backup from prior sessions/updates to restore!
     * 3. Only if completely first launch ever (never seeded and no backup), seed the demo cards.
     */
    suspend fun seedInitialCardsIfEmpty() = withContext(Dispatchers.IO) {
        val count = cardDao.getCount()
        if (count > 0) {
            // Backfill isDemo = true on pre-existing default demo cards after app updates
            backfillPreV4DemoFlagsIfNeeded()
            prefs.edit().putBoolean(PREF_HAS_SEEDED, true).apply()
            return@withContext
        }

        // Try restoring from persistent backup snapshot first
        val restored = restoreFromBackup()
        if (restored > 0) {
            backfillPreV4DemoFlagsIfNeeded()
            prefs.edit().putBoolean(PREF_HAS_SEEDED, true).apply()
            return@withContext
        }

        // Only seed on genuine first-time installation
        val hasSeededBefore = prefs.getBoolean(PREF_HAS_SEEDED, false)
        if (hasSeededBefore) {
            // User previously cleared or had cards; do not re-add sample cards
            return@withContext
        }

        val initialCards = listOf(
            CreditCard(
                nickname = "Personal",
                bankName = "Chase",
                holderName = DEMO_HOLDER_NAME,
                rawNumber = DEMO_CARD_NUMBER,
                expiryDate = DEMO_EXPIRY_DATE,
                cvv = DEMO_CVV,
                colorTheme = CardColorTheme.BLUE,
                network = CardNetwork.VISA,
                cardType = CardType.CREDIT,
                isVirtual = false,
                tag = "Personal"
            ),
            CreditCard(
                nickname = "Daily Expenses",
                bankName = "HDFC Bank",
                holderName = DEMO_HOLDER_NAME,
                rawNumber = DEMO_CARD_NUMBER,
                expiryDate = DEMO_EXPIRY_DATE,
                cvv = DEMO_CVV,
                colorTheme = CardColorTheme.ORANGE,
                network = CardNetwork.MASTERCARD,
                cardType = CardType.DEBIT,
                isVirtual = false,
                tag = "Shopping"
            ),
            CreditCard(
                nickname = "Business Obsidian",
                bankName = "Barclays",
                holderName = DEMO_HOLDER_NAME,
                rawNumber = DEMO_CARD_NUMBER,
                expiryDate = DEMO_EXPIRY_DATE,
                cvv = DEMO_CVV,
                colorTheme = CardColorTheme.DARK_SLATE,
                network = CardNetwork.AMERICAN_EXPRESS,
                cardType = CardType.CREDIT,
                isVirtual = false,
                tag = "Business"
            ),
            CreditCard(
                nickname = "Travel Rewards",
                bankName = "State Bank",
                holderName = DEMO_HOLDER_NAME,
                rawNumber = DEMO_CARD_NUMBER,
                expiryDate = DEMO_EXPIRY_DATE,
                cvv = DEMO_CVV,
                colorTheme = CardColorTheme.PATTERNED,
                network = CardNetwork.RUPAY,
                cardType = CardType.DEBIT,
                isVirtual = false,
                tag = "Travel"
            )
        )

        initialCards.forEach { card ->
            val entity = CardEntity(
                nickname = card.nickname,
                bankName = card.bankName,
                holderName = card.holderName,
                encryptedNumber = CryptoManager.encrypt(card.cleanNumber),
                expiryDate = card.expiryDate,
                encryptedCvv = CryptoManager.encrypt(card.cvv),
                colorTheme = card.colorTheme.name,
                network = card.network.name,
                cardType = card.cardType.name,
                isVirtual = card.isVirtual,
                isDemo = true,
                isPinned = card.isPinned,
                tag = card.tag,
                createdAt = System.currentTimeMillis()
            )
            cardDao.insertCard(entity)
        }
        prefs.edit {
            putBoolean(PREF_HAS_SEEDED, true)
            putInt(PREF_DEMO_BACKFILL_VERSION, CURRENT_DEMO_BACKFILL_VERSION)
        }
        syncCurrentCardsToBackup()
    }

    private suspend fun backfillPreV4DemoFlagsIfNeeded() {
        val migratedVersion = prefs.getInt(PREF_DEMO_BACKFILL_VERSION, 0)
        if (migratedVersion >= CURRENT_DEMO_BACKFILL_VERSION) return
        try {
            val existing = cardDao.getCardsList()
            var updatedAny = false
            existing.forEach { entity ->
                val decryptedNum = CryptoManager.decrypt(entity.encryptedNumber)
                val decryptedCvv = CryptoManager.decrypt(entity.encryptedCvv)
                val isBuiltInDemo = entity.isDemo || matchesBuiltInDemoCard(
                    rawNumber = decryptedNum,
                    expiryDate = entity.expiryDate,
                    cvv = decryptedCvv,
                    holderName = entity.holderName,
                    nickname = entity.nickname,
                    bankName = entity.bankName
                )
                if (isBuiltInDemo) {
                    val resolvedBankName = entity.bankName.trim().ifEmpty {
                        BUILT_IN_DEMO_BANKS_BY_NICKNAME[entity.nickname.trim().lowercase()].orEmpty()
                    }
                    val needsUpdate = !entity.isDemo ||
                        decryptedNum != DEMO_CARD_NUMBER ||
                        decryptedCvv != DEMO_CVV ||
                        entity.holderName != DEMO_HOLDER_NAME ||
                        entity.expiryDate != DEMO_EXPIRY_DATE ||
                        entity.bankName != resolvedBankName

                    if (needsUpdate) {
                        val updatedEntity = entity.copy(
                            bankName = resolvedBankName,
                            holderName = DEMO_HOLDER_NAME,
                            encryptedNumber = CryptoManager.encrypt(DEMO_CARD_NUMBER),
                            expiryDate = DEMO_EXPIRY_DATE,
                            encryptedCvv = CryptoManager.encrypt(DEMO_CVV),
                            isDemo = true
                        )
                        cardDao.updateCard(updatedEntity)
                        updatedAny = true
                    }
                }
            }
            if (updatedAny) {
                syncCurrentCardsToBackup()
            }
            prefs.edit { putInt(PREF_DEMO_BACKFILL_VERSION, CURRENT_DEMO_BACKFILL_VERSION) }
        } catch (_: Exception) {
            // Leave backfill version unchanged so it retries on next launch if DB/crypto threw transiently
        }
    }

    private fun saveCardsToBackupPrefs(cards: List<CreditCard>) {
        try {
            val jsonArray = JSONArray()
            cards.forEach { card ->
                val obj = JSONObject().apply {
                    put("nickname", card.nickname)
                    put("bankName", card.bankName)
                    put("holderName", card.holderName)
                    put("rawNumber", card.cleanNumber)
                    put("expiryDate", card.expiryDate)
                    put("cvv", card.cvv)
                    put("colorTheme", card.colorTheme.name)
                    put("cardDesign", buildCardDesignJson(card.colorTheme))
                    put("network", card.network.name)
                    put("cardType", card.cardType.name)
                    put("isVirtual", card.isVirtual)
                    put("isDemo", card.isDemo)
                    put("isPinned", card.isPinned)
                    put("tag", card.normalizedTag)
                    card.normalizedBillingDay?.let { put("billingDay", it) }
                    if (card.normalizedCreditLimit.isNotEmpty()) {
                        put("creditLimit", card.normalizedCreditLimit)
                    }
                    if (card.bankId.isNotBlank()) put("bankId", card.bankId.trim())
                    if (card.customImagePath.isNotBlank()) put("customImagePath", card.customImagePath.trim())
                    if (card.normalizedBlurRadius > 0f) put("blurRadius", card.normalizedBlurRadius.toDouble())
                    put("createdAt", card.createdAt)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString(PREF_JSON_BACKUP, jsonArray.toString()).apply()
        } catch (_: Exception) {}
    }

    private suspend fun syncCurrentCardsToBackup() {
        try {
            val currentEntities = cardDao.getCardsList()
            val domainCards = currentEntities.map { entity ->
                val decryptedNumber = CryptoManager.decrypt(entity.encryptedNumber)
                val decryptedCvv = CryptoManager.decrypt(entity.encryptedCvv)
                CreditCard(
                    id = entity.id,
                    nickname = entity.nickname,
                    bankName = entity.bankName,
                    holderName = entity.holderName,
                    rawNumber = decryptedNumber,
                    expiryDate = entity.expiryDate,
                    cvv = decryptedCvv,
                    colorTheme = CardColorTheme.fromName(entity.colorTheme),
                    network = if (entity.network.isNotBlank()) CardNetwork.fromName(entity.network) else CardNetwork.detect(decryptedNumber),
                    cardType = CardType.fromName(entity.cardType),
                    isVirtual = entity.isVirtual,
                    isDemo = entity.isDemo,
                    isPinned = entity.isPinned,
                    tag = entity.tag,
                    billingDay = entity.billingDay?.takeIf { it in 1..31 },
                    creditLimit = entity.creditLimit,
                    bankId = entity.bankId,
                    customImagePath = entity.customImagePath,
                    blurRadius = entity.blurRadius,
                    createdAt = entity.createdAt
                )
            }
            if (domainCards.isNotEmpty()) {
                saveCardsToBackupPrefs(domainCards)
            }
        } catch (_: Exception) {}
    }

    private suspend fun restoreFromBackup(): Int {
        val backupStr = prefs.getString(PREF_JSON_BACKUP, null) ?: return 0
        return try {
            val jsonArray = JSONArray(backupStr)
            var count = 0
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val nickname = obj.optString("nickname", "").trim()
                val rawBankName = obj.optString("bankName", "").trim()
                val holderName = obj.optString("holderName", "CARDHOLDER")
                val rawNumber = obj.optString("rawNumber", "")
                val expiryDate = obj.optString("expiryDate", "12/28")
                val cvv = obj.optString("cvv", "000")
                val isDemoRestored = obj.optBoolean("isDemo", false) ||
                    matchesBuiltInDemoCard(
                        rawNumber = rawNumber,
                        expiryDate = expiryDate,
                        cvv = cvv,
                        holderName = holderName,
                        nickname = nickname,
                        bankName = rawBankName
                    )
                val resolvedBankName = if (isDemoRestored) {
                    rawBankName.ifEmpty { BUILT_IN_DEMO_BANKS_BY_NICKNAME[nickname.lowercase()].orEmpty() }
                } else {
                    rawBankName
                }
                val entity = CardEntity(
                    nickname = nickname,
                    bankName = resolvedBankName,
                    holderName = if (isDemoRestored) DEMO_HOLDER_NAME else holderName,
                    encryptedNumber = CryptoManager.encrypt(if (isDemoRestored) DEMO_CARD_NUMBER else rawNumber),
                    expiryDate = if (isDemoRestored) DEMO_EXPIRY_DATE else expiryDate,
                    encryptedCvv = CryptoManager.encrypt(if (isDemoRestored) DEMO_CVV else cvv),
                    colorTheme = parseCardThemeFromJson(obj).name,
                    network = obj.optString("network", "VISA"),
                    cardType = obj.optString("cardType", "CREDIT"),
                    isVirtual = obj.optBoolean("isVirtual", false),
                    isDemo = isDemoRestored,
                    isPinned = obj.optBoolean("isPinned", false),
                    tag = obj.optString("tag", "").trim(),
                    billingDay = parseBillingDayFromJson(obj),
                    creditLimit = obj.optString("creditLimit", "").trim(),
                    bankId = obj.optString("bankId", "").trim(),
                    customImagePath = obj.optString("customImagePath", "").trim(),
                    blurRadius = obj.optDouble("blurRadius", 0.0).toFloat().coerceIn(0f, 24f),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                cardDao.insertCard(entity)
                count++
            }
            if (count > 0) {
                syncCurrentCardsToBackup()
            }
            count
        } catch (_: Exception) {
            0
        }
    }

    private fun buildCardDesignJson(theme: CardColorTheme): JSONObject {
        return JSONObject().apply {
            put("id", theme.name)
            put("title", theme.title)
            put("pattern", theme.pattern.name)
            put("patternName", theme.pattern.displayName)
            put("hexCode", theme.hexCode)
            put("isPatterned", theme.isPatterned)
        }
    }

    private fun parseCardThemeFromJson(obj: JSONObject): CardColorTheme {
        val designObj = obj.optJSONObject("cardDesign") ?: obj.optJSONObject("colorDesign")
        val designId = designObj?.optString("id", "")?.takeIf { it.isNotBlank() }
        val designTitle = designObj?.optString("title", "")?.takeIf { it.isNotBlank() }
        val designHex = designObj?.optString("hexCode", "")?.takeIf { it.isNotBlank() }
        val directTheme = obj.optString("colorTheme", "").takeIf { it.isNotBlank() }
            ?: obj.optString("colorDesign", "").takeIf { it.isNotBlank() && !it.trim().startsWith("{") }
            ?: obj.optString("cardDesign", "").takeIf { it.isNotBlank() && !it.trim().startsWith("{") }
        return CardColorTheme.resolveFromBackup(
            themeId = designId ?: directTheme,
            title = designTitle ?: obj.optString("colorThemeTitle", "").takeIf { it.isNotBlank() },
            hexCode = designHex ?: obj.optString("colorHex", "").takeIf { it.isNotBlank() }
        )
    }

    private fun parseBillingDayFromJson(obj: JSONObject): Int? {
        if (!obj.has("billingDay") || obj.isNull("billingDay")) return null
        val parsed = obj.optInt("billingDay", -1)
        return parsed.takeIf { it in 1..31 }
    }

    fun exportCardsToJson(
        cardsList: List<CreditCard>,
        passesList: List<VaultPass> = emptyList()
    ): String {
        val nonDemoPasses = passesList.filterNot { it.isDemo }
        val root = JSONObject()
        root.put("app", "CardVault")
        root.put("type", if (nonDemoPasses.isEmpty()) "cards" else "vault")
        root.put("version", 4)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("cardCount", cardsList.size)
        if (nonDemoPasses.isNotEmpty()) {
            root.put("passCount", nonDemoPasses.size)
        }

        val cardsArray = JSONArray()
        cardsList.forEach { card ->
            val cardObj = JSONObject().apply {
                put("nickname", card.nickname)
                put("bankName", card.bankName)
                put("bankId", card.bankId.trim())
                put("holderName", card.holderName)
                put("cardNumber", card.cleanNumber)
                put("expiryDate", card.expiryDate)
                put("cvv", card.cvv)
                put("colorTheme", card.colorTheme.name)
                put("cardDesign", buildCardDesignJson(card.colorTheme))
                put("network", card.network.name)
                put("cardType", card.cardType.name)
                put("isVirtual", card.isVirtual)
                put("isPinned", card.isPinned)
                put("tag", card.normalizedTag)
                card.normalizedBillingDay?.let { put("billingDay", it) }
                if (card.normalizedCreditLimit.isNotEmpty()) {
                    put("creditLimit", card.normalizedCreditLimit)
                }
                if (card.customImagePath.isNotBlank()) put("customImagePath", card.customImagePath.trim())
                if (card.normalizedBlurRadius > 0f) put("blurRadius", card.normalizedBlurRadius.toDouble())
                put("createdAt", card.createdAt)
            }
            cardsArray.put(cardObj)
        }
        root.put("cards", cardsArray)

        if (nonDemoPasses.isNotEmpty()) {
            val passesArray = JSONArray()
            nonDemoPasses.forEach { pass -> passesArray.put(passToJsonObject(pass)) }
            root.put("passes", passesArray)
        }
        return root.toString(2)
    }

    fun exportPassesToJson(passesList: List<VaultPass>): String {
        val nonDemoPasses = passesList.filterNot { it.isDemo }
        val root = JSONObject()
        root.put("app", "CardVault")
        root.put("type", "passes")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("passCount", nonDemoPasses.size)

        val passesArray = JSONArray()
        nonDemoPasses.forEach { pass ->
            passesArray.put(passToJsonObject(pass))
        }
        root.put("passes", passesArray)
        return root.toString(2)
    }

    suspend fun importCardsFromJson(jsonString: String): Result<Int> {
        return importVaultFromJson(jsonString).map { it.totalImported }
    }

    suspend fun importVaultFromJson(jsonString: String): Result<VaultImportSummary> = withContext(Dispatchers.IO) {
        try {
            val trimmed = jsonString.removePrefix("\uFEFF").trim()
            if (trimmed.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("File is empty."))
            }

            var cardsArray: JSONArray? = null
            var passesArray: JSONArray? = null

            when {
                trimmed.startsWith("{") -> {
                    val root = JSONObject(trimmed)
                    if (root.has("cards") && !root.isNull("cards")) {
                        cardsArray = root.optJSONArray("cards")
                    }
                    if (root.has("passes") && !root.isNull("passes")) {
                        passesArray = root.optJSONArray("passes")
                    }
                    if (cardsArray == null && passesArray == null) {
                        return@withContext Result.failure(
                            IllegalArgumentException("Invalid JSON format: missing 'cards' or 'passes' list.")
                        )
                    }
                }
                trimmed.startsWith("[") -> {
                    val rawArray = JSONArray(trimmed)
                    val detectedCards = JSONArray()
                    val detectedPasses = JSONArray()
                    for (i in 0 until rawArray.length()) {
                        val obj = rawArray.optJSONObject(i) ?: continue
                        val hasCardNumber = obj.has("cardNumber") || obj.has("rawNumber")
                        val hasPassCode = obj.has("code") || obj.has("codeValue")
                        if (hasPassCode && !hasCardNumber) {
                            detectedPasses.put(obj)
                        } else if (hasCardNumber) {
                            detectedCards.put(obj)
                        }
                    }
                    if (detectedCards.length() > 0) cardsArray = detectedCards
                    if (detectedPasses.length() > 0) passesArray = detectedPasses
                }
                else -> {
                    return@withContext Result.failure(
                        IllegalArgumentException("Invalid format. Please choose a valid CardVault JSON backup.")
                    )
                }
            }

            val totalEntries = (cardsArray?.length() ?: 0) + (passesArray?.length() ?: 0)
            if (totalEntries == 0) {
                return@withContext Result.failure(
                    IllegalArgumentException("No cards or passes found in the JSON file.")
                )
            }

            var cardsImported = 0
            if (cardsArray != null && cardsArray.length() > 0) {
                val existingEntities = cardDao.getCardsList()
                val existingNumbers = existingEntities.map {
                    try {
                        CryptoManager.decrypt(it.encryptedNumber)
                    } catch (_: Exception) {
                        ""
                    }
                }.filter { it.isNotEmpty() }.toMutableSet()

                for (i in 0 until cardsArray.length()) {
                    val obj = cardsArray.optJSONObject(i) ?: continue
                    val rawNum = obj.optString("cardNumber", "").ifEmpty {
                        obj.optString("rawNumber", "")
                    }.filter { it.isDigit() }

                    if (rawNum.isEmpty()) continue

                    // Check duplicate by raw number
                    if (!existingNumbers.add(rawNum)) continue

                    val nickname = obj.optString("nickname", "").trim()
                    val bankName = obj.optString("bankName", "").trim()
                    val holderName = obj.optString("holderName", "CARDHOLDER").trim().ifEmpty { "CARDHOLDER" }
                    val expiryDate = obj.optString("expiryDate", "12/28").trim()
                    val cvv = obj.optString("cvv", "000").trim()
                    val resolvedColorTheme = parseCardThemeFromJson(obj)
                    val rawNetwork = obj.optString("network", "").trim()
                    val networkName = if (rawNetwork.isNotEmpty()) {
                        CardNetwork.fromName(rawNetwork).name
                    } else {
                        CardNetwork.detect(rawNum).name
                    }
                    val cardTypeName = CardType.fromName(obj.optString("cardType", "CREDIT")).name
                    val isVirtual = obj.optBoolean("isVirtual", false)
                    val isPinned = obj.optBoolean("isPinned", false)
                    val tag = obj.optString("tag", "").trim()
                    val billingDay = parseBillingDayFromJson(obj)
                    val creditLimit = obj.optString("creditLimit", "").trim().take(32)
                    val bankId = obj.optString("bankId", "").trim()
                    val customImagePath = obj.optString("customImagePath", "").trim()
                    val blurRadius = obj.optDouble("blurRadius", 0.0).toFloat().coerceIn(0f, 24f)
                    val createdAt = obj.optLong("createdAt", System.currentTimeMillis())

                    val entity = CardEntity(
                        nickname = nickname,
                        bankName = bankName,
                        holderName = holderName,
                        encryptedNumber = CryptoManager.encrypt(rawNum),
                        expiryDate = expiryDate,
                        encryptedCvv = CryptoManager.encrypt(cvv),
                        colorTheme = resolvedColorTheme.name,
                        network = networkName,
                        cardType = cardTypeName,
                        isVirtual = isVirtual,
                        // Imported cards can never receive the system-only demo tag
                        isDemo = false,
                        isPinned = isPinned,
                        tag = tag,
                        billingDay = billingDay,
                        creditLimit = creditLimit,
                        bankId = bankId,
                        customImagePath = customImagePath,
                        blurRadius = blurRadius,
                        createdAt = createdAt
                    )
                    cardDao.insertCard(entity)
                    cardsImported++
                }

                if (cardsImported > 0) {
                    syncCurrentCardsToBackup()
                    CardVaultWidgetUpdater.requestUpdate(context)
                }
            }

            var passesImported = 0
            if (passesArray != null && passesArray.length() > 0) {
                val existingPassKeys = passDao.getPassesList().map {
                    val decrypted = try {
                        CryptoManager.decrypt(it.encryptedCodeValue).trim()
                    } catch (_: Exception) {
                        ""
                    }
                    "${it.title.trim().lowercase()}|$decrypted|${it.barcodeFormat}"
                }.toMutableSet()

                for (i in 0 until passesArray.length()) {
                    val passObj = passesArray.optJSONObject(i) ?: continue
                    if (passObj.optBoolean("isDemo", false)) continue
                    val passEntity = parsePassEntityFromJson(passObj, allowDemoFlag = false) ?: continue
                    val decryptedCode = CryptoManager.decrypt(passEntity.encryptedCodeValue).trim()
                    val key = "${passEntity.title.trim().lowercase()}|$decryptedCode|${passEntity.barcodeFormat}"
                    if (existingPassKeys.add(key)) {
                        passDao.insertPass(passEntity)
                        passesImported++
                    }
                }
                if (passesImported > 0) {
                    syncCurrentPassesToBackup()
                }
            }

            Result.success(VaultImportSummary(cardsImported = cardsImported, passesImported = passesImported))
        } catch (e: Exception) {
            Result.failure(
                IllegalArgumentException(e.message ?: "Could not parse JSON backup file.")
            )
        }
    }

    fun getAutoLockTimeoutId(): String {
        return prefs.getString(PREF_AUTO_LOCK_TIMEOUT, "INSTANT") ?: "INSTANT"
    }

    fun setAutoLockTimeoutId(id: String) {
        prefs.edit { putString(PREF_AUTO_LOCK_TIMEOUT, id) }
    }

    fun getCommonNames(): List<String> {
        val raw = prefs.getString(PREF_COMMON_NAMES, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optString(i, "").trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCommonNames(names: List<String>) {
        val array = JSONArray()
        names.forEach { array.put(it) }
        prefs.edit { putString(PREF_COMMON_NAMES, array.toString()) }
    }

    fun getThemeModeId(): String {
        return prefs.getString(PREF_THEME_MODE, "SYSTEM") ?: "SYSTEM"
    }

    fun setThemeModeId(id: String) {
        prefs.edit { putString(PREF_THEME_MODE, id) }
    }

    fun hasCompletedTour(): Boolean {
        return prefs.getBoolean(PREF_HAS_COMPLETED_TOUR, false)
    }

    fun setHasCompletedTour(completed: Boolean) {
        prefs.edit { putBoolean(PREF_HAS_COMPLETED_TOUR, completed) }
    }

    fun getQuickPreviewDelayId(): String {
        return prefs.getString(PREF_QUICK_PREVIEW_DELAY, "0_5_SEC") ?: "0_5_SEC"
    }

    fun setQuickPreviewDelayId(id: String) {
        prefs.edit { putString(PREF_QUICK_PREVIEW_DELAY, id) }
    }

    fun isQuickPreviewStayOpen(): Boolean {
        return prefs.getBoolean(PREF_QUICK_PREVIEW_STAY_OPEN, false)
    }

    fun setQuickPreviewStayOpen(stayOpen: Boolean) {
        prefs.edit { putBoolean(PREF_QUICK_PREVIEW_STAY_OPEN, stayOpen) }
    }

    fun getQuickPreviewStayDurationId(): String {
        return prefs.getString(PREF_QUICK_PREVIEW_STAY_DURATION, "5_SEC") ?: "5_SEC"
    }

    fun setQuickPreviewStayDurationId(id: String) {
        prefs.edit { putString(PREF_QUICK_PREVIEW_STAY_DURATION, id) }
    }

    fun isHapticsEnabled(): Boolean {
        return prefs.getBoolean(PREF_HAPTICS_ENABLED, true)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(PREF_HAPTICS_ENABLED, enabled) }
    }

    fun getClipboardClearTimeoutId(): String {
        return prefs.getString(PREF_CLIPBOARD_CLEAR_TIMEOUT, "45_SEC") ?: "45_SEC"
    }

    fun setClipboardClearTimeoutId(id: String) {
        prefs.edit { putString(PREF_CLIPBOARD_CLEAR_TIMEOUT, id) }
    }

    fun isScreenshotProtectionEnabled(): Boolean {
        return prefs.getBoolean(PREF_SCREENSHOT_PROTECTION, false)
    }

    fun setScreenshotProtectionEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(PREF_SCREENSHOT_PROTECTION, enabled) }
    }

    fun isAutoDeleteExpiredPassesEnabled(): Boolean {
        return prefs.getBoolean(PREF_AUTO_DELETE_EXPIRED_PASSES, true)
    }

    fun setAutoDeleteExpiredPassesEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(PREF_AUTO_DELETE_EXPIRED_PASSES, enabled) }
    }

    fun getCardVisibilityConfig(): CardVisibilityConfig {
        return CardVisibilityConfig(
            showNetworkLogo = prefs.getBoolean(PREF_SHOW_NETWORK_LOGO, true),
            showBankLogo = prefs.getBoolean(PREF_SHOW_BANK_LOGO, true),
            showContactless = prefs.getBoolean(PREF_SHOW_CONTACTLESS, true),
            showCardType = prefs.getBoolean(PREF_SHOW_CARD_TYPE, true),
            showNickname = prefs.getBoolean(PREF_SHOW_NICKNAME, true),
            showCardNumber = prefs.getBoolean(PREF_SHOW_CARD_NUMBER, true),
            showHolderName = prefs.getBoolean(PREF_SHOW_HOLDER_NAME, true),
            showExpiryDate = prefs.getBoolean(PREF_SHOW_EXPIRY_DATE, true)
        )
    }

    fun saveCardVisibilityConfig(config: CardVisibilityConfig) {
        prefs.edit {
            putBoolean(PREF_SHOW_NETWORK_LOGO, config.showNetworkLogo)
            putBoolean(PREF_SHOW_BANK_LOGO, config.showBankLogo)
            putBoolean(PREF_SHOW_CONTACTLESS, config.showContactless)
            putBoolean(PREF_SHOW_CARD_TYPE, config.showCardType)
            putBoolean(PREF_SHOW_NICKNAME, config.showNickname)
            putBoolean(PREF_SHOW_CARD_NUMBER, config.showCardNumber)
            putBoolean(PREF_SHOW_HOLDER_NAME, config.showHolderName)
            putBoolean(PREF_SHOW_EXPIRY_DATE, config.showExpiryDate)
        }
    }

    fun getDismissedBankLogoPromptCardIds(): Set<Long> {
        val raw = prefs.getStringSet(PREF_DISMISSED_BANK_LOGO_PROMPT_IDS, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toLongOrNull() }.toSet()
    }

    fun dismissBankLogoPromptForCard(cardId: Long) {
        val existing = prefs.getStringSet(PREF_DISMISSED_BANK_LOGO_PROMPT_IDS, emptySet())
            ?.toMutableSet()
            ?: mutableSetOf()
        existing.add(cardId.toString())
        prefs.edit { putStringSet(PREF_DISMISSED_BANK_LOGO_PROMPT_IDS, existing) }
    }
}
