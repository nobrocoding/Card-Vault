package com.example.data

import android.content.Context
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CreditCard
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CardRepository(context: Context) {
    private val cardDao = AppDatabase.getInstance(context).cardDao()

    val cards: Flow<List<CreditCard>> = cardDao.getAllCards()
        .map { entities ->
            entities.map { entity ->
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
                    isVirtual = entity.isVirtual,
                    createdAt = entity.createdAt
                )
            }
        }
        .flowOn(Dispatchers.IO)

    suspend fun saveCard(card: CreditCard): Long = withContext(Dispatchers.IO) {
        val encryptedNum = CryptoManager.encrypt(card.cleanNumber)
        val encryptedCvv = CryptoManager.encrypt(card.cvv)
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
            isVirtual = card.isVirtual,
            createdAt = if (card.createdAt == 0L) System.currentTimeMillis() else card.createdAt
        )
        if (card.id == 0L) {
            cardDao.insertCard(entity)
        } else {
            cardDao.updateCard(entity)
            card.id
        }
    }

    suspend fun deleteCard(id: Long) = withContext(Dispatchers.IO) {
        cardDao.deleteCardById(id)
    }

    suspend fun seedInitialCardsIfEmpty() = withContext(Dispatchers.IO) {
        if (cardDao.getCount() == 0) {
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
                    isVirtual = card.isVirtual,
                    createdAt = System.currentTimeMillis()
                )
                cardDao.insertCard(entity)
            }
        }
    }
}
