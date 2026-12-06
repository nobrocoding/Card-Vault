package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.components.CardHatchPatternCanvas
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.components.ExpiredCardBlockedDialog
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.ui.tour.tourAnchor
import com.example.util.CardExpiryEvaluator
import com.example.util.CardExpiryStatus

import com.example.ui.CardFormDraft

@Composable
fun AddEditCardScreen(
    initialCard: CreditCard?,
    draft: CardFormDraft? = null,
    commonNames: List<String> = emptyList(),
    onDraftChange: (CardFormDraft) -> Unit = {},
    onBack: () -> Unit,
    onSave: (
        nickname: String,
        bankName: String,
        holderName: String,
        cardNumber: String,
        expiryDate: String,
        cvv: String,
        colorTheme: CardColorTheme,
        network: CardNetwork,
        cardType: CardType,
        isVirtual: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors

    val activeDraft = draft ?: CardFormDraft(
        editingCardId = initialCard?.id,
        nickname = initialCard?.nickname ?: "",
        bankName = initialCard?.bankName ?: "",
        holderName = initialCard?.holderName ?: "",
        rawCardNumber = initialCard?.cleanNumber ?: "",
        expiryDate = initialCard?.expiryDate ?: "",
        cvv = initialCard?.cvv ?: "",
        colorTheme = initialCard?.colorTheme ?: CardColorTheme.BLUE,
        network = initialCard?.network ?: CardNetwork.VISA,
        cardType = initialCard?.cardType ?: CardType.CREDIT
    )

    val nickname = activeDraft.nickname
    val bankName = activeDraft.bankName
    val holderName = activeDraft.holderName
    val rawCardNumber = activeDraft.rawCardNumber
    val expiryDate = activeDraft.expiryDate
    val rawExpiryDigits = remember(expiryDate) {
        expiryDate.filter { it.isDigit() }.take(4)
    }
    val formattedExpiryDate = remember(rawExpiryDigits) {
        if (rawExpiryDigits.length > 2) {
            "${rawExpiryDigits.take(2)}/${rawExpiryDigits.drop(2)}"
        } else {
            rawExpiryDigits
        }
    }
    val cvv = activeDraft.cvv
    val selectedColor = activeDraft.colorTheme
    val selectedNetwork = activeDraft.network
    val selectedCardType = activeDraft.cardType
    val isVirtual = false
    var isCvvVisible by remember { mutableStateOf(false) }
    var isNetworkMenuExpanded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showExpiredBlockedDialog by remember { mutableStateOf(false) }
    var blockedExpiryDisplay by remember { mutableStateOf("") }

    val popularBanks = remember { listOf("Chase", "HDFC Bank", "Barclays", "Citi", "State Bank", "Capital One") }

    // Live preview card object
    val previewCard = remember(initialCard?.isDemo, nickname, bankName, holderName, rawCardNumber, formattedExpiryDate, cvv, selectedColor, selectedNetwork, selectedCardType, isVirtual) {
        CreditCard(
            id = initialCard?.id ?: 0,
            nickname = nickname.ifEmpty { "Card Preview" },
            bankName = bankName,
            holderName = holderName.ifEmpty { "ALEX JOHNSON" },
            rawNumber = rawCardNumber.ifEmpty { "4111222233335621" },
            expiryDate = formattedExpiryDate.ifEmpty { "12/28" },
            cvv = cvv.ifEmpty { "•••" },
            colorTheme = selectedColor,
            network = selectedNetwork,
            cardType = selectedCardType,
            isVirtual = isVirtual,
            isDemo = initialCard?.isDemo == true
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("add_card_screen")
    ) {
        // Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (initialCard != null) "Edit Card" else "Add Card",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.6).sp,
                color = colors.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Live Card Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .tourAnchor("add_edit_live_preview")
            ) {
                CreditCardExpandedView(
                    card = previewCard,
                    isCvvRevealed = true,
                    onToggleCvv = {},
                    onCopyNumber = {}
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 1: Bank Name (with quick suggestion chips)
            FormFieldLabel("Bank Name")
            NeubrutalistInputField(
                value = bankName,
                onValueChange = { onDraftChange(activeDraft.copy(bankName = it)) },
                placeholder = "Bank Name (e.g. Chase, HDFC Bank, Barclays)",
                testTag = "input_bank_name"
            )

            // Bank Quick Suggestion Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(popularBanks) { bank ->
                    val isSelected = bank.equals(bankName, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colors.selectedChipBg else colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDraftChange(activeDraft.copy(bankName = bank))
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = bank,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 2: Card Type Selector (Credit Card vs Debit Card)
            FormFieldLabel("Card Type")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CardType.entries.forEach { typeOption ->
                    val isSelected = typeOption == selectedCardType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) colors.selectedChipBg else colors.surface)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = colors.border,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDraftChange(activeDraft.copy(cardType = typeOption))
                            }
                            .padding(vertical = 12.dp, horizontal = 10.dp)
                            .testTag("card_type_selector_${typeOption.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.selectedChipContent else Color.Transparent)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(colors.selectedChipBg)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = typeOption.displayName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                                color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Payment Network Expandable Menu
            FormFieldLabel("Choose Payment Network")
            val menuBorderColor by animateColorAsState(
                targetValue = if (isNetworkMenuExpanded) colors.accent else colors.border,
                animationSpec = tween(durationMillis = 180),
                label = "networkMenuBorder"
            )
            val chevronRotation by animateFloatAsState(
                targetValue = if (isNetworkMenuExpanded) 180f else 0f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
                label = "networkChevronRotation"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(
                        width = if (isNetworkMenuExpanded) 2.dp else 1.5.dp,
                        color = menuBorderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                // Collapsed/Expanded Selector Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isNetworkMenuExpanded = !isNetworkMenuExpanded
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("payment_network_dropdown_trigger"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CardNetworkBadge(
                            network = selectedNetwork,
                            isDarkCard = colors.isDark,
                            width = 46.dp,
                            height = 24.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectedNetwork.displayName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isNetworkMenuExpanded) "Collapse payment networks" else "Expand payment networks",
                        tint = if (isNetworkMenuExpanded) colors.accent else colors.textSecondary,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }

                // Expandable Network Options List
                AnimatedVisibility(
                    visible = isNetworkMenuExpanded,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 450f)
                    ) + fadeIn(animationSpec = tween(durationMillis = 140)),
                    exit = shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f)
                    ) + fadeOut(animationSpec = tween(durationMillis = 110))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = colors.border.copy(alpha = 0.2f)
                        )
                        CardNetwork.entries.forEachIndexed { index, networkOption ->
                            val isSelected = networkOption == selectedNetwork
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .background(
                                        if (isSelected) colors.accent.copy(alpha = 0.11f) else Color.Transparent
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDraftChange(activeDraft.copy(network = networkOption))
                                        isNetworkMenuExpanded = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("network_selector_${networkOption.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CardNetworkBadge(
                                        network = networkOption,
                                        isDarkCard = colors.isDark,
                                        width = 44.dp,
                                        height = 22.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = networkOption.displayName,
                                        fontSize = 14.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) colors.accent else colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (index < CardNetwork.entries.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.75.dp,
                                    color = colors.border.copy(alpha = 0.12f),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Card Nickname
            FormFieldLabel("Card Nickname")
            NeubrutalistInputField(
                value = nickname,
                onValueChange = { onDraftChange(activeDraft.copy(nickname = it)) },
                placeholder = "Card Nickname (e.g. Personal, Shopping)",
                testTag = "input_card_nickname"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 4: Cardholder Name
            FormFieldLabel("Cardholder Name")
            NeubrutalistInputField(
                value = holderName,
                onValueChange = { onDraftChange(activeDraft.copy(holderName = it.uppercase())) },
                placeholder = "Alex Johnson",
                testTag = "input_cardholder_name"
            )

            val recommendedNames = remember(commonNames, holderName) {
                val query = holderName.trim()
                if (query.isEmpty()) {
                    commonNames
                } else {
                    val startsWith = commonNames.filter { it.startsWith(query, ignoreCase = true) }
                    val contains = commonNames.filter {
                        !it.startsWith(query, ignoreCase = true) && it.contains(query, ignoreCase = true)
                    }
                    val rest = commonNames.filter { !it.contains(query, ignoreCase = true) }
                    startsWith + contains + rest
                }
            }

            if (recommendedNames.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(recommendedNames) { index, suggestedName ->
                        val isSelected = suggestedName.equals(holderName.trim(), ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDraftChange(activeDraft.copy(holderName = suggestedName.uppercase()))
                                }
                                .testTag("common_name_chip_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) colors.selectedChipBg else colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = suggestedName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.selectedChipContent else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Tip: Add common cardholder names in Settings for 1-tap fill",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 5: Card Number
            val cardNumberTransformation = remember { CreditCardVisualTransformation() }
            val expiryDateTransformation = remember { ExpiryDateVisualTransformation() }

            FormFieldLabel("Card Number")
            NeubrutalistInputField(
                value = rawCardNumber,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(16)
                    val detected = CardNetwork.detectOrNull(filtered)
                    onDraftChange(
                        activeDraft.copy(
                            rawCardNumber = filtered,
                            network = detected ?: activeDraft.network
                        )
                    )
                },
                placeholder = "4111 2222 3333 5621",
                keyboardType = KeyboardType.Number,
                visualTransformation = cardNumberTransformation,
                testTag = "input_card_number"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Row for Expiry & CVV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Expiry Date (MM/YY)
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("Expiry Date (MM/YY)")
                    NeubrutalistInputField(
                        value = rawExpiryDigits,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }.take(4)
                            errorMessage = null
                            onDraftChange(activeDraft.copy(expiryDate = clean))
                        },
                        placeholder = "MM/YY",
                        keyboardType = KeyboardType.Number,
                        visualTransformation = expiryDateTransformation,
                        testTag = "input_expiry_date"
                    )
                    if (rawExpiryDigits.length == 4) {
                        val liveExpiryStatus = CardExpiryEvaluator.evaluate(formattedExpiryDate)
                        when (liveExpiryStatus) {
                            CardExpiryStatus.EXPIRED -> {
                                Text(
                                    text = "Expired card cannot be added",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.danger,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("expiry_inline_expired_warning")
                                )
                            }
                            CardExpiryStatus.EXPIRING_THIS_MONTH -> {
                                Text(
                                    text = "Expires this month (allowed)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AccentOrange,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("expiry_inline_this_month_note")
                                )
                            }
                            else -> Unit
                        }
                    }
                }

                // CVV
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("CVV")
                    NeubrutalistInputField(
                        value = cvv,
                        onValueChange = { input ->
                            onDraftChange(activeDraft.copy(cvv = input.filter { it.isDigit() }.take(4)))
                        },
                        placeholder = "•••",
                        keyboardType = KeyboardType.NumberPassword,
                        visualTransformation = if (isCvvVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isCvvVisible = !isCvvVisible
                            }) {
                                Icon(
                                    imageVector = if (isCvvVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle CVV Visibility",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        testTag = "input_cvv"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Customizable color palette picker
            FormFieldLabel("Customizable color")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(CardColorTheme.entries) { theme ->
                    ColorSwatchCircle(
                        theme = theme,
                        isSelected = theme == selectedColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDraftChange(activeDraft.copy(colorTheme = theme))
                        }
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = colors.danger,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Bottom Fixed "Save Card" Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("save_card_button_container")
        ) {
            // Drop shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 3.dp, y = 4.dp)
                    .background(colors.shadow, RoundedCornerShape(16.dp))
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (rawCardNumber.length < 12) {
                        errorMessage = "Please enter a valid card number"
                        return@Button
                    }
                    val monthNum = rawExpiryDigits.take(2).toIntOrNull()
                    if (rawExpiryDigits.length < 4 || monthNum == null || monthNum !in 1..12) {
                        errorMessage = "Please enter a valid expiry date (MM/YY)"
                        return@Button
                    }
                    // Fetch current device date and reject already-expired cards (allow cards expiring this month)
                    if (CardExpiryEvaluator.isExpired(formattedExpiryDate)) {
                        errorMessage = "This card has already expired ($formattedExpiryDate) and cannot be added."
                        blockedExpiryDisplay = formattedExpiryDate
                        showExpiredBlockedDialog = true
                        return@Button
                    }
                    if (cvv.length < 3) {
                        errorMessage = "Please enter CVV"
                        return@Button
                    }
                    errorMessage = null
                    onSave(
                        nickname,
                        bankName,
                        holderName,
                        rawCardNumber,
                        formattedExpiryDate,
                        cvv,
                        selectedColor,
                        selectedNetwork,
                        selectedCardType,
                        isVirtual
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .border(1.5.dp, colors.border, RoundedCornerShape(16.dp))
                    .testTag("save_card_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionContent
                )
            ) {
                Text(
                    text = "Save Card",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }

    if (showExpiredBlockedDialog) {
        ExpiredCardBlockedDialog(
            expiryDate = blockedExpiryDisplay,
            onDismiss = { showExpiredBlockedDialog = false }
        )
    }
}

@Composable
fun FormFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = VaultTheme.colors.textPrimary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun NeubrutalistInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String = ""
) {
    val colors = VaultTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = colors.textSecondary.copy(alpha = 0.6f),
                    fontSize = 15.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.border,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ColorSwatchCircle(
    theme: CardColorTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val size = 42.dp
    val colors = VaultTheme.colors

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(theme.primaryColor)
            .border(
                width = if (isSelected) 3.dp else 1.5.dp,
                color = if (isSelected) colors.textPrimary else colors.border.copy(alpha = 0.6f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("swatch_${theme.name}"),
        contentAlignment = Alignment.Center
    ) {
        if (theme.isPatterned) {
            CardHatchPatternCanvas(
                lineColor = Color(0xFF2C2F36).copy(alpha = 0.6f),
                spacing = 5.dp
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = theme.textColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * VisualTransformation that spaces card numbers into 4x4 groups
 */
class CreditCardVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 16) text.text.substring(0..15) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i % 4 == 3 && i != 15) {
                out += " "
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val spaces = (offset - 1) / 4
                return (offset + spaces).coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val spaces = offset / 5
                return (offset - spaces).coerceAtMost(text.length)
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

/**
 * VisualTransformation that formats 4-digit expiry input as MM/YY
 * without mutating the underlying text buffer or causing IME cursor jumps.
 */
class ExpiryDateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.take(4)
        val out = if (digits.length > 2) {
            "${digits.substring(0, 2)}/${digits.substring(2)}"
        } else {
            digits
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return if (digits.length > 2 && clamped > 2) {
                    clamped + 1
                } else {
                    clamped
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, out.length)
                return if (digits.length > 2 && clamped > 2) {
                    (clamped - 1).coerceAtMost(digits.length)
                } else {
                    clamped.coerceAtMost(digits.length)
                }
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}
