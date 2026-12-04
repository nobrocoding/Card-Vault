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
    val badgeText: String,
    val title: String,
    val description: String,
    val anchorKey: String,
    val useBlueAccent: Boolean,
    val isCircularCutout: Boolean = false,
    val cornerRadiusDp: Float = 18f,
    val paddingDp: Float = 6f
) {
    HARDWARE_LOCKED_VAULT(
        index = 0,
        badgeText = "STEP 1 OF 7",
        title = "Hardware-Locked Vault",
        description = "All cards stay encrypted offline with AES-256. Tap Unlock to authenticate with biometrics or PIN.",
        anchorKey = "home_unlock_cta",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 6f
    ),
    SWIPE_CARD_STACK(
        index = 1,
        badgeText = "STEP 2 OF 7",
        title = "Swipe Your Card Stack",
        description = "Flick cards left or right to browse your wallet, or tap any card to expand full details.",
        anchorKey = "browse_card_stack",
        useBlueAccent = true,
        cornerRadiusDp = 24f,
        paddingDp = 0f
    ),
    INSTANT_BANK_SORT(
        index = 2,
        badgeText = "STEP 3 OF 7",
        title = "Instant Bank A–Z Sort",
        description = "Tap the Bank pill to group and alphabetize all your cards by issuer in one tap.",
        anchorKey = "browse_sort_toggle",
        useBlueAccent = false,
        cornerRadiusDp = 16f,
        paddingDp = 6f
    ),
    MASKED_CVV_QUICK_COPY(
        index = 3,
        badgeText = "STEP 4 OF 7",
        title = "Masked CVV & Quick Copy",
        description = "CVVs stay hidden by default. Tap the eye icon to reveal, or copy any field in one tap.",
        anchorKey = "expanded_cvv_row",
        useBlueAccent = false,
        cornerRadiusDp = 12f,
        paddingDp = 6f
    ),
    ADD_NEW_CARD(
        index = 4,
        badgeText = "STEP 5 OF 7",
        title = "Add a New Card",
        description = "Tap the + button anytime to open the live card builder and save a new card.",
        anchorKey = "browse_add_fab",
        useBlueAccent = true,
        isCircularCutout = true,
        cornerRadiusDp = 36f,
        paddingDp = 7f
    ),
    LIVE_CARD_BUILDER(
        index = 5,
        badgeText = "STEP 6 OF 7",
        title = "Live Card Builder",
        description = "Watch your card update in real time as you pick a bank, card type, and payment network.",
        anchorKey = "add_edit_live_preview",
        useBlueAccent = true,
        cornerRadiusDp = 26f,
        paddingDp = 6f
    ),
    SETTINGS_BACKUP_AUTOLOCK(
        index = 6,
        badgeText = "STEP 7 OF 7",
        title = "Offline Backup & Auto-Lock",
        description = "Export JSON backups, tune Auto-Lock timing, and replay this tour anytime in Settings.",
        anchorKey = "settings_security_backup",
        useBlueAccent = false,
        cornerRadiusDp = 20f,
        paddingDp = 4f
    );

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
