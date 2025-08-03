package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioListCardContainer
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListRetry

@Composable
fun RadioListLanguageScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    language: String,
    isBuffering: Boolean,
    isPlaying: Boolean,
    currentPlayingStation: RadioStation?,
    onStationClick: (RadioStation) -> Unit
) {
    // Trigger loading for selected language
    LaunchedEffect(language) {
        viewModel.onLanguageSelected(language)
    }

    val radioStations: LazyPagingItems<RadioStation> =
        viewModel.radioStationsByLanguage.collectAsLazyPagingItems()

    when (val state = radioStations.loadState.refresh) {
        is LoadState.Loading -> {
            TunifyLoader()
        }

        is LoadState.Error -> {
            TunifyErrorScreen(message = state.error.localizedMessage ?: "Unknown error") {
                radioStations.retry()
            }
        }

        is LoadState.NotLoading -> {
            if (radioStations.itemCount == 0) {
                // ✅ Show empty state when list is empty
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No stations available for \"$language\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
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

                    if (radioStations.loadState.append is LoadState.Loading) {
                        item {
                            RadioListCardContainer(
                                onClick = {},
                                content = { RadioStationListLoader() }
                            )
                        }
                    }

                    if (radioStations.loadState.append is LoadState.Error) {
                        val message =
                            (radioStations.loadState.append as LoadState.Error).error.localizedMessage
                        item {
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
