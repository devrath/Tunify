package com.istudio.tunify.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.onError
import com.istudio.tunify.core.common.error.onSuccess
import com.istudio.tunify.features.radio.domain.FetchInitialStationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityVM @Inject constructor(
    private val getAllStations: FetchInitialStationsUseCase
) : ViewModel() {

    var uiState = mutableStateOf<MainUiState>(MainUiState.Idle)
        private set

    fun syncData() = viewModelScope.launch {
        uiState.value = MainUiState.Loading
        getAllStations("")
            .onSuccess { uiState.value = MainUiState.Success }
            .onError   { err -> uiState.value = MainUiState.Error(err) }
    }
}

/**
 * Represents the different states of the UI related to permissions.
 */
sealed class MainUiState {
    data object Idle : MainUiState()
    data object Loading : MainUiState()
    data object Success : MainUiState()
    data class Error(val error: AppError) : MainUiState()
}