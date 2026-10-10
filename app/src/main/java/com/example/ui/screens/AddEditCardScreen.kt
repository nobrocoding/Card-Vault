package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardType
import com.example.model.CreditCard
import com.example.ui.components.CardHatchPatternCanvas
import com.example.ui.components.CardNetworkBadge
import com.example.ui.components.CreditCardExpandedView
import com.example.ui.theme.ActionButtonDark
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultTextPrimary
import com.example.ui.theme.VaultTextSecondary

@Composable
fun AddEditCardScreen(
    initialCard: CreditCard?,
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

    var nickname by remember { mutableStateOf(initialCard?.nickname ?: "") }
    var bankName by remember { mutableStateOf(initialCard?.bankName ?: "") }
    var holderName by remember { mutableStateOf(initialCard?.holderName ?: "ALEX JOHNSON") }
    var rawCardNumber by remember { mutableStateOf(initialCard?.cleanNumber ?: "") }
    var expiryDate by remember { mutableStateOf(initialCard?.expiryDate ?: "") }
    var cvv by remember { mutableStateOf(initialCard?.cvv ?: "") }
    var selectedColor by remember { mutableStateOf(initialCard?.colorTheme ?: CardColorTheme.BLUE) }
    var selectedNetwork by remember { mutableStateOf(initialCard?.network ?: CardNetwork.VISA) }
    var selectedCardType by remember { mutableStateOf(initialCard?.cardType ?: CardType.CREDIT) }
    val isVirtual = false
    var isCvvVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val popularBanks = remember { listOf("Chase", "HDFC Bank", "Barclays", "Citi", "State Bank", "Capital One") }

    // Live preview card object
    val previewCard = remember(nickname, bankName, holderName, rawCardNumber, expiryDate, cvv, selectedColor, selectedNetwork, selectedCardType, isVirtual) {
        CreditCard(
            id = initialCard?.id ?: 0,
            nickname = nickname.ifEmpty { "Card Preview" },
            bankName = bankName,
            holderName = holderName.ifEmpty { "ALEX JOHNSON" },
            rawNumber = rawCardNumber.ifEmpty { "4111222233335621" },
            expiryDate = expiryDate.ifEmpty { "12/28" },
            cvv = cvv.ifEmpty { "•••" },
            colorTheme = selectedColor,
            network = selectedNetwork,
            cardType = selectedCardType,
            isVirtual = isVirtual
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackground)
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
                    .background(Color.White)
                    .border(1.dp, VaultBorder, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = VaultBorder
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (initialCard != null) "Edit Card" else "Add Card",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.6).sp,
                color = VaultTextPrimary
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
                onValueChange = { bankName = it },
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
                            .background(if (isSelected) VaultBorder else Color.White)
                            .border(1.dp, VaultBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                bankName = bank
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = bank,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else VaultBorder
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
                            .background(if (isSelected) Color(0xFF111111) else Color.White)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = VaultBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedCardType = typeOption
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
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) Color.White else VaultBorder,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF111111))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = typeOption.displayName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                                color = if (isSelected) Color.White else VaultBorder
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Payment Network Selector (Visa, Mastercard, Amex, RuPay)
            FormFieldLabel("Choose Payment Network")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardNetwork.entries.forEach { networkOption ->
                    val isSelected = networkOption == selectedNetwork
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) Color(0xFF111111) else Color.White)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = VaultBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedNetwork = networkOption
                            }
                            .padding(vertical = 10.dp, horizontal = 2.dp)
                            .testTag("network_selector_${networkOption.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CardNetworkBadge(
                                network = networkOption,
                                isDarkCard = isSelected,
                                width = 44.dp,
                                height = 22.dp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = networkOption.shortCode,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                color = if (isSelected) Color.White else VaultBorder
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 3: Card Nickname
            FormFieldLabel("Card Nickname")
            NeubrutalistInputField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "Card Nickname (e.g. Personal, Shopping)",
                testTag = "input_card_nickname"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 4: Cardholder Name
            FormFieldLabel("Cardholder Name")
            NeubrutalistInputField(
                value = holderName,
                onValueChange = { holderName = it.uppercase() },
                placeholder = "Alex Johnson",
                testTag = "input_cardholder_name"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Form Field 5: Card Number
            FormFieldLabel("Card Number")
            NeubrutalistInputField(
                value = rawCardNumber,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(16)
                    rawCardNumber = filtered
                    // Auto-detect network if user hasn't explicitly chosen
                    val detected = CardNetwork.detect(filtered)
                    if (filtered.isNotEmpty()) {
                        selectedNetwork = detected
                    }
                },
                placeholder = "4111 2222 3333 5621",
                keyboardType = KeyboardType.Number,
                visualTransformation = CreditCardVisualTransformation(),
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
                        value = expiryDate,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }.take(4)
                            expiryDate = if (clean.length > 2) {
                                "${clean.take(2)}/${clean.drop(2)}"
                            } else {
                                clean
                            }
                        },
                        placeholder = "MM/YY",
                        keyboardType = KeyboardType.Number,
                        testTag = "input_expiry_date"
                    )
                }

                // CVV
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("CVV")
                    NeubrutalistInputField(
                        value = cvv,
                        onValueChange = { input ->
                            cvv = input.filter { it.isDigit() }.take(4)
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
                                    tint = VaultTextSecondary,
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
                            selectedColor = theme
                        }
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color(0xFFD32F2F),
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
                    .background(VaultBorder, RoundedCornerShape(16.dp))
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (rawCardNumber.length < 12) {
                        errorMessage = "Please enter a valid card number"
                        return@Button
                    }
                    if (expiryDate.length < 4) {
                        errorMessage = "Please enter a valid expiry date (MM/YY)"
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
                        expiryDate,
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
                    .border(1.5.dp, VaultBorder, RoundedCornerShape(16.dp))
                    .testTag("save_card_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActionButtonDark,
                    contentColor = Color.White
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
}

@Composable
fun FormFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = VaultTextPrimary,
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
                    color = VaultTextSecondary.copy(alpha = 0.6f),
                    fontSize = 15.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = VaultBorder,
                unfocusedBorderColor = VaultBorder,
                focusedTextColor = VaultTextPrimary,
                unfocusedTextColor = VaultTextPrimary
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

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(theme.primaryColor)
            .border(
                width = if (isSelected) 3.dp else 1.5.dp,
                color = if (isSelected) Color(0xFF111111) else Color(0x66111111),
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
