package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passes")
data class PassEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val issuer: String = "",
    val category: String = "LOYALTY",
    val encryptedCodeValue: String,
    val barcodeFormat: String = "QR_CODE",
    val eventDate: String = "",
    val autoDeleteDate: String = "",
    val colorTheme: String = "TICKET_AMBER",
    val isPinned: Boolean = false,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
