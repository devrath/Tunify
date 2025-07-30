package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.domain.util.DataError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.domain.FetchAllStationsUseCase

@HiltViewModel
class RadioListScreenVm @Inject constructor(
    private val fetchAllStationsUseCase: FetchAllStationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    init {
        initialize()
    }

    fun initialize() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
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