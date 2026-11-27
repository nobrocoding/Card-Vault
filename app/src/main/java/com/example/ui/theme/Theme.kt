package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode(
    val id: String,
    val label: String,
    val shortLabel: String
) {
    SYSTEM("SYSTEM", "System Theme", "System"),
    LIGHT("LIGHT", "Light Mode", "Light"),
    DARK("DARK", "Dark Mode", "Dark");

    companion object {
        fun fromId(id: String?): AppThemeMode {
            return entries.firstOrNull { it.id == id } ?: SYSTEM
        }
    }
}

@Immutable
data class VaultColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val shadow: Color,
    val selectedChipBg: Color,
    val selectedChipContent: Color,
    val primaryActionBg: Color,
    val primaryActionContent: Color,
    val secondaryActionBg: Color,
    val secondaryActionContent: Color,
    val subtleDivider: Color,
    val dragHandle: Color,
    val accent: Color,
    val success: Color,
    val successBg: Color,
    val danger: Color,
    val dangerText: Color,
    val dangerBg: Color,
    val dangerBorder: Color,
    val info: Color,
    val infoBg: Color,
    val warningBg: Color,
    val preset: Color,
    val presetBg: Color
)

private val LightVaultColors = VaultColors(
    isDark = false,
    background = VaultBackground,
    surface = VaultSurface,
    surfaceVariant = VaultSurfaceVariant,
    surfaceElevated = VaultSurfaceElevated,
    textPrimary = VaultTextPrimary,
    textSecondary = VaultTextSecondary,
    border = VaultBorder,
    shadow = VaultShadow,
    selectedChipBg = VaultBorder,
    selectedChipContent = Color.White,
    primaryActionBg = ActionButtonDark,
    primaryActionContent = Color.White,
    secondaryActionBg = ActionButtonLight,
    secondaryActionContent = VaultTextPrimary,
    subtleDivider = Color(0xFFE2E4E9),
    dragHandle = Color(0xFFCCCCCC),
    accent = AccentOrange,
    success = Color(0xFF2E7D32),
    successBg = Color(0xFFE8F5E9),
    danger = Color(0xFFD32F2F),
    dangerText = Color(0xFFC62828),
    dangerBg = Color(0xFFFFEBEE),
    dangerBorder = Color(0xFFFFCDD2),
    info = Color(0xFF1976D2),
    infoBg = Color(0xFFE3F2FD),
    warningBg = Color(0xFFFFF3E0),
    preset = Color(0xFF5E35B1),
    presetBg = Color(0xFFEDE7F6)
)

private val DarkVaultColors = VaultColors(
    isDark = true,
    background = VaultDarkBackground,
    surface = VaultDarkSurface,
    surfaceVariant = VaultDarkSurfaceVariant,
    surfaceElevated = VaultDarkSurfaceElevated,
    textPrimary = VaultDarkTextPrimary,
    textSecondary = VaultDarkTextSecondary,
    border = VaultDarkBorder,
    shadow = VaultDarkShadow,
    selectedChipBg = VaultDarkTextPrimary,
    selectedChipContent = VaultTextPrimary,
    primaryActionBg = VaultDarkTextPrimary,
    primaryActionContent = VaultTextPrimary,
    secondaryActionBg = VaultDarkSurfaceVariant,
    secondaryActionContent = VaultDarkTextPrimary,
    subtleDivider = Color(0xFF323642),
    dragHandle = Color(0xFF4A4F5C),
    accent = AccentOrange,
    success = Color(0xFF66BB6A),
    successBg = Color(0xFF172D1B),
    danger = Color(0xFFEF5350),
    dangerText = Color(0xFFFF8A80),
    dangerBg = Color(0xFF341A1D),
    dangerBorder = Color(0xFF6E2E34),
    info = Color(0xFF64B5F6),
    infoBg = Color(0xFF15293B),
    warningBg = Color(0xFF332314),
    preset = Color(0xFFB39DDB),
    presetBg = Color(0xFF261F3B)
)

val LocalVaultColors = staticCompositionLocalOf { LightVaultColors }

object VaultTheme {
    val colors: VaultColors
        @Composable
        get() = LocalVaultColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = AccentOrange,
    onPrimary = Color.White,
    secondary = CardDarkSlate,
    onSecondary = Color.White,
    background = VaultBackground,
    onBackground = VaultTextPrimary,
    surface = VaultSurface,
    onSurface = VaultTextPrimary,
    surfaceVariant = VaultSurfaceVariant,
    onSurfaceVariant = VaultTextSecondary,
    surfaceContainer = VaultSurface,
    surfaceContainerHigh = VaultSurfaceElevated,
    outline = VaultBorder,
    error = Color(0xFFD32F2F),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentOrange,
    onPrimary = Color.White,
    secondary = VaultDarkTextPrimary,
    onSecondary = VaultTextPrimary,
    background = VaultDarkBackground,
    onBackground = VaultDarkTextPrimary,
    surface = VaultDarkSurface,
    onSurface = VaultDarkTextPrimary,
    surfaceVariant = VaultDarkSurfaceVariant,
    onSurfaceVariant = VaultDarkTextSecondary,
    surfaceContainer = VaultDarkSurface,
    surfaceContainerHigh = VaultDarkSurfaceElevated,
    outline = VaultDarkBorder,
    error = Color(0xFFEF5350),
    onError = Color.White
)

@Composable
fun CardVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val vaultColors = if (darkTheme) DarkVaultColors else LightVaultColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = vaultColors.background.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = vaultColors.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalVaultColors provides vaultColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
