package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.draw.rotate
import com.example.model.CreditCard
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CardPatternBackground
import com.example.ui.components.CardPinBadge
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.components.DemoCardEditRestrictedDialog
import com.example.ui.components.DemoCardsTag
import com.example.ui.components.NeubrutalistCopyButton
import com.example.model.BankCatalog
import com.example.ui.components.BankLogoBadge
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CardNumberFontFamily
import com.example.ui.theme.VaultTheme
import java.util.Locale

@Composable
fun ExpandedCardModal(
    card: CreditCard?,
    allCards: List<CreditCard>,
    isCvvRevealed: Boolean,
    onToggleCvv: () -> Unit,
    onCopyNumber: (CreditCard) -> Unit,
    onCopyAllDetails: (CreditCard, () -> Unit) -> Unit = { _, _ -> },
    onCopyCardholder: (CreditCard) -> Unit,
    onCopyExpiry: (CreditCard) -> Unit,
    onCopyCvv: (CreditCard, () -> Unit) -> Unit,
    onSelectOtherCard: (CreditCard) -> Unit,
    onTogglePin: (CreditCard) -> Unit = {},
    onEditCard: (CreditCard) -> Unit,
    onDeleteCard: (CreditCard) -> Unit,
    dismissedBankLogoPromptCardIds: Set<Long> = emptySet(),
    onDismissBankLogoPrompt: (Long) -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (card == null) return

    val colors = VaultTheme.colors
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showDemoEditRestrictedDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    var quickCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var numberCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var holderCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var expiryCopyTrigger by remember(card.id) { mutableIntStateOf(0) }
    var cvvCopyTrigger by remember(card.id) { mutableIntStateOf(0) }

    val scrollState = rememberScrollState()

    // Pull-down-to-dismiss state
    val dragOffsetY = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableIntStateOf(0) }
    var isDismissing by remember { mutableStateOf(false) }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val dismissVelocityPx = with(density) { 750.dp.toPx() }
    val scrimFadeDistancePx = with(density) { 360.dp.toPx() }

    LaunchedEffect(Unit) {
        dragOffsetY.snapTo(0f)
        isDismissing = false
    }

    fun settlePullDown(velocityY: Float = 0f) {
        if (isDismissing) return
        val shouldDismiss = dragOffsetY.value >= dismissThresholdPx || velocityY >= dismissVelocityPx
        if (shouldDismiss) {
            isDismissing = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scope.launch {
                val targetY = if (sheetHeightPx > 0) sheetHeightPx.toFloat() else dismissThresholdPx * 3f
                dragOffsetY.animateTo(
                    targetValue = targetY,
                    animationSpec = tween(durationMillis = 150)
                )
                latestOnDismiss()
            }
        } else {
            scope.launch {
                dragOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f)
                )
            }
        }
    }

    val pullDownNestedScrollConnection = remember(dismissThresholdPx, dismissVelocityPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (isDismissing) return Offset.Zero
                // If user already started pulling the sheet down and now pushes back up, reclaim offset first
                if (dragOffsetY.value > 0f && available.y < 0f) {
                    val current = dragOffsetY.value
                    val next = (current + available.y).coerceAtLeast(0f)
                    val consumedY = next - current
                    scope.launch { dragOffsetY.snapTo(next) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (isDismissing) return Offset.Zero
                // When content is at top and user pulls down, translate the sheet downward
                if (source == NestedScrollSource.UserInput && available.y > 0f && scrollState.value == 0) {
                    val next = (dragOffsetY.value + available.y).coerceAtLeast(0f)
                    scope.launch { dragOffsetY.snapTo(next) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragOffsetY.value > 0f) {
                    settlePullDown(velocityY = available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val baseScrimAlpha = if (colors.isDark) 0.65f else 0.45f
    val dragProgress = (dragOffsetY.value / scrimFadeDistancePx).coerceIn(0f, 1f)
    val dynamicScrimAlpha = (baseScrimAlpha * (1f - dragProgress * 0.85f)).coerceAtLeast(0.05f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = dynamicScrimAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
            // Main Modal Sheet Container with pull-down-to-dismiss physics
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f)
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { sheetHeightPx = it.height }
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt().coerceAtLeast(0)) }
                    .nestedScroll(pullDownNestedScrollConnection)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(colors.background)
                    .border(
                        width = 1.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { /* consume click */ }
                    )
                    .navigationBarsPadding()
                    .testTag("expanded_card_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top bar: Pull-down Handle pill & options menu
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .padding(top = 4.dp, bottom = 8.dp)
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onDragEnd = { settlePullDown() },
                                        onDragCancel = { settlePullDown() },
                                        onVerticalDrag = { change, dragAmount ->
                                            if (isDismissing) return@detectVerticalDragGestures
                                            change.consume()
                                            val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                            scope.launch { dragOffsetY.snapTo(next) }
                                        }
                                    )
                                }
                        ) {
                            // Centered handle pill (Pull down or tap to dismiss)
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.dragHandle)
                                    .align(Alignment.Center)
                                    .clickable(onClick = onDismiss)
                                    .testTag("modal_drag_handle")
                            )

                            // Neo-brutalist 3-dot options button & themed Card Options menu on top-right
                            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.surface)
                                        .border(1.2.dp, colors.border, CircleShape)
                                        .clickable { showMenu = true }
                                        .testTag("card_more_options_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Card Options",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    offset = DpOffset(x = 0.dp, y = 6.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = colors.surfaceElevated,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(1.5.dp, colors.border),
                                    modifier = Modifier
                                        .width(214.dp)
                                        .testTag("card_options_dropdown_menu")
                                ) {
                                    Text(
                                        text = "CARD OPTIONS",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.subtleDivider
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (card.isPinned) "Unpin Card" else "Pin to Top",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(
                                                        if (card.isPinned) AccentOrange else AccentOrange.copy(alpha = 0.16f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (card.isPinned) colors.border else AccentOrange.copy(alpha = 0.45f),
                                                        RoundedCornerShape(9.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PushPin,
                                                    contentDescription = null,
                                                    tint = if (card.isPinned) Color.White else AccentOrange,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .rotate(35f)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePin(card)
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("menu_pin_card_item")
                                    )

                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.subtleDivider.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Edit Card",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.textPrimary
                                                )
                                                if (card.isDemo) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = "Demo card locked",
                                                        tint = colors.textSecondary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(colors.accent.copy(alpha = 0.16f))
                                                    .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(9.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = null,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            if (card.isDemo) {
                                                showDemoEditRestrictedDialog = true
                                            } else {
                                                onEditCard(card)
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("menu_edit_card_item")
                                    )

                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.subtleDivider.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Delete Card",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.danger
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(colors.dangerBg)
                                                    .border(1.dp, colors.dangerBorder, RoundedCornerShape(9.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint = colors.danger,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            showDeleteConfirm = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("menu_delete_card_item")
                                    )

                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.subtleDivider.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Close",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(colors.surfaceVariant)
                                                    .border(1.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = null,
                                                    tint = colors.textPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            onDismiss()
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("menu_close_card_item")
                                    )
                                }
                            }
                        }

                        // 1. Flat Expanded Card View (with fluid pull-down exit gesture handled by nestedScroll)
                        CreditCardExpandedView(
                            card = card,
                            isCvvRevealed = isCvvRevealed,
                            onToggleCvv = onToggleCvv,
                            onCopyNumber = {
                                onCopyNumber(card)
                                numberCopyTrigger++
                            },
                            onCopyAll = {
                                onCopyAllDetails(card) { quickCopyTrigger++ }
                            },
                            onCopyHolder = {
                                onCopyCardholder(card)
                                holderCopyTrigger++
                            },
                            onCopyExpiry = {
                                onCopyExpiry(card)
                                expiryCopyTrigger++
                            },
                            onCopyCvv = {
                                onCopyCvv(card) { cvvCopyTrigger++ }
                            },
                            quickCopyTrigger = quickCopyTrigger,
                            cvvAnchorKey = "expanded_cvv_row"
                        )

                        // One-time "Bank Logo Available" prompt for existing cards without a linked bankId
                        val availableLogoBank = remember(card.id, card.bankId, card.bankName, card.isDemo, dismissedBankLogoPromptCardIds) {
                            if (card.isDemo || card.bankId.isNotBlank() || card.bankName.isBlank() || card.id in dismissedBankLogoPromptCardIds) {
                                null
                            } else {
                                val candidate = BankCatalog.bestRecommendation(card.bankName, "")
                                if (candidate != null) {
                                    val resName = "bank_${candidate.id.trim().lowercase(Locale.ROOT)}"
                                    val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                                    if (resId != 0) candidate else null
                                } else {
                                    null
                                }
                            }
                        }

                        if (availableLogoBank != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bank_logo_available_banner")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .offset(x = 2.dp, y = 2.5.dp)
                                        .background(colors.shadow, RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFDE68A))
                                        .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        BankLogoBadge(
                                            bank = availableLogoBank,
                                            size = 24.dp,
                                            cornerRadius = 6.dp,
                                            isDarkCard = false,
                                            logoHeight = 24.dp,
                                            maxLogoWidth = 72.dp
                                        )
                                        Text(
                                            text = "A logo is now available for ${availableLogoBank.name}! Edit your card to turn on the bank logo.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF111111),
                                            lineHeight = 16.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDismissBankLogoPrompt(card.id)
                                                onEditCard(card)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AccentOrange,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(10.dp))
                                                .testTag("bank_logo_prompt_edit_button")
                                        ) {
                                            Text(
                                                text = "Edit Card",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDismissBankLogoPrompt(card.id)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = Color(0xFF111111)
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(10.dp))
                                                .testTag("bank_logo_prompt_dismiss_button")
                                        ) {
                                            Text(
                                                text = "Dismiss",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val billingLabel = card.formattedBillingDay
                        val creditLimitLabel = card.normalizedCreditLimit
                        if (billingLabel != null || creditLimitLabel.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("expanded_card_reminders_card")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .offset(x = 2.dp, y = 2.5.dp)
                                        .background(colors.shadow, RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surface)
                                        .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                                ) {
                                    if (billingLabel != null) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                                .testTag("expanded_billing_day_badge"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(colors.accent.copy(alpha = 0.14f))
                                                        .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.CalendarMonth,
                                                        contentDescription = "Billing due date",
                                                        tint = colors.accent,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "BILLING DUE DATE",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.6.sp,
                                                    color = colors.textSecondary
                                                )
                                            }
                                            Text(
                                                text = billingLabel,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = colors.textPrimary
                                            )
                                        }
                                    }

                                    if (billingLabel != null && creditLimitLabel.isNotEmpty()) {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = colors.border.copy(alpha = 0.18f),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }

                                    if (creditLimitLabel.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                                .testTag("expanded_credit_limit_badge"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(colors.accent.copy(alpha = 0.14f))
                                                        .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AccountBalanceWallet,
                                                        contentDescription = "Credit limit",
                                                        tint = colors.accent,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "CREDIT LIMIT",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.6.sp,
                                                    color = colors.textSecondary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Limit: $creditLimitLabel",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. Individual Copy Buttons for Card Number, Cardholder, Exp, CVV
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Row 1: Copy Number & Copy Cardholder
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeubrutalistCopyButton(
                                    label = "Card Number",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = true,
                                    copyConfirmedTrigger = numberCopyTrigger,
                                    onClick = {
                                        onCopyNumber(card)
                                        numberCopyTrigger++
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_number_button"
                                )

                                NeubrutalistCopyButton(
                                    label = "Cardholder",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    copyConfirmedTrigger = holderCopyTrigger,
                                    onClick = {
                                        onCopyCardholder(card)
                                        holderCopyTrigger++
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_cardholder_button"
                                )
                            }

                            // Row 2: Copy Exp & Copy CVV
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeubrutalistCopyButton(
                                    label = "Expiry Date",
                                    icon = Icons.Default.ContentCopy,
                                    isPrimary = false,
                                    copyConfirmedTrigger = expiryCopyTrigger,
                                    onClick = {
                                        onCopyExpiry(card)
                                        expiryCopyTrigger++
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_expiry_button"
                                )

                                NeubrutalistCopyButton(
                                    label = if (isCvvRevealed) "CVV: ${card.cvv}" else "Copy CVV",
                                    icon = if (isCvvRevealed) Icons.Default.ContentCopy else Icons.Default.Lock,
                                    isPrimary = false,
                                    copyConfirmedTrigger = cvvCopyTrigger,
                                    onClick = {
                                        onCopyCvv(card) { cvvCopyTrigger++ }
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "copy_cvv_button"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 4. Horizontal Wallet Bottom Stack (Matching Image 2 in render)
                    HorizontalWalletBottomStack(
                        cards = allCards,
                        onSelectCard = onSelectOtherCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }
            }
        }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Delete Card?",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove ${card.nickname.ifBlank { card.displayBankOrNetwork }} (*${card.last4}) from your vault?",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCard(card)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.secondaryActionBg,
                        contentColor = colors.secondaryActionContent
                    )
                ) {
                    Text("Cancel", color = colors.secondaryActionContent)
                }
            }
        )
    }

    // Demo Card Edit Restriction Popup
    if (showDemoEditRestrictedDialog) {
        DemoCardEditRestrictedDialog(
            onDismiss = { showDemoEditRestrictedDialog = false }
        )
    }
}

