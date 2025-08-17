package com.istudio.tunify.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.istudio.tunify.core.preferences.service.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainActivityVM @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    var uiState = mutableStateOf<MainUiState>(MainUiState.Idle)
        private set
}

/**
 * Represents the different states of the UI related to permissions.
 */
sealed class MainUiState {
    data object Idle: MainUiState()
}