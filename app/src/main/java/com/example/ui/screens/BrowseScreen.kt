package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.CreditCard
import com.example.model.VaultPass
import com.example.ui.CardSortMode
import com.example.ui.ClipboardClearTimeout
import com.example.ui.VaultBrowseTab
import com.example.ui.components.AnimatedManualLockButton
import com.example.ui.components.AnimatedSortPill
import com.example.ui.components.BrandHeader
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.components.CreditCardStackedItem
import com.example.ui.components.PassCardVisual
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun BrowseScreen(
    cards: List<CreditCard>,
    passes: List<VaultPass> = emptyList(),
    activeTab: VaultBrowseTab = VaultBrowseTab.CARDS,
    onTabChange: (VaultBrowseTab) -> Unit = {},
    onCardClick: (CreditCard) -> Unit,
    onPassClick: (VaultPass) -> Unit = {},
    onAddCardClick: () -> Unit,
    onLockVaultClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    sortMode: CardSortMode = CardSortMode.PINNED_FIRST,
    onSortModeChange: (CardSortMode) -> Unit = {},
    focusedIndex: Int = 0,
    onFocusedIndexChange: (Int) -> Unit = {},
    clipboardCountdown: Int?,
    quickPreviewDelayMs: Long = 500L,
    quickPreviewStayOpen: Boolean = false,
    quickPreviewStayDurationSeconds: Int = 5,
    onQuickPreviewActivity: () -> Unit = {},
    isAddTypeChooserActive: Boolean = false,
    onFabBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val safeFocusedIndex = if (cards.isEmpty()) 0 else focusedIndex.coerceIn(0, cards.lastIndex)
    val latestFocusedIndex by rememberUpdatedState(safeFocusedIndex)
    val latestOnFocusedIndexChange by rememberUpdatedState(onFocusedIndexChange)
    val latestOnQuickPreviewActivity by rememberUpdatedState(onQuickPreviewActivity)
    val latestQuickPreviewStayOpen by rememberUpdatedState(quickPreviewStayOpen)

    var quickPreviewCard by remember { mutableStateOf<CreditCard?>(null) }
    var cachedPreviewCard by remember { mutableStateOf<CreditCard?>(null) }
    var isHoldingQuickPreview by remember { mutableStateOf(false) }
    var quickPreviewRemainingSeconds by remember { mutableStateOf<Int?>(null) }
    if (quickPreviewCard != null) {
        cachedPreviewCard = quickPreviewCard
    }

    LaunchedEffect(quickPreviewCard, isHoldingQuickPreview, quickPreviewStayOpen, quickPreviewStayDurationSeconds) {
        if (quickPreviewCard != null && !isHoldingQuickPreview) {
            if (!quickPreviewStayOpen || quickPreviewStayDurationSeconds <= 0) {
                quickPreviewCard = null
                quickPreviewRemainingSeconds = null
            } else {
                for (sec in quickPreviewStayDurationSeconds downTo 1) {
                    quickPreviewRemainingSeconds = sec
                    delay(1000L)
                }
                quickPreviewCard = null
                quickPreviewRemainingSeconds = null
            }
        } else {
            quickPreviewRemainingSeconds = null
        }
    }

    BackHandler(enabled = quickPreviewCard != null) {
        quickPreviewCard = null
        isHoldingQuickPreview = false
        quickPreviewRemainingSeconds = null
        latestOnQuickPreviewActivity()
    }

    DisposableEffect(Unit) {
        onDispose {
            quickPreviewCard = null
            isHoldingQuickPreview = false
            quickPreviewRemainingSeconds = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("browse_screen")
    ) {
        // Top Security & Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .zIndex(2f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Security badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Vault Security",
                    tint = colors.success,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (clipboardCountdown != null) {
                        "${ClipboardClearTimeout.formatCountdown(clipboardCountdown)} clear"
                    } else {
                        "AES-256"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sort Toggle Button with dropdown menu (Pinned First, Bank A-Z, Expiring Soon) — shown on Cards view
                if (activeTab == VaultBrowseTab.CARDS) {
                    AnimatedSortPill(
                        sortMode = sortMode,
                        onSortModeChange = onSortModeChange
                    )
                }

                // Settings button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSettingsClick()
                        }
                        .testTag("settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Vault Settings",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Manual lock vault button with animated open-to-shut padlock
                AnimatedManualLockButton(
                    onLockVaultClick = onLockVaultClick
                )
            }
        }

        // Main Area: Cards Stack OR Passes & Tickets Ticket-Stub Feed
        if (activeTab == VaultBrowseTab.PASSES) {
            if (passes.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 96.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFFDE68A))
                            .border(1.5.dp, colors.border, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = "No passes yet",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No passes or tickets yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap + to add a loyalty card, membership, movie ticket, or boarding pass with an offline barcode or QR code.",
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 60.dp)
                        .testTag("passes_list"),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 152.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(passes, key = { it.id }) { pass ->
                        PassCardVisual(
                            pass = pass,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPassClick(pass)
                            }
                        )
                    }
                }
            }
        } else {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 68.dp, bottom = 128.dp)
                .tourAnchor("browse_card_stack")
                .clipToBounds()
                .pointerInput(cards.size) {
                    if (cards.isEmpty()) return@pointerInput
                    val densityVal = density
                    detectDragGestures(
                        onDragStart = { offset ->
                            val totalCards = cards.size
                            if (totalCards <= 1) return@detectDragGestures
                            val centerIndex = (totalCards - 1) / 2f
                            val stepY = when {
                                totalCards <= 3 -> 50f
                                totalCards <= 5 -> 38f
                                totalCards <= 7 -> 28f
                                else -> 22f
                            } * densityVal
                            val containerCenterY = size.height / 2f
                            val rawIndex = ((offset.y - containerCenterY) / stepY) + centerIndex
                            val target = rawIndex.roundToInt().coerceIn(0, totalCards - 1)
                            if (target != latestFocusedIndex) {
                                latestOnFocusedIndexChange(target)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val totalCards = cards.size
                            if (totalCards <= 1) return@detectDragGestures
                            val centerIndex = (totalCards - 1) / 2f
                            val stepY = when {
                                totalCards <= 3 -> 50f
                                totalCards <= 5 -> 38f
                                totalCards <= 7 -> 28f
                                else -> 22f
                            } * densityVal
                            val containerCenterY = size.height / 2f
                            val rawIndex = ((change.position.y - containerCenterY) / stepY) + centerIndex
                            val target = rawIndex.roundToInt().coerceIn(0, totalCards - 1)
                            if (target != latestFocusedIndex) {
                                latestOnFocusedIndexChange(target)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val totalCards = cards.size

            if (cards.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "No cards in vault yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Tap the + button to add your first card",
                        fontSize = 14.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                val centerIndex = (totalCards - 1) / 2f
                // Adaptive vertical step: compresses gracefully as more cards are added so the stack always fits cleanly
                val stepY = when {
                    totalCards <= 3 -> 50.dp
                    totalCards <= 5 -> 38.dp
                    totalCards <= 7 -> 28.dp
                    else -> 22.dp
                }

                cards.forEachIndexed { index, card ->
                    val isFocused = index == safeFocusedIndex
                    // Cascading layout formulas: symmetric, bounded fan
                    val baseOffsetY = ((index - centerIndex) * stepY.value).dp
                    val maxRotation = 14f
                    val baseRotation = if (totalCards > 1) {
                        ((index - centerIndex) / centerIndex.coerceAtLeast(1f)) * maxRotation
                    } else {
                        -6f
                    }
                    val baseOffsetX = ((index - centerIndex) * 12f).dp

                    CreditCardStackedItem(
                        card = card,
                        rotation = baseRotation,
                        isFocused = isFocused,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnFocusedIndexChange(index)
                            onCardClick(card)
                        },
                        quickPreviewDelayMs = quickPreviewDelayMs,
                        onQuickPreviewStart = {
                            latestOnFocusedIndexChange(index)
                            isHoldingQuickPreview = true
                            quickPreviewRemainingSeconds = null
                            quickPreviewCard = card
                            latestOnQuickPreviewActivity()
                        },
                        onQuickPreviewEnd = {
                            isHoldingQuickPreview = false
                            if (!latestQuickPreviewStayOpen) {
                                quickPreviewCard = null
                                quickPreviewRemainingSeconds = null
                            }
                            latestOnQuickPreviewActivity()
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .aspectRatio(1.58f)
                            .offset {
                                IntOffset(
                                    x = baseOffsetX.roundToPx(),
                                    y = baseOffsetY.roundToPx()
                                )
                            }
                    )
                }
            }
        }
        }

        // Compact bottom Cards | Passes pill switcher centered cleanly above the bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp)
                .zIndex(21f)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 2.5.dp, y = 2.5.dp)
                    .background(colors.shadow, RoundedCornerShape(999.dp))
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(999.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    VaultBrowseTab.CARDS to "Cards",
                    VaultBrowseTab.PASSES to if (passes.isNotEmpty()) "Passes (${passes.size})" else "Passes"
                ).forEach { (tab, label) ->
                    val isSelected = tab == activeTab
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) colors.selectedChipBg else Color.Transparent)
                            .clickable {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTabChange(tab)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("browse_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Dedicated Bottom Area with zIndex to always stay pristine and never be covered by cards
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, bottom = 22.dp)
                .zIndex(20f)
        ) {
            // Brand Logo & Name on Left
            BrandHeader(
                modifier = Modifier.align(Alignment.CenterStart),
                showEmblem = true
            )

            // Add Card FAB on Right (hands off cleanly to the shared-bounds morphing menu overlay)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .tourAnchor("browse_add_fab")
                    .onGloballyPositioned { coords ->
                        onFabBoundsChanged(coords.boundsInRoot())
                    }
                    .graphicsLayer {
                        alpha = if (isAddTypeChooserActive) 0f else 1f
                    }
                    .testTag("add_card_fab_container")
            ) {
                // Drop shadow
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, CircleShape)
                )

                FloatingActionButton(
                    onClick = {
                        if (!isAddTypeChooserActive) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddCardClick()
                        }
                    },
                    shape = CircleShape,
                    containerColor = AccentOrange,
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(56.dp)
                        .border(1.5.dp, colors.border, CircleShape)
                        .testTag("add_card_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Card",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Press-and-Hold Quick Preview Overlay (closes immediately on finger release)
        AnimatedVisibility(
            visible = quickPreviewCard != null,
            enter = fadeIn(tween(150, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(120, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(120, easing = FastOutSlowInEasing)
                ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(40f),
            label = "quickPreviewOverlay"
        ) {
            val previewCard = quickPreviewCard ?: cachedPreviewCard
            if (previewCard != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.74f))
                        .padding(horizontal = 20.dp)
                        .testTag("quick_preview_overlay"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CreditCardExpandedView(
                            card = previewCard,
                            isCvvRevealed = false,
                            onToggleCvv = {},
                            onCopyNumber = {},
                            showCopyButton = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        val previewHintText = when {
                            quickPreviewRemainingSeconds != null ->
                                "Closes in ${quickPreviewRemainingSeconds}s  •  Tap to close"
                            quickPreviewStayOpen ->
                                "Quick Preview  •  Release to keep open"
                            else ->
                                "Quick Preview  •  Release to close"
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.surface)
                                .border(1.5.dp, colors.border, RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AccentOrange)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = previewHintText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("quick_preview_hint_text")
                            )
                        }
                    }

                    if (!isHoldingQuickPreview && quickPreviewStayOpen) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    quickPreviewCard = null
                                    quickPreviewRemainingSeconds = null
                                    latestOnQuickPreviewActivity()
                                }
                                .testTag("quick_preview_tap_to_dismiss")
                        )
                    }
                }
            }
        }
    }
}
