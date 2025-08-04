package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.domain.FetchAllPagedCountriesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedLanguagesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByCountryUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByLanguageUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _isMenuExpanded = MutableStateFlow(false)
    val isMenuExpanded: StateFlow<Boolean> = _isMenuExpanded


    fun toggleSearch() {
        _isSearching.value = !_isSearching.value
        if(!_isSearching.value){
            _searchQuery.value = "" // If searching is disabled, Then clear the search query
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setMenuExpanded(expanded: Boolean) {
        _isMenuExpanded.value = expanded
    }

    fun resetSearchState() {
        _isSearching.value = false
        _searchQuery.value = ""
    }


    // ----------------------------
    // UI State
    // ----------------------------

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    // ----------------------------
    // Filter Selections
    // ----------------------------

    private val selectedLanguage = MutableStateFlow<String?>(null)
    private val selectedCountry = MutableStateFlow<String?>(null)

    // ----------------------------
    // Paging Flows
    // ----------------------------

    /** Default: Fetch all radio stations */
    val radioStations: Flow<PagingData<RadioStation>> =
        fetchAllPagedStationsUseCase().cachedIn(viewModelScope)

    /** Countries list */
    val countries: Flow<PagingData<Country>> =
        fetchAllPagedCountriesUseCase().cachedIn(viewModelScope)

    /** Languages list */
    val languages: Flow<PagingData<Language>> =
        fetchAllPagedLanguagesUseCase().cachedIn(viewModelScope)

    /** Filter by language */
    val radioStationsByLanguage: StateFlow<PagingData<RadioStation>> =
        selectedLanguage
            .filterNotNull()
            .flatMapLatest { language ->
                fetchAllPagedStationsByLanguageUseCase(language).cachedIn(viewModelScope)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    /** Filter by country */
    val radioStationsByCountry: StateFlow<PagingData<RadioStation>> =
        selectedCountry
            .filterNotNull()
            .flatMapLatest { country ->
                fetchAllPagedStationsByCountryUseCase(country).cachedIn(viewModelScope)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    /** Combined filter: country + language (if needed) */
    val filteredStations: StateFlow<PagingData<RadioStation>> =
        combine(selectedLanguage, selectedCountry) { lang, country ->
            lang to country
        }.flatMapLatest { (lang, country) ->
            when {
                lang != null -> fetchAllPagedStationsByLanguageUseCase(lang)
                country != null -> fetchAllPagedStationsByCountryUseCase(country)
                else -> fetchAllPagedStationsUseCase()
            }.cachedIn(viewModelScope)
        }.stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // ----------------------------
    // UI Event Handlers
    // ----------------------------

    fun onLanguageSelected(language: String) {
        selectedLanguage.value = language
    }

    fun onCountrySelected(country: String) {
        selectedCountry.value = country
    }

    fun clearLanguageSelection() {
        selectedLanguage.value = null
    }

    fun clearCountrySelection() {
        selectedCountry.value = null
    }
}

// ----------------------------
// UI State Sealed Class
// ----------------------------

sealed class UiState {
    data object Loading: UiState()
    data class Success(val data: PagingData<RadioStation>) : UiState()
    data class Error(val error: DataError) : UiState()
}