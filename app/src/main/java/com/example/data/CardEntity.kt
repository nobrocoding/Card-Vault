package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nickname: String,
    val bankName: String = "",
    val holderName: String,
    val encryptedNumber: String,
    val expiryDate: String,
    val encryptedCvv: String,
    val colorTheme: String,
    val network: String = "VISA",
    val cardType: String = "CREDIT",
    val isVirtual: Boolean = false,
    val isDemo: Boolean = false,
    val isPinned: Boolean = false,
    val tag: String = "",
    val billingDay: Int? = null,
    val creditLimit: String = "",
    val bankId: String = "",
    val customImagePath: String = "",
    val blurRadius: Float = 0f,
    val createdAt: Long = System.currentTimeMillis()
)
