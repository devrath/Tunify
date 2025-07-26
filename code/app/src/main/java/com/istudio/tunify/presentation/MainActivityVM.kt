package com.istudio.tunify.presentation

import android.app.Activity
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.location.services.location.LocationService
import com.istudio.tunify.core.location.services.permission.PermissionHandlerService
import com.istudio.tunify.core.preferences.service.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityVM @Inject constructor(
    private val permissionHandler: PermissionHandlerService,
    private val locationService: LocationService,
    private val userPreferences: UserPreferences
) : ViewModel() {

    var uiState = mutableStateOf<MainUiState>(MainUiState.Idle)
        private set

    /**
     * Checks the current permission status and updates the UI state.
     * This should be called when the app starts or resumes.
     * @param activity The current activity, required for rationale checks.
     * @param onRequestPermission A lambda to trigger the system permission prompt.
     */
    fun onAppStart(activity: Activity, onRequestPermission: () -> Unit) {
        when {
            permissionHandler.isPermissionGranted() -> {
                uiState.value = MainUiState.PermissionGranted
            }
            permissionHandler.shouldShowRationale(activity) -> {
                uiState.value = MainUiState.ShowRationale
            }
            // Note: isPermanentlyDenied is just !isPermissionGranted && !shouldShowRationale,
            // so we can combine the logic for both the initial request and a permanent denial.
            else -> {
                uiState.value = MainUiState.RequestingPermission
                onRequestPermission()
            }
        }
    }

    /**
     * Updates the UI state based on the result from the permission prompt.
     * @param granted True if the user granted the permission, false otherwise.
     * @param activity The current activity, needed to check for permanent denial.
     */
    fun onPermissionResult(granted: Boolean, activity: Activity) {
        if (granted) {
            uiState.value = MainUiState.PermissionGranted
        } else {
            // If permission was denied, check if it was denied permanently.
            uiState.value = if (permissionHandler.isPermanentlyDenied(activity)) {
                MainUiState.PermissionPermanentlyDenied
            } else {
                // User denied once, but can be asked again.
                // We show the rationale to explain why we need it.
                MainUiState.ShowRationale
            }
        }
    }

    fun saveUserLocation() {
        viewModelScope.launch {
            locationService.getCurrentLocation().let { location ->
                userPreferences.setLocation(location?.latitude ?: 0.0, location?.longitude ?: 0.0)
                navigateToRadio()
            }
        }
    }

    private fun navigateToRadio() {
        uiState.value = MainUiState.NavigateToRadio
    }
}

/**
 * Represents the different states of the UI related to permissions.
 */
sealed class MainUiState {
    data object Idle: MainUiState()
    data object RequestingPermission: MainUiState()
    data object PermissionGranted: MainUiState()
    data object ShowRationale: MainUiState()
    data object PermissionPermanentlyDenied: MainUiState()
    data object NavigateToRadio: MainUiState()
}