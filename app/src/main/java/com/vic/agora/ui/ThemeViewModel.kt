package com.vic.agora.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vic.agora.data.ThemePreferences
import com.vic.agora.ui.theme.ThemeOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val themePreferences = ThemePreferences(application)
    private val _themeOption = MutableStateFlow(ThemeOption.System)
    val themeOption: StateFlow<ThemeOption> = _themeOption.asStateFlow()

    init {
        // Load saved theme preference when ViewModel is created
        viewModelScope.launch {
            themePreferences.themeFlow.collectLatest { savedTheme ->
                _themeOption.value = savedTheme
            }
        }
    }

    fun setTheme(option: ThemeOption) {
        _themeOption.value = option
        // Save theme preference when it changes
        viewModelScope.launch {
            themePreferences.saveTheme(option)
        }
    }
    
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ThemeViewModel::class.java)) {
                return ThemeViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}