/**
 * Beautiful, horizontally aligned wallet stack at the bottom of Expanded View,
 * matching image.png exactly. Each card strip peeks out with clean rounded corners,
 * borders, colors, and typography.
 */
@Composable
fun HorizontalWalletBottomStack(
    cards: List<CreditCard>,
    onSelectCard: (CreditCard) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cards.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors

    Column(
        modifier = modifier.testTag("wallet_bottom_stack"),
        verticalArrangement = Arrangement.spacedBy((-6).dp)
    ) {
        cards.forEachIndexed { index, cardItem ->
            val isFirst = index == 0
            val isLast = index == cards.lastIndex
            val cardShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isLast) 18.dp else 4.dp,
                bottomEnd = if (isLast) 18.dp else 4.dp
            )
            val textColor = cardItem.colorTheme.textColor

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLast) 46.dp else 40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCard(cardItem)
                        }
                    )
                    .testTag("wallet_stack_tab_${cardItem.id}")
            ) {
                // Drop shadow behind tab
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(colors.shadow, cardShape)
                )

                // Main Tab Body
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(cardShape)
                        .background(cardItem.colorTheme.primaryColor)
                        .border(1.5.dp, colors.border, cardShape)
                ) {
                    // Patterned texture if applicable
                    if (cardItem.colorTheme.isPatterned) {
                        CardPatternBackground(
                            theme = cardItem.colorTheme,
                            compact = true
                        )
                    }

                    // Tab Info: Last 4 digits + Bank on left, Expiry & Network Logo on right
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (cardItem.isPinned) {
                                CardPinBadge(
                                    compact = true,
                                    testTag = "bottom_stack_pin_badge_${cardItem.id}"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = "*${cardItem.last4}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = CardNumberFontFamily,
                                letterSpacing = (-0.5).sp,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (cardItem.bankName.isNotBlank()) {
                                Text(
                                    text = "• ${cardItem.bankName.uppercase()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = textColor.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .padding(start = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "• ${cardItem.cardType.badgeLabel}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = textColor.copy(alpha = 0.7f),
                                modifier = Modifier.padding(start = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                            if (cardItem.isDemo) {
                                Spacer(modifier = Modifier.width(5.dp))
                                DemoCardsTag(
                                    borderAccent = textColor.copy(alpha = 0.45f),
                                    compact = true,
                                    testTag = "bottom_stack_demo_cards_tag_${cardItem.id}"
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Exp. ${cardItem.expiryDate}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CardNumberFontFamily,
                                color = textColor.copy(alpha = 0.85f),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            CardNetworkBadge(
                                network = cardItem.network,
                                isDarkCard = cardItem.colorTheme.isDarkCard,
                                width = 42.dp,
                                height = 22.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
