package com.example.ui.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

enum class TourStep(
    val index: Int,
    val title: String,
    val description: String,
    val highlights: List<String> = emptyList(),
    val anchorKey: String,
    val useBlueAccent: Boolean,
    val isCircularCutout: Boolean = false,
    val cornerRadiusDp: Float = 18f,
    val paddingDp: Float = 6f
) {
    WELCOME_UNLOCK(
        index = 0,
        title = "Welcome & Unlock",
        description = "All cards and passes stay 100% offline with zero internet permission, Android Keystore AES-256 encryption, and biometric or device PIN lock. Tap Unlock to open your vault.",
        anchorKey = "home_unlock_cta",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 6f
    ),
    HOME_DECK_PREVIEW(
        index = 1,
        title = "Home Deck & Quick Preview",
        description = "Browse your card stack effortlessly and keep your favorite cards up front:",
        highlights = listOf(
            "Pin to Top and filter cards by Tags anytime",
            "Sort by Pinned First, Bank A–Z, or Expiring Soon",
            "Press & Hold any card for instant Quick Preview"
        ),
        anchorKey = "browse_card_stack",
        useBlueAccent = true,
        cornerRadiusDp = 24f,
        paddingDp = 0f
    ),
    ADD_PAYMENT_CARD(
        index = 2,
        title = "Add Payment Card",
        description = "Tap + → Payment Card to scan via Camera OCR or enter details manually, with live preview as you customize:",
        highlights = listOf(
            "1,500+ Bank Logos with live search & optional auto-theme",
            "36+ Card Themes plus Custom Image with adjustable Blur",
            "Tags, Billing Due Date, and Credit Limit tracking"
        ),
        anchorKey = "add_edit_live_preview",
        useBlueAccent = true,
        cornerRadiusDp = 26f,
        paddingDp = 6f
    ),
    PASSES_AND_CODES(
        index = 3,
        title = "Passes & QR/Barcodes",
        description = "Tap + → Loyalty / Membership / Ticket to store offline passes with scannable codes:",
        highlights = listOf(
            "Generate or scan QR Code, Code 128, EAN-13 & PDF417",
            "5 dedicated ticket-stub pass themes for instant recognition",
            "Optional Auto-Delete Date to clear expired tickets"
        ),
        anchorKey = "browse_add_fab",
        useBlueAccent = true,
        isCircularCutout = true,
        cornerRadiusDp = 36f,
        paddingDp = 7f
    ),
    EXPAND_COPY_WIDGETS(
        index = 4,
        title = "Expand, Copy & Widgets",
        description = "Tap any card or pass to expand—CVVs stay masked until verified. Copy All or individual fields, boost Max Brightness for passes (auto-restores on close), pull down to exit, and add Home Screen Widgets.",
        anchorKey = "expanded_cvv_row",
        useBlueAccent = false,
        cornerRadiusDp = 12f,
        paddingDp = 6f
    ),
    SETTINGS_JSON_BACKUPS(
        index = 5,
        title = "Settings & Privacy",
        description = "Tailor CardVault, block captures with Screenshot Protection (FLAG_SECURE), and transfer devices safely offline:",
        highlights = listOf(
            "Screenshot Protection (FLAG_SECURE) & Clipboard Auto-Clear",
            "Show on Card visibility toggles, Haptics & Quick Preview timers",
            "Separate Cards & Passes JSON Export & auto-detect Import"
        ),
        anchorKey = "settings_security_backup",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 4f
    );

    val badgeText: String
        get() = "STEP ${index + 1} OF $totalSteps"

    companion object {
        val totalSteps: Int get() = entries.size
        fun fromIndex(index: Int): TourStep = entries[index.coerceIn(0, entries.lastIndex)]
    }
}

class TourAnchorRegistry {
    val anchors = mutableStateMapOf<String, Rect>()

    fun register(key: String, rect: Rect) {
        if (anchors[key] != rect) {
            anchors[key] = rect
        }
    }

    fun clear(key: String) {
        anchors.remove(key)
    }
}

val LocalTourAnchors = staticCompositionLocalOf { TourAnchorRegistry() }

@Composable
fun Modifier.tourAnchor(key: String?): Modifier {
    if (key == null) return this
    val registry = LocalTourAnchors.current
    DisposableEffect(key, registry) {
        onDispose {
            registry.clear(key)
        }
    }
    return this.onGloballyPositioned { coordinates ->
        if (coordinates.isAttached) {
            val bounds = coordinates.boundsInRoot()
            if (bounds.width > 0f && bounds.height > 0f) {
                registry.register(key, bounds)
            }
        }
    }
}
