package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.istudio.tunify.core.domain.util.DataError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.domain.FetchAllPagedCountriesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedLanguagesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsUseCase

@HiltViewModel
class RadioListScreenVm @Inject constructor(
    private val fetchAllPagedStationsUseCase: FetchAllPagedStationsUseCase,
    private val fetchAllPagedCountriesUseCase: FetchAllPagedCountriesUseCase,
    private val fetchAllPagedLanguagesUseCase: FetchAllPagedLanguagesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    val radioStations = fetchAllPagedStationsUseCase()
    val countries = fetchAllPagedCountriesUseCase()
    val languages = fetchAllPagedLanguagesUseCase()
}

sealed class UiState {
    data object Loading : UiState()
    data class Success(val data: PagingData<RadioStation>) : UiState()
    data class Error(val error: DataError) : UiState()
}