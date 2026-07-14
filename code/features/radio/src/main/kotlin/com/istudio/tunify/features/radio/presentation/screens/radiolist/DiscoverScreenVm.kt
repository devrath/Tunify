package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.model.Tag
import com.istudio.tunify.features.radio.domain.FetchStationsByTagUseCase
import com.istudio.tunify.features.radio.domain.FetchTagsUseCase
import com.istudio.tunify.features.radio.domain.FetchTopVotedStationsUseCase
import com.istudio.tunify.features.radio.domain.FetchTrendingStationsUseCase
import com.istudio.tunify.features.radio.domain.UpdateFavouriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Which API ranking the Discover tab is showing:
 * [TRENDING] -> most clicked stations, [TOP_VOTED] -> most voted stations.
 */
enum class DiscoverMode { TRENDING, TOP_VOTED }

data class DiscoverUiState(
    val mode: DiscoverMode = DiscoverMode.TRENDING,
    val tags: List<Tag> = emptyList(),
    val selectedTag: String? = null,
    val stations: List<RadioStation> = emptyList(),
    val isLoading: Boolean = true,
    val error: AppError? = null
)

@HiltViewModel
class DiscoverScreenVm @Inject constructor(
    private val fetchTrendingStationsUseCase: FetchTrendingStationsUseCase,
    private val fetchTopVotedStationsUseCase: FetchTopVotedStationsUseCase,
    private val fetchTagsUseCase: FetchTagsUseCase,
    private val fetchStationsByTagUseCase: FetchStationsByTagUseCase,
    private val updateFavouriteUseCase: UpdateFavouriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadTags()
        loadStations()
    }

    fun onModeSelected(mode: DiscoverMode) {
        if (_uiState.value.mode == mode) return
        _uiState.update { it.copy(mode = mode) }
        loadStations()
    }

    fun onTagSelected(tag: String?) {
        if (_uiState.value.selectedTag == tag) return
        _uiState.update { it.copy(selectedTag = tag) }
        loadStations()
    }

    fun retry() {
        if (_uiState.value.tags.isEmpty()) loadTags()
        loadStations()
    }

    fun onFavouriteChange(isFavourite: Boolean, radioStation: RadioStation) {
        viewModelScope.launch {
            updateFavouriteUseCase(isFavourite, radioStation)
            _uiState.update { state ->
                state.copy(
                    stations = state.stations.map { station ->
                        if (station.id == radioStation.id) {
                            station.copy(isFavourite = isFavourite)
                        } else {
                            station
                        }
                    }
                )
            }
        }
    }

    private fun loadStations() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val state = _uiState.value
            val result = when {
                state.selectedTag != null -> fetchStationsByTagUseCase(
                    tag = state.selectedTag,
                    orderByVotes = state.mode == DiscoverMode.TOP_VOTED
                )
                state.mode == DiscoverMode.TOP_VOTED -> fetchTopVotedStationsUseCase()
                else -> fetchTrendingStationsUseCase()
            }

            when (result) {
                is DataResult.Success -> _uiState.update {
                    it.copy(isLoading = false, stations = result.data, error = null)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    private fun loadTags() {
        viewModelScope.launch {
            when (val result = fetchTagsUseCase()) {
                is DataResult.Success -> _uiState.update { it.copy(tags = result.data) }
                // Genre chips are an enhancement; the ranked list is still
                // usable without them, so tag failures stay silent.
                is DataResult.Error -> Unit
            }
        }
    }
}
