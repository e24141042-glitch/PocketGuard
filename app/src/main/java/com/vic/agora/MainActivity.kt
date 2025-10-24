package com.vic.agora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.vic.agora.ui.theme.AgoraTheme
import com.vic.agora.ui.theme.ThemeOption
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vic.agora.ui.ThemeViewModel

class MainActivity : ComponentActivity() {
    // Use the viewModels delegate with our custom factory
    private val themeViewModel: ThemeViewModel by viewModels { 
        ThemeViewModel.Factory(application) 
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeOption = themeViewModel.themeOption.collectAsStateWithLifecycle()
            AgoraTheme(themeOption = themeOption.value) {
                val factory = com.vic.agora.ui.TransactionViewModel.Factory(this)
                val viewModel: com.vic.agora.ui.TransactionViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    com.vic.agora.ui.screens.TransactionsScreen(
                        viewModel = viewModel,
                        themeViewModel = themeViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}