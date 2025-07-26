package com.istudio.tunify.features.radio.presentation.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.features.radio.domain.FetchCountriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.domain.FetchAllStationsUseCase

@HiltViewModel
class RadioMainScreenVm @Inject constructor(
    private val fetchAllStationsUseCase: FetchAllStationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    init {
        viewModelScope.launch {
            when (val result = fetchAllStationsUseCase()) {
                is Result.Success -> {
                    _uiState.value = UiState.Success(result.data)
                }
                is Result.Error -> _uiState.value = UiState.Error(result.error)
            }
        }
    }
}

sealed class UiState {
    data object Loading : UiState()
    data class Success(val countries: List<RadioStation>) : UiState()
    data class Error(val error: DataError) : UiState()
}