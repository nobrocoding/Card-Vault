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
    HARDWARE_LOCKED_VAULT(
        index = 0,
        title = "100% Offline, Hardware-Locked",
        description = "All cards stay 100% offline with Android Keystore AES-256 encryption and biometric or PIN lock. Tap Unlock to open your vault.",
        anchorKey = "home_unlock_cta",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 6f
    ),
    SWIPE_CARD_STACK(
        index = 1,
        title = "Swipe, Tap & Quick Preview",
        description = "Flick cards left or right to browse, tap any card to open full details, or press and hold any card for an instant Quick Preview.",
        anchorKey = "browse_card_stack",
        useBlueAccent = true,
        cornerRadiusDp = 24f,
        paddingDp = 0f
    ),
    INSTANT_BANK_SORT(
        index = 2,
        title = "Instant Bank A–Z Sort",
        description = "Tap the Bank pill anytime to group and alphabetize all your cards by issuer in one tap.",
        anchorKey = "browse_sort_toggle",
        useBlueAccent = false,
        cornerRadiusDp = 16f,
        paddingDp = 6f
    ),
    MASKED_CVV_QUICK_COPY(
        index = 3,
        title = "Full Card View, Copy All & Pull Down",
        description = "Tap any card for full details—CVVs stay masked until verified. Use the one-tap Copy All button for share-ready details, or pull down to exit.",
        anchorKey = "expanded_cvv_row",
        useBlueAccent = false,
        cornerRadiusDp = 12f,
        paddingDp = 6f
    ),
    ADD_NEW_CARD(
        index = 4,
        title = "Add Cards, Passes & Tickets",
        description = "Tap + anytime to choose between a Payment Card (credit, debit, virtual) or a Loyalty / Membership / Ticket pass with offline barcodes, 5 themes, and optional auto-delete dates.",
        anchorKey = "browse_add_fab",
        useBlueAccent = true,
        isCircularCutout = true,
        cornerRadiusDp = 36f,
        paddingDp = 7f
    ),
    LIVE_CARD_BUILDER(
        index = 5,
        title = "Card Creation & 36 Themes",
        description = "Watch your card update live as you customize every detail:",
        highlights = listOf(
            "12+ networks (UnionPay, JCB, Discover, eftpos, ITMX, MIR, Troy, BC Card & more)",
            "36 neo-brutalist & luxury themes in the expandable picker with live Preview",
            "One-tap Clear (×) button on selected Common Cardholder Name presets"
        ),
        anchorKey = "add_edit_live_preview",
        useBlueAccent = true,
        cornerRadiusDp = 26f,
        paddingDp = 6f
    ),
    SETTINGS_PREVIEW_CONTROLS(
        index = 6,
        title = "Quick Preview & Clipboard Controls",
        description = "Customize Quick Preview and clipboard protection right in Settings:",
        highlights = listOf(
            "Quick Preview: On/Off, hold delay, and Close on Release vs. Stay Open (3s, 5s, 10s, 15s, or 30s)",
            "Clipboard Auto-Clear: Off, 45s default, 60s, 2m, 3m, or 5m"
        ),
        anchorKey = "settings_quick_preview_card",
        useBlueAccent = true,
        cornerRadiusDp = 20f,
        paddingDp = 4f
    ),
    SETTINGS_HAPTIC_FEEDBACK(
        index = 7,
        title = "Haptic Feedback Toggle",
        description = "Turn tactile vibrations on or off anytime for card taps, copies, and buttons across CardVault. Tap the toggle to try it right now.",
        anchorKey = "settings_haptics_card",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 4f
    ),
    SETTINGS_BACKUP_AUTOLOCK(
        index = 8,
        title = "Offline Security & JSON Backups",
        description = "Export or import offline JSON backups (now preserving your card themes & designs), tune Auto-Lock timing, and replay this tour anytime.",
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
