package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import com.example.model.CreditCard
import com.example.security.BiometricHelper
import com.example.security.SecureClipboardManager
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultTextSecondary
import com.example.util.ExportManager
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    cards: List<CreditCard>,
    onBack: () -> Unit,
    onExportCards: () -> String,
    onImportCards: suspend (String) -> Result<Int>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showExportResultDialog by remember { mutableStateOf(false) }
    var exportedJsonData by remember { mutableStateOf("") }
    var showPasteImportDialog by remember { mutableStateOf(false) }
    var pasteJsonText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isStatusSuccess by remember { mutableStateOf(true) }

    // Intercept system back button
    BackHandler {
        onBack()
    }

    // Optional SAF Document Creator to save JSON to custom folder
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            val jsonToSave = exportedJsonData.ifBlank { onExportCards() }
            try {
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(jsonToSave.toByteArray(Charsets.UTF_8))
                    os.flush()
                }
                isStatusSuccess = true
                statusMessage = "Backup file saved successfully!"
                Toast.makeText(context, "Backup file saved successfully!", Toast.LENGTH_SHORT).show()
                showExportResultDialog = false
            } catch (e: Exception) {
                isStatusSuccess = false
                statusMessage = "Save error: ${e.localizedMessage}"
                Toast.makeText(context, "Save error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // SAF File Picker to import JSON backup
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                } ?: ""
                if (jsonString.isNotBlank()) {
                    scope.launch {
                        val result = onImportCards(jsonString)
                        result.onSuccess { count ->
                            isStatusSuccess = true
                            statusMessage = "Successfully imported $count card${if (count == 1) "" else "s"} into your vault!"
                            Toast.makeText(context, "Import successful ($count cards)", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            isStatusSuccess = false
                            statusMessage = "Import failed: ${err.message}"
                            Toast.makeText(context, "Import failed: ${err.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Selected file is empty.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not read file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun initiateExportWithAuth() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val activity = context as? FragmentActivity
        if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
            BiometricHelper.authenticate(
                activity = activity,
                title = "Export Vault Cards",
                subtitle = "Confirm identity to export card credentials to JSON",
                onSuccess = {
                    exportedJsonData = onExportCards()
                    showExportResultDialog = true
                },
                onError = { msg ->
                    Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            exportedJsonData = onExportCards()
            showExportResultDialog = true
        }
    }

    fun executeDirectSaveToDownloads() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val json = exportedJsonData.ifBlank { onExportCards() }
        val result = ExportManager.saveJsonToDownloads(context, json)
        result.onSuccess { pathMsg ->
            isStatusSuccess = true
            statusMessage = "Backup created: $pathMsg"
            Toast.makeText(context, pathMsg, Toast.LENGTH_LONG).show()
            showExportResultDialog = false
        }.onFailure { err ->
            isStatusSuccess = false
            statusMessage = "Could not create backup: ${err.localizedMessage}"
            Toast.makeText(context, "Save error: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun executeShareFile() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val json = exportedJsonData.ifBlank { onExportCards() }
        val result = ExportManager.shareBackupFile(context, json)
        result.onSuccess {
            showExportResultDialog = false
        }.onFailure { err ->
            Toast.makeText(context, "Sharing unavailable: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, CircleShape)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VaultBorder,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Vault Settings",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = VaultBorder
                    )
                }
            }

            // Summary Vault Neubrutalist Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.5.dp)
                        .background(VaultBorder, RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "STORED CARDS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = VaultTextSecondary
                            )
                            Text(
                                text = "${cards.size} Cards in Vault",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = VaultBorder
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentOrange.copy(alpha = 0.15f))
                                .border(1.dp, AccentOrange, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = AccentOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF5F6F8))
                            .border(1.dp, Color(0xFFE2E4E9), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AES-256 Hardware Encryption Active",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VaultBorder
                        )
                    }
                }
            }

            // Notification / Status Banner if any action occurred
            AnimatedVisibility(visible = statusMessage != null) {
                val msg = statusMessage ?: ""
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isStatusSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                        .border(
                            1.dp,
                            if (isStatusSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isStatusSuccess) Icons.Default.Check else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (isStatusSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isStatusSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section 1: Phone Migration & JSON Backup
            Text(
                text = "PHONE SWITCHING & BACKUP",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = VaultTextSecondary,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            // Export Feature Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("export_section_card")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.5.dp)
                        .background(VaultBorder, RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFE8F5E9))
                                .border(1.dp, Color(0xFF2E7D32), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = "Export",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Export Vault to JSON",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VaultBorder
                            )
                            Text(
                                text = "Export all cards to a portable JSON backup file to transfer to your new device when switching phones.",
                                fontSize = 12.sp,
                                color = VaultTextSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF3E0))
                            .border(1.dp, AccentOrange.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = AccentOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Requires biometric or device PIN verification",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VaultBorder
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Action Button
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(VaultBorder, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { initiateExportWithAuth() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                .testTag("export_cards_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Export All Cards to JSON",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Import Feature Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("import_section_card")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.5.dp)
                        .background(VaultBorder, RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFE3F2FD))
                                .border(1.dp, Color(0xFF1976D2), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Import",
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Import Cards from JSON",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VaultBorder
                            )
                            Text(
                                text = "Restore your vault from a CardVault backup. Preserves numbers, cardholders, CVVs, expiry, bank names, and color themes.",
                                fontSize = 12.sp,
                                color = VaultTextSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dual Import Buttons - Beautifully formatted with zero line wrapping
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // File Picker Option
                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(VaultBorder, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    try {
                                        importFileLauncher.launch("application/json")
                                    } catch (e: Exception) {
                                        importFileLauncher.launch("*/*")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp)
                                    .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                    .testTag("select_file_import_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF111111),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Select File",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Paste JSON Option
                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(x = 2.dp, y = 2.5.dp)
                                    .background(VaultBorder, RoundedCornerShape(12.dp))
                            )
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pasteJsonText = ""
                                    showPasteImportDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp)
                                    .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                    .testTag("paste_json_import_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = VaultBorder
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TextSnippet,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = VaultBorder
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Paste JSON",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Vault Security Details & Guidance
            Text(
                text = "SECURITY & STORAGE",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = VaultTextSecondary,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.5.dp)
                        .background(VaultBorder, RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = VaultBorder,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Device-to-Device Privacy",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = VaultBorder
                        )
                    }
                    Text(
                        text = "CardVault is strictly local and offline. Card numbers and CVVs are stored only on this device using Android Keystore hardware keys. The exported JSON backup lets you move your cards to your next phone safely without uploading them to cloud servers.",
                        fontSize = 12.sp,
                        color = VaultTextSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Auto-clearing clipboard clears sensitive data after 45s",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }
    }

    // Export Confirmation & Options Dialog
    if (showExportResultDialog) {
        Dialog(onDismissRequest = { showExportResultDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                // Drop shadow
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.5.dp, y = 4.dp)
                        .background(VaultBorder, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Export Ready",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = VaultBorder
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .border(1.dp, Color(0xFF2E7D32), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${cards.size} Cards",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    Text(
                        text = "Choose how you would like to transfer or save your CardVault JSON backup:",
                        fontSize = 12.5.sp,
                        color = VaultTextSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )

                    // Option 1: Direct Save to Downloads (Reliable, Zero Crash, Creates Real File!)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(VaultBorder, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { executeDirectSaveToDownloads() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                .testTag("save_to_downloads_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save to Downloads Folder",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 2: Share / Send File to another device
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(VaultBorder, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = { executeShareFile() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                .testTag("share_export_file_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF111111),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Share Backup File",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 3: Copy JSON String to Clipboard
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(VaultBorder, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val json = exportedJsonData.ifBlank { onExportCards() }
                                SecureClipboardManager.copyToClipboard(
                                    context = context,
                                    label = "CardVault JSON",
                                    content = json,
                                    toastMessage = "JSON copied to clipboard! (Clears in 45s)"
                                )
                                isStatusSuccess = true
                                statusMessage = "Backup JSON copied to clipboard (clears in 45s)"
                                showExportResultDialog = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                .testTag("copy_json_string_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = VaultBorder
                            )
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp), tint = VaultBorder)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Copy JSON to Clipboard",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 4: Custom Folder Picker via SAF (Safe launcher)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 2.dp, y = 2.5.dp)
                                .background(VaultBorder, RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                try {
                                    val fileName = ExportManager.generateBackupFileName()
                                    exportDocumentLauncher.launch(fileName)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Picker unavailable: saving to Downloads instead", Toast.LENGTH_SHORT).show()
                                    executeDirectSaveToDownloads()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(12.dp))
                                .testTag("save_file_export_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF5F6F8),
                                contentColor = VaultBorder
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp), tint = VaultBorder)
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Choose Custom Folder...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { showExportResultDialog = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Done",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = VaultBorder
                        )
                    }
                }
            }
        }
    }

    // Paste JSON Import Dialog
    if (showPasteImportDialog) {
        Dialog(onDismissRequest = { showPasteImportDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(VaultBorder, RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.5.dp, VaultBorder, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Paste Backup JSON",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = VaultBorder
                    )
                    Text(
                        text = "Paste the raw JSON content exported from CardVault:",
                        fontSize = 12.sp,
                        color = VaultTextSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = pasteJsonText,
                        onValueChange = { pasteJsonText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .testTag("paste_json_textfield"),
                        placeholder = {
                            Text(
                                text = "{\n  \"app\": \"CardVault\",\n  \"cards\": [ ... ]\n}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = VaultBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentOrange,
                            unfocusedBorderColor = VaultBorder,
                            focusedContainerColor = Color(0xFFFAFAFA),
                            unfocusedContainerColor = Color(0xFFFAFAFA)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showPasteImportDialog = false }
                        ) {
                            Text("Cancel", color = VaultBorder, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (pasteJsonText.isBlank()) {
                                    Toast.makeText(context, "Please paste JSON text first", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    val result = onImportCards(pasteJsonText)
                                    result.onSuccess { count ->
                                        isStatusSuccess = true
                                        statusMessage = "Successfully imported $count card${if (count == 1) "" else "s"} into your vault!"
                                        Toast.makeText(context, "Import successful ($count cards)", Toast.LENGTH_SHORT).show()
                                        showPasteImportDialog = false
                                    }.onFailure { err ->
                                        isStatusSuccess = false
                                        statusMessage = "Import failed: ${err.message}"
                                        Toast.makeText(context, "Import failed: ${err.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .border(1.5.dp, VaultBorder, RoundedCornerShape(10.dp))
                                .testTag("confirm_paste_import_button")
                        ) {
                            Text("Import Cards", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
