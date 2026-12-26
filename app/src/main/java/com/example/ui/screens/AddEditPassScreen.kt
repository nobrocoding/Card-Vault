package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PassBarcodeFormat
import com.example.model.PassCategory
import com.example.model.PassColorTheme
import com.example.model.PassDateHelper
import com.example.model.VaultPass
import com.example.ui.components.PassCardVisual
import com.example.ui.components.PassQrScannerSheet
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultTheme
import com.example.util.DecodedBarcodeResult
import com.example.util.PassBarcodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditPassScreen(
    initialPass: VaultPass? = null,
    onBeforePhotoPicker: () -> Unit = {},
    onBack: () -> Unit,
    onSave: (
        title: String,
        issuer: String,
        category: PassCategory,
        codeValue: String,
        barcodeFormat: PassBarcodeFormat,
        eventDate: String,
        autoDeleteDate: String,
        colorTheme: PassColorTheme,
        isPinned: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colors = VaultTheme.colors
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var title by remember(initialPass?.id) { mutableStateOf(initialPass?.title ?: "") }
    var issuer by remember(initialPass?.id) { mutableStateOf(initialPass?.issuer ?: "") }
    var category by remember(initialPass?.id) {
        mutableStateOf(initialPass?.category ?: PassCategory.LOYALTY)
    }
    var codeValue by remember(initialPass?.id) { mutableStateOf(initialPass?.codeValue ?: "") }
    var isQrCodeMode by remember(initialPass?.id) {
        mutableStateOf(initialPass?.barcodeFormat?.isSquare ?: true)
    }
    var scannedBarcodeHint by remember(initialPass?.id) {
        mutableStateOf(initialPass?.barcodeFormat?.takeUnless { it.isSquare })
    }
    var userManuallyPickedMode by remember(initialPass?.id) {
        mutableStateOf(initialPass != null)
    }
    var showInAppScanner by remember { mutableStateOf(false) }
    var isDecodingImage by remember { mutableStateOf(false) }
    var scanStatusMessage by remember { mutableStateOf<String?>(null) }
    var isScanStatusSuccess by remember { mutableStateOf(false) }

    val effectiveBarcodeFormat = remember(isQrCodeMode, codeValue, scannedBarcodeHint) {
        if (isQrCodeMode) {
            PassBarcodeFormat.QR_CODE
        } else {
            PassBarcodeGenerator.detectBarcodeFormat(codeValue, scannedBarcodeHint)
        }
    }

    fun applyDecodedResult(decoded: DecodedBarcodeResult, sourceVerb: String) {
        codeValue = decoded.payload.take(1024)
        isQrCodeMode = decoded.format == PassBarcodeFormat.QR_CODE
        scannedBarcodeHint = decoded.format.takeUnless { it.isSquare }
        userManuallyPickedMode = true
        isScanStatusSuccess = true
        scanStatusMessage = if (decoded.wasMapped) {
            "$sourceVerb ${decoded.originalFormatName} (auto-set to ${decoded.format.displayName})."
        } else {
            "$sourceVerb ${decoded.format.displayName}!"
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        Toast.makeText(context, "Code captured offline!", Toast.LENGTH_SHORT).show()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showInAppScanner = true
        } else {
            isScanStatusSuccess = false
            scanStatusMessage = "Camera permission is needed for in-app scanning. You can allow it in Settings or import from an image."
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isDecodingImage = true
        scanStatusMessage = null
        scope.launch {
            val decoded = withContext(Dispatchers.Default) {
                try {
                    PassBarcodeGenerator.decodeFromUri(context, uri)
                } catch (_: Throwable) {
                    null
                }
            }
            isDecodingImage = false
            if (decoded != null) {
                applyDecodedResult(decoded, "Imported")
            } else {
                isScanStatusSuccess = false
                scanStatusMessage = "No QR code or barcode found in that image. Try cropping closer or enter manually."
                Toast.makeText(context, "No code found in image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var eventDate by remember(initialPass?.id) { mutableStateOf(initialPass?.eventDate ?: "") }
    var autoDeleteDate by remember(initialPass?.id) {
        mutableStateOf(initialPass?.autoDeleteDate ?: "")
    }
    var colorTheme by remember(initialPass?.id) {
        mutableStateOf(initialPass?.colorTheme ?: PassColorTheme.TICKET_AMBER)
    }
    var isPinned by remember(initialPass?.id) { mutableStateOf(initialPass?.isPinned ?: false) }

    val previewPass = remember(
        initialPass?.id, title, issuer, category, codeValue, effectiveBarcodeFormat,
        eventDate, autoDeleteDate, colorTheme, isPinned
    ) {
        VaultPass(
            id = initialPass?.id ?: 0L,
            title = title,
            issuer = issuer,
            category = category,
            codeValue = codeValue,
            barcodeFormat = effectiveBarcodeFormat,
            eventDate = eventDate,
            autoDeleteDate = autoDeleteDate,
            colorTheme = colorTheme,
            isPinned = isPinned
        )
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentOrange,
        unfocusedBorderColor = colors.border,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = AccentOrange,
        focusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.7f)
    )

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .testTag("add_edit_pass_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("add_edit_pass_back")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.5.dp, colors.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = if (initialPass != null) "Edit Pass / Ticket" else "New Pass / Ticket",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = colors.textPrimary
                )

                // Pin toggle button
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isPinned = !isPinned
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pass_pin_toggle")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isPinned) AccentOrange else colors.surface)
                            .border(1.5.dp, colors.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = if (isPinned) "Unpin pass" else "Pin pass",
                            tint = if (isPinned) Color.White else colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live ticket-stub preview
                PassCardVisual(
                    pass = previewPass,
                    isPreview = true
                )

                // Pass Theme Picker (5 dedicated themes)
                SectionLabel("PASS THEME")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PassColorTheme.entries.forEach { theme ->
                        val isSelected = theme == colorTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) colors.surface else Color.Transparent)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AccentOrange else colors.border.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    colorTheme = theme
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("pass_theme_${theme.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.backgroundColor)
                                    .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected ${theme.title}",
                                        tint = theme.textColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = theme.title.split(" ").first(),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Category Chips
                SectionLabel("CATEGORY")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PassCategory.entries.forEach { cat ->
                        val isSelected = cat == category
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) colors.selectedChipBg else colors.surface)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = colors.border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    category = cat
                                    if (!userManuallyPickedMode &&
                                        (cat == PassCategory.MOVIE_TICKET || cat == PassCategory.EVENT_BOARDING)
                                    ) {
                                        isQrCodeMode = true
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("pass_category_${cat.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.displayName,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Title / Event / Store Name
                SectionLabel("TITLE / EVENT / STORE NAME *")
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 64) title = it },
                    placeholder = { Text("e.g. Dune: Part Two (IMAX) or Starbucks Rewards") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pass_title_input")
                )

                // Issuer / Venue / Brand
                SectionLabel("ISSUER / VENUE / BRAND")
                OutlinedTextField(
                    value = issuer,
                    onValueChange = { if (it.length <= 64) issuer = it },
                    placeholder = { Text("e.g. PVR ICON • Screen 4 • Seat G12") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pass_issuer_input")
                )

                // Code / Member ID + Offline Screenshot Import
                SectionLabel("CODE / MEMBER ID / QR PAYLOAD *")

                // Dual offline capture actions: live in-app camera scanner + zero-permission Photo Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.5.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(14.dp))
                        )
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                try {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        showInAppScanner = true
                                    } else {
                                        onBeforePhotoPicker()
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                } catch (_: Exception) {
                                    isScanStatusSuccess = false
                                    scanStatusMessage = "Unable to open camera scanner on this device. Try importing from an image instead."
                                    Toast.makeText(context, "Camera unavailable", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFDE68A),
                                contentColor = Color(0xFF111111)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(14.dp))
                                .testTag("scan_pass_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Scan Camera",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.5.dp, y = 2.5.dp)
                                .background(colors.shadow, RoundedCornerShape(14.dp))
                        )
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                try {
                                    onBeforePhotoPicker()
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                } catch (_: Exception) {
                                    isScanStatusSuccess = false
                                    scanStatusMessage = "Unable to open photo picker on this device. Please enter the code manually."
                                    Toast.makeText(context, "Could not open photo picker", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !isDecodingImage,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surface,
                                contentColor = colors.textPrimary,
                                disabledContainerColor = colors.surface.copy(alpha = 0.7f),
                                disabledContentColor = colors.textPrimary.copy(alpha = 0.7f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                                .testTag("import_pass_from_image_button")
                        ) {
                            if (isDecodingImage) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(17.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Scanning…",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "From Image",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (scanStatusMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isScanStatusSuccess) colors.successBg else colors.warningBg)
                            .border(
                                1.dp,
                                if (isScanStatusSuccess) colors.success else AccentOrange,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("import_pass_scan_status"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isScanStatusSuccess) Icons.Default.Check else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isScanStatusSuccess) colors.success else AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = scanStatusMessage.orEmpty(),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            lineHeight = 15.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = codeValue,
                    onValueChange = {
                        if (it.length <= 1024) {
                            codeValue = it
                            scannedBarcodeHint = null
                        }
                    },
                    placeholder = { Text("Enter barcode text, QR payload, or member ID") },
                    maxLines = 3,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pass_code_input")
                )

                // Simplified Code Type Selector (QR Code vs Barcode; specific format auto-detected)
                SectionLabel("CODE TYPE")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val options = listOf(
                        Triple(true, "QR Code", Icons.Default.QrCode2),
                        Triple(false, "Barcode", Icons.Default.ViewWeek)
                    )
                    options.forEach { (isQrOption, label, icon) ->
                        val isSelected = isQrCodeMode == isQrOption
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) colors.selectedChipBg else colors.surface)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = colors.border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isQrCodeMode = isQrOption
                                    userManuallyPickedMode = true
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag(if (isQrOption) "pass_mode_qr_code" else "pass_mode_barcode"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) colors.selectedChipContent else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (!isQrCodeMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("pass_auto_format_indicator"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = AccentOrange,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Auto-detected format: ${effectiveBarcodeFormat.displayName} (supports Code 128, EAN-13 & PDF417).",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }

                // Optional Event / Expiry Date
                SectionLabel("EVENT / EXPIRY DATE (OPTIONAL)")
                PassDateSelectorRow(
                    value = eventDate,
                    placeholder = "Tap to set date (or leave empty for no expiry)",
                    icon = Icons.Default.CalendarMonth,
                    testTag = "pass_event_date_picker",
                    onPick = {
                        showIsoDatePicker(context, eventDate) { picked ->
                            eventDate = picked
                        }
                    },
                    onClear = { eventDate = "" }
                )

                // Optional Auto-Delete Date
                SectionLabel("AUTO-DELETE DATE (OPTIONAL)")
                PassDateSelectorRow(
                    value = autoDeleteDate,
                    placeholder = "Automatically delete pass on or after this date",
                    icon = Icons.Default.AutoDelete,
                    testTag = "pass_auto_delete_date_picker",
                    accentTint = AccentOrange,
                    onPick = {
                        showIsoDatePicker(
                            context = context,
                            currentIso = autoDeleteDate.ifBlank { eventDate },
                            plusOneDayIfFallback = autoDeleteDate.isBlank() && eventDate.isNotBlank()
                        ) { picked ->
                            autoDeleteDate = picked
                        }
                    },
                    onClear = { autoDeleteDate = "" }
                )
                if (autoDeleteDate.isNotBlank()) {
                    Text(
                        text = "Deletes automatically on or after ${PassDateHelper.formatDisplayDate(autoDeleteDate)} (when enabled in Settings).",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 3.dp, y = 3.dp)
                            .background(colors.shadow, RoundedCornerShape(14.dp))
                    )
                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            val cleanCode = codeValue.trim()
                            if (cleanTitle.isEmpty()) {
                                Toast.makeText(context, "Please enter a title or store name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (cleanCode.isEmpty()) {
                                Toast.makeText(context, "Please enter a code or member ID", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSave(
                                cleanTitle,
                                issuer.trim(),
                                category,
                                cleanCode,
                                effectiveBarcodeFormat,
                                eventDate.trim(),
                                autoDeleteDate.trim(),
                                colorTheme,
                                isPinned
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .testTag("save_pass_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (initialPass != null) "Update Pass" else "Save Pass to Vault",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }

    if (showInAppScanner) {
        PassQrScannerSheet(
            onCodeScanned = { decoded ->
                showInAppScanner = false
                applyDecodedResult(decoded, "Scanned")
            },
            onDismiss = { showInAppScanner = false }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = VaultTheme.colors
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.9.sp,
        color = colors.textSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun PassDateSelectorRow(
    value: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    accentTint: Color? = null,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    val colors = VaultTheme.colors
    val hasValue = value.isNotBlank()
    val tint = accentTint ?: colors.textPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.5.dp, if (hasValue && accentTint != null) accentTint else colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onPick)
            .padding(start = 14.dp, end = if (hasValue) 4.dp else 14.dp, top = 6.dp, bottom = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (hasValue) tint else colors.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (hasValue) PassDateHelper.formatDisplayDate(value) else placeholder,
            fontSize = 13.sp,
            fontWeight = if (hasValue) FontWeight.Bold else FontWeight.Normal,
            color = if (hasValue) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (hasValue) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear date",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun showIsoDatePicker(
    context: Context,
    currentIso: String,
    plusOneDayIfFallback: Boolean = false,
    onPicked: (String) -> Unit
) {
    val cal = Calendar.getInstance()
    val parsed = PassDateHelper.parseIsoDate(currentIso)
    if (parsed != null) {
        cal.set(parsed.first, parsed.second - 1, parsed.third)
        if (plusOneDayIfFallback) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }
    DatePickerDialog(
        context,
        { _, year, monthZeroBased, dayOfMonth ->
            onPicked(PassDateHelper.formatIsoDate(year, monthZeroBased + 1, dayOfMonth))
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}
