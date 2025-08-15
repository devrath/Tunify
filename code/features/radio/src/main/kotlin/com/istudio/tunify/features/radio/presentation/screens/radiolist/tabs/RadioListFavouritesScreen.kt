@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioListCardContainer
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListRetry

@Composable
fun RadioListFavouritesScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    isBuffering: Boolean,
    isPlaying: Boolean,
    currentPlayingStation: RadioStation?,
    onStationClick: (RadioStation) -> Unit,
    areStationsLoading: (Boolean) -> Unit
) {
    val radioStations: LazyPagingItems<RadioStation> =
        viewModel.favouriteRadioStations.collectAsLazyPagingItems()

    when (val state = radioStations.loadState.refresh) {
        is LoadState.Loading -> {
            areStationsLoading(true)
            TunifyLoader()
        }

        is LoadState.Error -> {
            areStationsLoading(false)
            TunifyErrorScreen(message = state.error.localizedMessage ?: "Unknown error") {
                areStationsLoading(true)
                radioStations.retry()
            }
        }

        is LoadState.NotLoading -> {
            areStationsLoading(false)
            LazyColumn(
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier.fillMaxSize().background(
                    MaterialTheme.colorScheme.background
                )
            ) {
                items(
                    count = radioStations.itemCount,
                    key = radioStations.itemKey { it.id }
                ) { index ->

                    val station = radioStations[index]
                    val isCurrentPlaying = (station?.id == currentPlayingStation?.id) && isPlaying
                    val isCurrentBuffering = (station?.id == currentPlayingStation?.id) && isBuffering

                    if (station != null) {
                        RadioListCardContainer(
                            onClick = { onStationClick(station) },
                            content = {
                                RadioStationListCard(
                                    stationName = station.name,
                                    stationIconUrl = station.favicon,
                                    countryName = station.country,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    isPlaying = isCurrentPlaying
                                )
                            }
                        )
                    }
                }

                // Show loader at the bottom if appending
                if (radioStations.loadState.append is LoadState.Loading) {
                    item {
                        RadioListCardContainer(
                            onClick = {  },
                            content = { RadioStationListLoader() }
                        )
                    }
                }

                // Show retry at bottom if appending failed
                if (radioStations.loadState.append is LoadState.Error) {
                    item {
                        val message =
                            (radioStations.loadState.append as LoadState.Error).error.localizedMessage
                        RadioListCardContainer(
                            onClick = { radioStations.retry() },
                            content = {
                                RadioStationListRetry(message = message ?: "Failed to load more")
                            }
                        )
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun RadioStationListRetryPreview() {
    MaterialTheme {
        RadioListCardContainer(
            onClick = {  },
            content = {
                RadioStationListRetry(message = "Failed to load more")
            }
        )
    }
}

@ThemePreviews
@Composable
private fun RadioStationListRowPreview() {
    MaterialTheme {
        RadioListCardContainer(
            onClick = {  },
            content = {
                RadioStationListCard(
                    stationName = "Station Name",
                    stationIconUrl = "",
                    countryName = "Country Name",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        )
    }
}