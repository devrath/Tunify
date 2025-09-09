package com.istudio.tunify.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.onError
import com.istudio.tunify.core.common.error.onSuccess
import com.istudio.tunify.features.radio.domain.ConnectivityUseCase
import com.istudio.tunify.features.radio.domain.FetchInitialStationsUseCase
import com.istudio.tunify.features.radio.domain.FetchUserLocationUseCase
import com.istudio.tunify.features.radio.domain.SaveLocationToPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityVM @Inject constructor(
    private val getAllStations: FetchInitialStationsUseCase,
    private val connectivityUseCase: ConnectivityUseCase,
    private val fetchUserLocationUseCase: FetchUserLocationUseCase,
    private val saveLocationToPreferencesUseCase: SaveLocationToPreferencesUseCase
) : ViewModel() {

    var uiState = mutableStateOf<MainUiState>(MainUiState.Idle)
        private set

    fun syncData() = viewModelScope.launch {
        // 1) Ensure connectivity and (if connected) fetch & save location
        val canProceed = ensureConnectivityAndLocation()
        if (!canProceed) {
            uiState.value = MainUiState.NoConnectivity
            return@launch
        }

        // 2) Load initial stations
        uiState.value = MainUiState.Loading
        getAllStations("")
            .onSuccess { uiState.value = MainUiState.Success }
            .onError   { err -> uiState.value = MainUiState.Error(err) }
    }

    fun displayPermissionScreen() {
        uiState.value = MainUiState.DisplayLocationPermissionScreen
    }

    /** Checks connectivity; if connected, fetches & saves location (best-effort). */
    private suspend fun ensureConnectivityAndLocation(): Boolean {
        if (!connectivityUseCase()) return false

        // Best-effort: location fetch should never block station fetch on failure
        runCatching {
            val location = fetchUserLocationUseCase()
            if (location != null) {
                saveLocationToPreferencesUseCase(location.first to location.second)
            }
        }
        return true
    }
}

/**
 * Represents the different states of the UI related to permissions.
 */
sealed class MainUiState {
    data object Idle : MainUiState()
    data object NoConnectivity : MainUiState()
    data object DisplayLocationPermissionScreen : MainUiState()
    data object Loading : MainUiState()
    data object Success : MainUiState()
    data class Error(val error: AppError) : MainUiState()
}