package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.domain.FetchAllPagedCountriesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedLanguagesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByCountryUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByLanguageUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RadioListScreenVm @Inject constructor(
    fetchAllPagedStationsUseCase: FetchAllPagedStationsUseCase,
    fetchAllPagedCountriesUseCase: FetchAllPagedCountriesUseCase,
    fetchAllPagedLanguagesUseCase: FetchAllPagedLanguagesUseCase,
    private val fetchAllPagedStationsByLanguageUseCase: FetchAllPagedStationsByLanguageUseCase,
    private val fetchAllPagedStationsByCountryUseCase: FetchAllPagedStationsByCountryUseCase
) : ViewModel() {

    // ----------------------------------
    // UI State (e.g., for global screen state)
    // ----------------------------------
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    // ----------------------------------
    // Paging Flows
    // ----------------------------------

    // All stations (default)
    val radioStations = fetchAllPagedStationsUseCase()

    // All countries
    val countries = fetchAllPagedCountriesUseCase()

    // All languages
    val languages = fetchAllPagedLanguagesUseCase()

    // Selected language (used to trigger filtered station paging)
    private val selectedLanguage = MutableStateFlow<String?>(null)

    // Selected country (used to trigger filtered station paging)
    private val selectedCountry = MutableStateFlow<String?>(null)

    // Stations filtered by selected language
    val radioStationsByLanguage: StateFlow<PagingData<RadioStation>> =
        selectedLanguage
            .filterNotNull()
            .flatMapLatest { language ->
                fetchAllPagedStationsByLanguageUseCase(language)
                    .cachedIn(viewModelScope)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = PagingData.empty()
            )

    // Stations filtered by selected language
    val radioStationsByCountry: StateFlow<PagingData<RadioStation>> =
        selectedCountry
            .filterNotNull()
            .flatMapLatest { country ->
                fetchAllPagedStationsByCountryUseCase(country)
                    .cachedIn(viewModelScope)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = PagingData.empty()
            )

    // ----------------------------------
    // Events
    // ----------------------------------

    fun onLanguageSelected(language: String) {
        selectedLanguage.value = language
    }

    fun onCountrySelected(language: String) {
        selectedCountry.value = language
    }

}

sealed class UiState {
    data object Loading: UiState()
    data class Success(val data: PagingData<RadioStation>) : UiState()
    data class Error(val error: DataError) : UiState()
}