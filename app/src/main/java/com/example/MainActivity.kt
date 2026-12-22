package com.example

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CardVaultApp
import com.example.ui.CardVaultViewModel
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CardVaultTheme
import com.example.widget.CardVaultWidgetProvider

class MainActivity : FragmentActivity() {
    private val viewModel: CardVaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyScreenshotProtection(viewModel.isScreenshotProtectionEnabled.value)
        handleWidgetShortcutIntent(intent)
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val screenshotProtectionEnabled by viewModel.isScreenshotProtectionEnabled.collectAsStateWithLifecycle()
            LaunchedEffect(screenshotProtectionEnabled) {
                applyScreenshotProtection(screenshotProtectionEnabled)
            }
            val isDark = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            CardVaultTheme(darkTheme = isDark) {
                CardVaultApp(viewModel = viewModel, activity = this)
            }
        }
    }

    private fun applyScreenshotProtection(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetShortcutIntent(intent)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        viewModel.onUserActivity()
    }

    private fun handleWidgetShortcutIntent(intent: Intent?) {
        val targetCardId = intent?.getLongExtra(
            CardVaultWidgetProvider.EXTRA_CARD_ID,
            CardVaultWidgetProvider.NO_CARD_ID
        ) ?: CardVaultWidgetProvider.NO_CARD_ID
        if (targetCardId > 0L) {
            viewModel.requestOpenCardAfterUnlock(targetCardId)
            intent?.removeExtra(CardVaultWidgetProvider.EXTRA_CARD_ID)
        }
    }
}
