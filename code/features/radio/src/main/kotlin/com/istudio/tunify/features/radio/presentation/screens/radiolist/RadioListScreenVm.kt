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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class RadioListScreenVm @Inject constructor(
    private val fetchAllPagedStationsUseCase: FetchAllPagedStationsUseCase,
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

    // New variable to track the selected tab
    private val _selectedTab = MutableStateFlow(0) // Default to the first tab
    val selectedTab: StateFlow<Int> = _selectedTab

    fun onTabSelected(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun toggleSearch() {
        _isSearching.value = !_isSearching.value
        if(!_isSearching.value){
            _searchQuery.value = "" // If searching is disabled, Then clear the search query
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        invokeSearch()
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

    /**************************** Default: Fetch all radio stations *******************************/
    // State to track if a manual fetch is being triggered
    private val _manualAllStationsFetchTrigger = MutableStateFlow(false)

    // Radio stations data flow (default and manual fetching logic combined)
    val radioStations: Flow<PagingData<RadioStation>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            fetchAllPagedStationsUseCase(query) // Fetch stations based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            // Reset the manual fetch trigger once data is fetched
            _manualAllStationsFetchTrigger.value = false
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // Method to trigger manual fetch
    private fun fetchRadioStations() {
        _manualAllStationsFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Default: Fetch all radio stations *******************************/


    /**************************** Default: Fetch all Countries ************************************/
    // State to track if a manual fetch is being triggered
    private val _manualCountriesFetchTrigger = MutableStateFlow(false)

    // Countries data flow (default and manual fetching logic combined)
    val countries: Flow<PagingData<Country>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            fetchAllPagedCountriesUseCase(query) // Fetch stations based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            // Reset the manual fetch trigger once data is fetched
            _manualCountriesFetchTrigger.value = false
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    private fun fetchCountries() {
        _manualCountriesFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Default: Fetch all Countries ************************************/

    /**************************** Default: Fetch all Languages ************************************/
    // State to track if a manual fetch is being triggered
    private val _manualLanguageFetchTrigger = MutableStateFlow(false)

    // Languages data flow (default and manual fetching logic combined)
    val languages: Flow<PagingData<Language>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            fetchAllPagedLanguagesUseCase(query) // Fetch languages based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            // Reset the manual fetch trigger once data is fetched
            _manualLanguageFetchTrigger.value = false
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    private fun fetchLanguages() {
        _manualLanguageFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Default: Fetch all Languages ************************************/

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

    private fun invokeSearch() {
        _uiState.value = UiState.Loading
        when (selectedTab.value) {
            0 -> {
                fetchRadioStations()
            }
            1 -> {
                fetchCountries()
            }
            2 -> {
                fetchLanguages()
            }
        }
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

sealed class RadioTab {
    data class Tab(val position: Int, val name: String) : RadioTab()
}