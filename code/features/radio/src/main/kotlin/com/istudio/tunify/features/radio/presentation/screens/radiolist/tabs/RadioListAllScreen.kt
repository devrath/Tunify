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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.model.helpers.InitialScreenStates
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.core.presentation.ui.TunifyNoConnectivity
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.data.mappers.toUiError
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.NoCountries
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.NoStations
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioListCardContainer
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListRetry

@Composable
fun RadioListAllScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    isBuffering: Boolean,
    isPlaying: Boolean,
    currentPlayingStation: RadioStation?,
    onStationClick: (RadioStation) -> Unit,
    initialScreenStates: (InitialScreenStates) -> Unit
) {
    val radioStations: LazyPagingItems<RadioStation> = viewModel.radioStations.collectAsLazyPagingItems()
    val isOnline = viewModel.online.collectAsState().value
    val radioStationsCount = radioStations.itemCount
    val hasItems = radioStationsCount > 0
    val isInitialLoading = radioStations.loadState.refresh is LoadState.Loading

    // Auto-retry when back online (useful if we started offline with an empty DB)
    LaunchedEffect(isOnline) {
        // Retry only when we have no items to show & connectivity gets available
        if (isOnline && !hasItems) radioStations.retry()
    }

    // Offline + no cache: show connectivity error immediately
    if (!isOnline && !hasItems && !isInitialLoading) {
        initialScreenStates(InitialScreenStates().offlineState())
        TunifyNoConnectivity(onRetry = { radioStations.retry() })
        return
    }

    when (val state = radioStations.loadState.refresh) {
        is LoadState.Loading -> {
            initialScreenStates(InitialScreenStates().loadingState())
            TunifyLoader()
        }

        is LoadState.Error -> {
            initialScreenStates(InitialScreenStates().errorState())
            val ui = state.error.toUiError(LocalContext.current)
            TunifyErrorScreen(
                title = stringResource(id = R.string.str_something_went_wrong),
                message = ui.message,
                errorCode = ui.code,
                details = ui.details,
                onRetryAction = {
                    radioStations.retry()
                }
            )
        }

        is LoadState.NotLoading -> {
            initialScreenStates(InitialScreenStates().successState())
            if(radioStations.itemCount==0){
                NoStations(modifier)
            }else{
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = modifier
                        .fillMaxSize()
                        .background(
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