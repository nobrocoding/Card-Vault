package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CreditCard
import com.example.security.BiometricHelper
import com.example.ui.screens.AddEditCardScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.ExpandedCardModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen

@Composable
fun CardVaultApp(
    viewModel: CardVaultViewModel = viewModel(),
    activity: FragmentActivity? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val isSortedByBank by viewModel.isSortedByBank.collectAsStateWithLifecycle()
    val selectedCard by viewModel.selectedCard.collectAsStateWithLifecycle()
    val isAddEditOpen by viewModel.isAddEditScreenOpen.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val editingCard by viewModel.cardBeingEdited.collectAsStateWithLifecycle()
    val showWelcomeScreen by viewModel.showWelcomeScreen.collectAsStateWithLifecycle()
    val isCvvRevealed by viewModel.isCvvRevealed.collectAsStateWithLifecycle()
    val clipboardCountdown by viewModel.clipboardCountdown.collectAsStateWithLifecycle()

    // Observe app lifecycle to lock vault automatically when stopped/backgrounded/exited
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.lockVault()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle back button presses gracefully
    BackHandler(enabled = isSettingsOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissSettings()
    }

    BackHandler(enabled = isAddEditOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissAddEditScreen()
    }

    BackHandler(enabled = selectedCard != null && !isAddEditOpen && !isSettingsOpen) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.dismissExpandedView()
    }

    // When on welcome/lock screen, pressing back exits the app instead of bypassing the lock
    BackHandler(enabled = showWelcomeScreen && !isAddEditOpen && !isSettingsOpen && selectedCard == null) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        activity?.finish()
    }

    // When on unlocked BrowseScreen, pressing back locks the vault and finishes activity
    BackHandler(enabled = !showWelcomeScreen && !isAddEditOpen && !isSettingsOpen && selectedCard == null) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.lockVault()
        activity?.finish()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (showWelcomeScreen) {
            HomeScreen(
                cards = cards,
                onGetStarted = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "Unlock CardVault",
                            subtitle = "Authenticate to access payment cards",
                            onSuccess = { viewModel.dismissWelcomeScreen() },
                            onError = { msg ->
                                Toast.makeText(context, "Authentication: $msg", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.dismissWelcomeScreen()
                    }
                }
            )
        } else {
            BrowseScreen(
                cards = cards,
                onCardClick = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectCard(card)
                },
                onAddCardClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.openAddCard()
                },
                onLockVaultClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.openWelcomeScreen()
                },
                onSettingsClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.openSettings()
                },
                isSortedByBank = isSortedByBank,
                onToggleSortByBank = {
                    viewModel.toggleSortByBank()
                },
                clipboardCountdown = clipboardCountdown
            )
        }

        // Overlay: Expanded Card View (Screen 2)
        if (selectedCard != null && !isAddEditOpen && !showWelcomeScreen) {
            ExpandedCardModal(
                card = selectedCard,
                allCards = cards,
                isCvvRevealed = isCvvRevealed,
                onToggleCvv = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (!isCvvRevealed && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "CVV Security Check",
                            subtitle = "Verify identity to reveal CVV",
                            onSuccess = { viewModel.toggleCvvReveal() },
                            onError = {
                                Toast.makeText(context, "Verification needed to reveal CVV", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.toggleCvvReveal()
                    }
                },
                onCopyNumber = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyCardNumber(context, card)
                },
                onCopyCardholder = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyCardholder(context, card)
                },
                onCopyExpiry = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.copyExpiry(context, card)
                },
                onCopyCvv = { card ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!isCvvRevealed && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "CVV Security Check",
                            subtitle = "Verify identity to copy CVV",
                            onSuccess = {
                                viewModel.revealCvv()
                                viewModel.copyCvv(context, card)
                            },
                            onError = {
                                Toast.makeText(context, "Verification needed to copy CVV", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.copyCvv(context, card)
                    }
                },
                onSelectOtherCard = { otherCard ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectCard(otherCard)
                },
                onEditCard = { cardToEdit ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.openEditCard(cardToEdit)
                },
                onDeleteCard = { cardToDelete ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.deleteCard(cardToDelete)
                },
                onDismiss = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissExpandedView()
                }
            )
        }

        // Overlay: Add/Edit Card Screen (Screen 3)
        if (isAddEditOpen) {
            AddEditCardScreen(
                initialCard = editingCard,
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissAddEditScreen()
                },
                onSave = { nickname, bankName, holder, number, exp, cvv, color, network, cardType, isVirtual ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.saveCard(nickname, bankName, holder, number, exp, cvv, color, network, cardType, isVirtual)
                    Toast.makeText(context, "${cardType.displayName} securely saved to vault", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Overlay: Settings Screen (Screen 4)
        if (isSettingsOpen) {
            SettingsScreen(
                cards = cards,
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.dismissSettings()
                },
                onExportCards = {
                    viewModel.exportCardsJson()
                },
                onImportCards = { jsonString ->
                    viewModel.importCardsJson(jsonString)
                }
            )
        }
    }
}
