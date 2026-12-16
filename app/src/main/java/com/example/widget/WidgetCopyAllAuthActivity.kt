package com.example.widget

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.example.R
import com.example.data.CardRepository
import com.example.model.CreditCard
import com.example.security.BiometricHelper
import com.example.security.SecureClipboardManager
import com.example.ui.CardVaultViewModel
import com.example.ui.ClipboardClearTimeout
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CardVaultTheme
import com.example.ui.theme.VaultTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lightweight translucent overlay Activity launched directly from the optional
 * "Copy All" button on the CardVault Home Screen widget.
 *
 * Security guarantee:
 * - Never receives sensitive card fields via Intent extras (only cardId).
 * - Always requires biometric / device credential authentication right over the home screen
 *   before decrypting & copying full card details (number, holder name, expiry, CVV).
 * - Waits for window focus after BiometricPrompt dismissal so Android 10+ clipboard writes succeed.
 */
class WidgetCopyAllAuthActivity : FragmentActivity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var authInProgress = false
    private var pendingCopyPayload: Pair<CreditCard, ClipboardClearTimeout>? = null
    private var fallbackCopyRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!authInProgress && pendingCopyPayload == null) {
            handleIncomingIntent(intent)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && pendingCopyPayload != null) {
            executePendingCopyAndFinish()
        }
    }

    override fun onDestroy() {
        fallbackCopyRunnable?.let { mainHandler.removeCallbacks(it) }
        fallbackCopyRunnable = null
        super.onDestroy()
    }

    private fun handleIncomingIntent(launchIntent: Intent?) {
        if (authInProgress) return
        authInProgress = true

        val requestedCardId = launchIntent?.getLongExtra(
            CardVaultWidgetProvider.EXTRA_CARD_ID,
            CardVaultWidgetProvider.NO_CARD_ID
        ) ?: CardVaultWidgetProvider.NO_CARD_ID

        lifecycleScope.launch {
            val repo = CardRepository(applicationContext)
            val cards = withContext(Dispatchers.IO) {
                runCatching { repo.getCardsSnapshot() }.getOrDefault(emptyList())
            }
            val targetCard = resolveTargetCard(cards, requestedCardId)
            if (targetCard == null) {
                Toast.makeText(
                    this@WidgetCopyAllAuthActivity,
                    getString(R.string.widget_auth_card_missing),
                    Toast.LENGTH_SHORT
                ).show()
                closeCleanly()
                return@launch
            }

            val clipboardTimeout = ClipboardClearTimeout.fromId(repo.getClipboardClearTimeoutId())
            val themeMode = AppThemeMode.fromId(repo.getThemeModeId())

            // Ensure this Activity is resumed & attached before presenting BiometricPrompt
            lifecycle.withResumed {
                if (BiometricHelper.isBiometricAvailable(this@WidgetCopyAllAuthActivity)) {
                    val cardTitle = targetCard.nickname.trim().ifEmpty { targetCard.displayBankOrNetwork }
                    BiometricHelper.authenticate(
                        activity = this@WidgetCopyAllAuthActivity,
                        title = getString(R.string.widget_auth_copy_title),
                        subtitle = "Verify identity to copy $cardTitle details (number, expiry & CVV)",
                        onSuccess = {
                            queueSecureCopyAndFinish(targetCard, clipboardTimeout)
                        },
                        onError = {
                            Toast.makeText(
                                this@WidgetCopyAllAuthActivity,
                                getString(R.string.widget_auth_copy_cancelled),
                                Toast.LENGTH_SHORT
                            ).show()
                            closeCleanly()
                        }
                    )
                } else {
                    // Device has no biometric or screen-lock credential enrolled:
                    // require explicit user confirmation rather than copying silently.
                    setContent {
                        val isDark = when (themeMode) {
                            AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                            AppThemeMode.LIGHT -> false
                            AppThemeMode.DARK -> true
                        }
                        CardVaultTheme(darkTheme = isDark) {
                            FallbackCopyConfirmOverlay(
                                cardLabel = targetCard.nickname.trim().ifEmpty { targetCard.displayBankOrNetwork },
                                maskedLast4 = CardVaultWidgetResolver.formatMaskedLast4(targetCard.last4),
                                onCancel = {
                                    Toast.makeText(
                                        this@WidgetCopyAllAuthActivity,
                                        getString(R.string.widget_auth_copy_cancelled),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    closeCleanly()
                                },
                                onConfirm = {
                                    queueSecureCopyAndFinish(targetCard, clipboardTimeout)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun resolveTargetCard(cards: List<CreditCard>, requestedCardId: Long): CreditCard? {
        if (requestedCardId > 0L) {
            cards.firstOrNull { it.id == requestedCardId }?.let { return it }
        }
        return cards.firstOrNull { it.isPinned && !it.isDemo }
            ?: cards.firstOrNull { it.isPinned }
            ?: cards.firstOrNull { !it.isDemo }
    }

    private fun queueSecureCopyAndFinish(card: CreditCard, timeout: ClipboardClearTimeout) {
        pendingCopyPayload = card to timeout
        if (hasWindowFocus()) {
            executePendingCopyAndFinish()
        } else {
            // Wait briefly for BiometricPrompt dialog to release window focus so Android 10+ allows clipboard write
            val runnable = Runnable {
                if (pendingCopyPayload != null) {
                    executePendingCopyAndFinish()
                }
            }
            fallbackCopyRunnable = runnable
            mainHandler.postDelayed(runnable, 350L)
        }
    }

    private fun executePendingCopyAndFinish() {
        val payload = pendingCopyPayload ?: return
        pendingCopyPayload = null
        fallbackCopyRunnable?.let { mainHandler.removeCallbacks(it) }
        fallbackCopyRunnable = null

        val (card, timeout) = payload
        val shareText = CardVaultViewModel.formatFullCardDetailsForSharing(card)
        SecureClipboardManager.copyToClipboard(
            context = applicationContext,
            label = "Card Details",
            content = shareText,
            toastMessage = "Full card details copied!${timeout.copyToastSuffix()}",
            durationSeconds = timeout.durationSeconds
        )
        closeCleanly()
    }

    private fun closeCleanly() {
        authInProgress = false
        finishAndRemoveTask()
    }
}

@Composable
private fun FallbackCopyConfirmOverlay(
    cardLabel: String,
    maskedLast4: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = VaultTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCancel
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 4.dp, y = 4.dp)
                    .background(colors.shadow, RoundedCornerShape(20.dp))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(2.dp, colors.border, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentOrange.copy(alpha = 0.16f))
                            .border(1.5.dp, colors.border, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = stringResource(R.string.widget_auth_copy_title),
                            tint = AccentOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.widget_auth_copy_title),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "$cardLabel  •  $maskedLast4",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Copy the full card number, cardholder name, expiry date, and CVV to your clipboard for sharing?",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("widget_auth_cancel_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, colors.border),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.widget_config_cancel_button),
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                            .testTag("widget_auth_confirm_copy_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.widget_copy_all_label),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
