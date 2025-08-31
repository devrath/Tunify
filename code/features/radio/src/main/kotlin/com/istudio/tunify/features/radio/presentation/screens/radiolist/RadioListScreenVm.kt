package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.istudio.tunify.core.common.TunifyConstants.SEARCH_QUERY_DEBOUNCE_TIME_MILLIS
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.domain.FetchAllFavouritesPagedStationsUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedCountriesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedLanguagesUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByCountryUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByLanguageUseCase
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsUseCase
import com.istudio.tunify.features.radio.domain.UpdateFavouriteUseCase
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
import kotlinx.coroutines.flow.flowOf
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
    private val fetchAllFavouritesPagedStationsUseCase: FetchAllFavouritesPagedStationsUseCase,
    private val fetchAllPagedCountriesUseCase: FetchAllPagedCountriesUseCase,
    private val fetchAllPagedLanguagesUseCase: FetchAllPagedLanguagesUseCase,
    private val fetchAllPagedStationsByLanguageUseCase: FetchAllPagedStationsByLanguageUseCase,
    private val fetchAllPagedStationsByCountryUseCase: FetchAllPagedStationsByCountryUseCase,
    private val updateFavouriteUseCase: UpdateFavouriteUseCase,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    /**************************** Mutable States *********************************************/
    // Search State
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Menu State
    private val _isMenuExpanded = MutableStateFlow(false)
    val isMenuExpanded: StateFlow<Boolean> = _isMenuExpanded

    // Tab Selection State
    private val _selectedTab = MutableStateFlow(0) // Default to the first tab
    private val selectedTab: StateFlow<Int> = _selectedTab

    // Filter Selections (Language & Country)
    private val selectedLanguage = MutableStateFlow<String?>(null)
    private val selectedCountry = MutableStateFlow<String?>(null)

    private val _online: StateFlow<Boolean> = networkMonitor.isOnline.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = networkMonitor.isConnected()
    )
    val online: StateFlow<Boolean> get() = _online
    /**************************** Mutable States *********************************************/

    /**************************** UI State Methods *******************************************/
    // Method to toggle search functionality
    fun toggleSearch() {
        _isSearching.value = !_isSearching.value
        if (!_isSearching.value) {
            _searchQuery.value = "" // Clear search query if search is toggled off
        }
    }

    // Update search query and invoke search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        invokeSearch()
    }

    // Set the menu state (expanded or collapsed)
    fun setMenuExpanded(expanded: Boolean) {
        _isMenuExpanded.value = expanded
    }

    // Reset the search state
    fun resetSearchState() {
        _isSearching.value = false
        _searchQuery.value = ""
    }

    // Handle tab selection
    fun onTabSelected(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    // Handle language selection
    fun onLanguageSelected(language: String) {
        selectedLanguage.value = language
    }

    // Handle country selection
    fun onCountrySelected(country: String) {
        selectedCountry.value = country
    }

    /**************************** UI State Methods *******************************************/

    /**************************** Search Logic (Fetch Data) *********************************/
    // Method to invoke the search based on the current tab
    private fun invokeSearch() {
        when (selectedTab.value) {
            0 -> fetchRadioStations() // Fetch all radio stations
            1 -> fetchCountries()     // Fetch countries
            2 -> fetchLanguages()     // Fetch languages
            3 -> fetchFavouriteRadioStations() // Fetch all favourite radio stations
        }
    }
    /**************************** Search Logic (Fetch Data) *********************************/

    /**************************** Radio Stations Logic *************************************/
    // State to track if a manual fetch for radio stations is triggered
    private val _manualAllStationsFetchTrigger = MutableStateFlow(false)

    // Radio stations data flow (with debounce for search query)
    val radioStations: Flow<PagingData<RadioStation>> =
        _searchQuery
            .debounce(SEARCH_QUERY_DEBOUNCE_TIME_MILLIS)
            .flatMapLatest { query -> fetchAllPagedStationsUseCase(query) }
            .cachedIn(viewModelScope)
            .onEach {
                _manualAllStationsFetchTrigger.value = false // Reset
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = PagingData.empty()
            )

    // Method to trigger manual fetch for radio stations
    private fun fetchRadioStations() {
        _manualAllStationsFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Radio Stations Logic *************************************/

    /**************************** Favourite Radio Stations Logic *********************************/
    // State to track if a manual fetch for radio stations is triggered
    private val _manualFavouritesStationsFetchTrigger = MutableStateFlow(false)

    // Radio stations data flow (with debounce for search query)
    val favouriteRadioStations: Flow<PagingData<RadioStation>> = _searchQuery
        .debounce(SEARCH_QUERY_DEBOUNCE_TIME_MILLIS) // Debounce the search query to limit the frequency of data fetches
        .flatMapLatest { query ->
            fetchAllFavouritesPagedStationsUseCase(query) // Fetch stations based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            _manualFavouritesStationsFetchTrigger.value = false // Reset the manual fetch trigger once data is fetched
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // Method to trigger manual fetch for radio stations
    private fun fetchFavouriteRadioStations() {
        _manualFavouritesStationsFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Favourite Radio Stations Logic **********************************/

    /**************************** Countries Logic ******************************************/
    // State to track if a manual fetch for countries is triggered
    private val _manualCountriesFetchTrigger = MutableStateFlow(false)

    // Countries data flow (with debounce for search query)
    val countries: Flow<PagingData<Country>> = _searchQuery
        .debounce(SEARCH_QUERY_DEBOUNCE_TIME_MILLIS) // Debounce the search query to limit the frequency of data fetches
        .flatMapLatest { query ->
            fetchAllPagedCountriesUseCase(query) // Fetch countries based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            _manualCountriesFetchTrigger.value = false // Reset the manual fetch trigger once data is fetched
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // Method to trigger manual fetch for countries
    private fun fetchCountries() {
        _manualCountriesFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Countries Logic ******************************************/

    /**************************** Languages Logic ******************************************/
    // State to track if a manual fetch for languages is triggered
    private val _manualLanguageFetchTrigger = MutableStateFlow(false)

    // Languages data flow (with debounce for search query)
    val languages: Flow<PagingData<Language>> = _searchQuery
        .debounce(300) // Debounce the search query to limit the frequency of data fetches
        .flatMapLatest { query ->
            fetchAllPagedLanguagesUseCase(query) // Fetch languages based on search query
        }
        .cachedIn(viewModelScope)
        .onEach {
            _manualLanguageFetchTrigger.value = false // Reset the manual fetch trigger once data is fetched
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // Method to trigger manual fetch for languages
    private fun fetchLanguages() {
        _manualLanguageFetchTrigger.value = true // Trigger manual fetch
    }
    /**************************** Languages Logic ******************************************/

    /**************************** Filtered Data Logic *************************************/
    // Filtered radio stations based on language selection
    val radioStationsByLanguage: StateFlow<PagingData<RadioStation>> =
        selectedLanguage
            .filterNotNull() // Ensure language is selected
            .flatMapLatest { language ->
                fetchAllPagedStationsByLanguageUseCase(language).cachedIn(viewModelScope)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    // Filtered radio stations based on country selection
    val radioStationsByCountry: StateFlow<PagingData<RadioStation>> =
        selectedCountry
            .filterNotNull() // Ensure country is selected
            .flatMapLatest { country ->
                fetchAllPagedStationsByCountryUseCase(country).cachedIn(viewModelScope)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())
    /**************************** Filtered Data Logic *************************************/

    /**************************** Other use cases *****************************************/
    fun onFavouriteChange(isFavourite: Boolean, radioStation: RadioStation) = viewModelScope.launch {
        updateFavouriteUseCase(isFavourite, radioStation)
    }
    /**************************** Other use cases *****************************************/
}