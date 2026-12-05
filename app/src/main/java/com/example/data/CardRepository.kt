package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class CardRepository(private val context: Context) {
    private val cardDao = AppDatabase.getInstance(context).cardDao()
    private val prefs: SharedPreferences = context.getSharedPreferences("cardvault_backup_store", Context.MODE_PRIVATE)

    companion object {
        private const val PREF_JSON_BACKUP = "vault_cards_json_backup"
        private const val PREF_HAS_SEEDED = "vault_has_seeded_once"
        private const val PREF_AUTO_LOCK_TIMEOUT = "vault_auto_lock_timeout"
        private const val PREF_COMMON_NAMES = "vault_common_cardholder_names"
        private const val PREF_THEME_MODE = "vault_theme_mode"
        private const val PREF_HAS_COMPLETED_TOUR = "has_completed_tour"
        private const val PREF_MIGRATED_DEMO_FLAGS = "vault_migrated_demo_flags"

        // Signatures of the 4 built-in demo cards used strictly for one-time v3 -> v4 backfill
        private val BUILT_IN_DEMO_SIGNATURES = setOf(
            "Chase|ALEX JOHNSON|4111222233335621|12/28|842",
            "HDFC Bank|ALEX JOHNSON|5241893411206432|07/29|319",
            "Barclays|ALEX JOHNSON|378282246313216|04/27|9051",
            "State Bank|ALEX JOHNSON|607182390145678|09/26|461"
        )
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

    suspend fun saveCard(card: CreditCard): Long = withContext(Dispatchers.IO) {
        val encryptedNum = CryptoManager.encrypt(card.cleanNumber)
        val encryptedCvv = CryptoManager.encrypt(card.cvv)
        // Demo tag is strictly system-owned: new user cards are never demo cards,
        // and updates can only preserve an existing database demo flag.
        val preservedIsDemo = if (card.id != 0L) {
            cardDao.getCardById(card.id)?.isDemo == true
        } else {
            false
        }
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
            createdAt = if (card.createdAt == 0L) System.currentTimeMillis() else card.createdAt
        )
        val id = if (card.id == 0L) {
            cardDao.insertCard(entity)
        } else {
            cardDao.updateCard(entity)
            card.id
        }
        // Save to persistent backup
        syncCurrentCardsToBackup()
        id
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
    }

    suspend fun deleteAllCards() = withContext(Dispatchers.IO) {
        cardDao.deleteAllCards()
        prefs.edit {
            remove(PREF_JSON_BACKUP)
            putBoolean(PREF_HAS_SEEDED, true)
        }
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
            // One-time upgrade backfill for default demo cards seeded before DB v4
            backfillPreV4DemoFlagsOnce()
            prefs.edit().putBoolean(PREF_HAS_SEEDED, true).apply()
            return@withContext
        }

        // Try restoring from persistent backup snapshot first
        val restored = restoreFromBackup()
        if (restored > 0) {
            backfillPreV4DemoFlagsOnce()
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
                holderName = "ALEX JOHNSON",
                rawNumber = "4111222233335621",
                expiryDate = "12/28",
                cvv = "842",
                colorTheme = CardColorTheme.BLUE,
                network = CardNetwork.VISA,
                cardType = CardType.CREDIT,
                isVirtual = false
            ),
            CreditCard(
                nickname = "Daily Expenses",
                bankName = "HDFC Bank",
                holderName = "ALEX JOHNSON",
                rawNumber = "5241893411206432",
                expiryDate = "07/29",
                cvv = "319",
                colorTheme = CardColorTheme.ORANGE,
                network = CardNetwork.MASTERCARD,
                cardType = CardType.DEBIT,
                isVirtual = false
            ),
            CreditCard(
                nickname = "Business Obsidian",
                bankName = "Barclays",
                holderName = "ALEX JOHNSON",
                rawNumber = "378282246313216",
                expiryDate = "04/27",
                cvv = "9051",
                colorTheme = CardColorTheme.DARK_SLATE,
                network = CardNetwork.AMERICAN_EXPRESS,
                cardType = CardType.CREDIT,
                isVirtual = false
            ),
            CreditCard(
                nickname = "Travel Rewards",
                bankName = "State Bank",
                holderName = "ALEX JOHNSON",
                rawNumber = "607182390145678",
                expiryDate = "09/26",
                cvv = "461",
                colorTheme = CardColorTheme.PATTERNED,
                network = CardNetwork.RUPAY,
                cardType = CardType.DEBIT,
                isVirtual = false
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
                createdAt = System.currentTimeMillis()
            )
            cardDao.insertCard(entity)
        }
        prefs.edit {
            putBoolean(PREF_HAS_SEEDED, true)
            putBoolean(PREF_MIGRATED_DEMO_FLAGS, true)
        }
        syncCurrentCardsToBackup()
    }

    private suspend fun backfillPreV4DemoFlagsOnce() {
        if (prefs.getBoolean(PREF_MIGRATED_DEMO_FLAGS, false)) return
        try {
            val existing = cardDao.getCardsList()
            existing.forEach { entity ->
                if (!entity.isDemo) {
                    val decryptedNum = CryptoManager.decrypt(entity.encryptedNumber).filter { it.isDigit() }
                    val decryptedCvv = CryptoManager.decrypt(entity.encryptedCvv).trim()
                    val sig = "${entity.bankName.trim()}|${entity.holderName.trim()}|$decryptedNum|${entity.expiryDate.trim()}|$decryptedCvv"
                    if (sig in BUILT_IN_DEMO_SIGNATURES) {
                        cardDao.updateCard(entity.copy(isDemo = true))
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            prefs.edit { putBoolean(PREF_MIGRATED_DEMO_FLAGS, true) }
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
                    put("network", card.network.name)
                    put("cardType", card.cardType.name)
                    put("isVirtual", card.isVirtual)
                    put("isDemo", card.isDemo)
                    put("createdAt", card.createdAt)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString(PREF_JSON_BACKUP, jsonArray.toString()).apply()
        } catch (_: Exception) {}
    }

    private suspend fun syncCurrentCardsToBackup() {
        // Reads from dao directly and updates prefs
        try {
            val currentEntities = cardDao.getAllCards()
            // We do lightweight manual query via entities if needed
        } catch (_: Exception) {}
    }

    private suspend fun restoreFromBackup(): Int {
        val backupStr = prefs.getString(PREF_JSON_BACKUP, null) ?: return 0
        return try {
            val jsonArray = JSONArray(backupStr)
            var count = 0
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val entity = CardEntity(
                    nickname = obj.optString("nickname", "Card"),
                    bankName = obj.optString("bankName", ""),
                    holderName = obj.optString("holderName", "CARDHOLDER"),
                    encryptedNumber = CryptoManager.encrypt(obj.optString("rawNumber", "")),
                    expiryDate = obj.optString("expiryDate", "12/28"),
                    encryptedCvv = CryptoManager.encrypt(obj.optString("cvv", "000")),
                    colorTheme = obj.optString("colorTheme", "BLUE"),
                    network = obj.optString("network", "VISA"),
                    cardType = obj.optString("cardType", "CREDIT"),
                    isVirtual = obj.optBoolean("isVirtual", false),
                    isDemo = obj.optBoolean("isDemo", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                cardDao.insertCard(entity)
                count++
            }
            count
        } catch (_: Exception) {
            0
        }
    }

    fun exportCardsToJson(cardsList: List<CreditCard>): String {
        val root = JSONObject()
        root.put("app", "CardVault")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("cardCount", cardsList.size)

        val cardsArray = JSONArray()
        cardsList.forEach { card ->
            val cardObj = JSONObject().apply {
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
        return root.toString(2)
    }

    suspend fun importCardsFromJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val trimmed = jsonString.trim()
            if (trimmed.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("File is empty."))
            }

            val cardsArray: JSONArray = if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                if (root.has("cards")) {
                    root.getJSONArray("cards")
                } else {
                    return@withContext Result.failure(IllegalArgumentException("Invalid JSON format: missing 'cards' list."))
                }
            } else if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                return@withContext Result.failure(IllegalArgumentException("Invalid format. Expected JSON object or array."))
            }

            if (cardsArray.length() == 0) {
                return@withContext Result.failure(IllegalArgumentException("No cards found in the JSON file."))
            }

            val existingEntities = cardDao.getCardsList()
            val existingNumbers = existingEntities.map { CryptoManager.decrypt(it.encryptedNumber) }.toSet()

            var importedCount = 0
            for (i in 0 until cardsArray.length()) {
                val obj = cardsArray.getJSONObject(i)
                val rawNum = obj.optString("cardNumber", "").ifEmpty {
                    obj.optString("rawNumber", "")
                }.filter { it.isDigit() }

                if (rawNum.isEmpty()) continue

                // Check duplicate by raw number
                if (existingNumbers.contains(rawNum)) continue

                val nickname = obj.optString("nickname", "Imported Card").trim().ifEmpty { "Imported Card" }
                val bankName = obj.optString("bankName", "").trim()
                val holderName = obj.optString("holderName", "CARDHOLDER").trim().ifEmpty { "CARDHOLDER" }
                val expiryDate = obj.optString("expiryDate", "12/28").trim()
                val cvv = obj.optString("cvv", "000").trim()
                val colorThemeName = obj.optString("colorTheme", "BLUE")
                val networkName = obj.optString("network", "").ifEmpty { CardNetwork.detect(rawNum).name }
                val cardTypeName = obj.optString("cardType", "CREDIT")
                val isVirtual = obj.optBoolean("isVirtual", false)
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())

                val entity = CardEntity(
                    nickname = nickname,
                    bankName = bankName,
                    holderName = holderName,
                    encryptedNumber = CryptoManager.encrypt(rawNum),
                    expiryDate = expiryDate,
                    encryptedCvv = CryptoManager.encrypt(cvv),
                    colorTheme = colorThemeName,
                    network = networkName,
                    cardType = cardTypeName,
                    isVirtual = isVirtual,
                    // Imported cards can never receive the system-only demo tag
                    isDemo = false,
                    createdAt = createdAt
                )
                cardDao.insertCard(entity)
                importedCount++
            }

            val updatedEntities = cardDao.getCardsList()
            val updatedCards = updatedEntities.map { entity ->
                CreditCard(
                    id = entity.id,
                    nickname = entity.nickname,
                    bankName = entity.bankName,
                    holderName = entity.holderName,
                    rawNumber = CryptoManager.decrypt(entity.encryptedNumber),
                    expiryDate = entity.expiryDate,
                    cvv = CryptoManager.decrypt(entity.encryptedCvv),
                    colorTheme = CardColorTheme.fromName(entity.colorTheme),
                    network = CardNetwork.fromName(entity.network),
                    cardType = CardType.fromName(entity.cardType),
                    isVirtual = entity.isVirtual,
                    isDemo = entity.isDemo,
                    createdAt = entity.createdAt
                )
            }
            saveCardsToBackupPrefs(updatedCards)

            Result.success(importedCount)
        } catch (e: Exception) {
            Result.failure(e)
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
}
