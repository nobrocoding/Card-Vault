package com.example.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SecureClipboardManager {
    private var autoClearJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _countdownSeconds = MutableStateFlow<Int?>(null)
    val countdownSeconds: StateFlow<Int?> = _countdownSeconds.asStateFlow()

    private val _clipboardStatusMessage = MutableStateFlow<String?>(null)
    val clipboardStatusMessage: StateFlow<String?> = _clipboardStatusMessage.asStateFlow()

    fun copyToClipboard(
        context: Context,
        label: String,
        content: String,
        toastMessage: String = "Copied to clipboard! Clears in 45s",
        durationSeconds: Int = 45
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, content).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
        }
        clipboard.setPrimaryClip(clip)

        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()

        // Cancel previous timer if any
        autoClearJob?.cancel()
        autoClearJob = null

        if (durationSeconds <= 0) {
            _countdownSeconds.value = null
            _clipboardStatusMessage.value = "Copied (auto-clear off)"
            return
        }

        val durationLabel = if (durationSeconds >= 60 && durationSeconds % 60 == 0) {
            "${durationSeconds / 60} min"
        } else {
            "${durationSeconds}s"
        }
        _clipboardStatusMessage.value = "Clipboard active ($durationLabel)"

        autoClearJob = scope.launch {
            for (sec in durationSeconds downTo 1) {
                _countdownSeconds.value = sec
                delay(1000L)
            }
            // Clear clipboard
            clearClipboard(context)
            _countdownSeconds.value = null
            _clipboardStatusMessage.value = "Clipboard sanitized for security"
            Toast.makeText(context, "CardVault: Clipboard cleared for security", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelAutoClear() {
        autoClearJob?.cancel()
        autoClearJob = null
        _countdownSeconds.value = null
        _clipboardStatusMessage.value = null
    }

    fun clearClipboard(context: Context) {
        autoClearJob?.cancel()
        autoClearJob = null
        _countdownSeconds.value = null
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            clipboard.clearPrimaryClip()
        } else {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
    }
}
