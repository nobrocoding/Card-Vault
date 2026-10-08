package com.example

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import com.example.ui.CardVaultApp
import com.example.ui.CardVaultViewModel
import com.example.ui.theme.CardVaultTheme

class MainActivity : FragmentActivity() {
    private val viewModel: CardVaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CardVaultTheme {
                CardVaultApp(viewModel = viewModel, activity = this)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.lockVault()
    }
}
