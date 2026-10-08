package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CardDarkSlate
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.CardHatchedBg
import com.example.ui.theme.CardOrange
import com.example.ui.theme.CardSkyBlue
import com.example.ui.theme.CardViolet

enum class CardColorTheme(
    val title: String,
    val primaryColor: Color,
    val textColor: Color,
    val isPatterned: Boolean = false,
    val hexCode: String
) {
    BLUE(
        title = "Sky Blue",
        primaryColor = CardSkyBlue,
        textColor = Color(0xFF111111),
        hexCode = "#91C8FC"
    ),
    ORANGE(
        title = "Vibrant Orange",
        primaryColor = CardOrange,
        textColor = Color.White,
        hexCode = "#FF5A2B"
    ),
    DARK_SLATE(
        title = "Dark Slate",
        primaryColor = CardDarkSlate,
        textColor = Color.White,
        hexCode = "#23272D"
    ),
    PATTERNED(
        title = "Patterned Slate",
        primaryColor = CardHatchedBg,
        textColor = Color(0xFF111111),
        isPatterned = true,
        hexCode = "#EAEAE6"
    ),
    EMERALD(
        title = "Forest Emerald",
        primaryColor = CardEmerald,
        textColor = Color.White,
        hexCode = "#385E48"
    ),
    VIOLET(
        title = "Deep Violet",
        primaryColor = CardViolet,
        textColor = Color.White,
        hexCode = "#5E48C8"
    );

    companion object {
        fun fromName(name: String?): CardColorTheme {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: BLUE
        }
    }
}
