package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.data.mappers.toUiError
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioListCountriesScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    country: String,
    isBuffering: Boolean,
    isPlaying: Boolean,
    currentPlayingStation: RadioStation?,
    onStationClick: (RadioStation) -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(country) {
        viewModel.onCountrySelected(country)
    }

    val radioStations: LazyPagingItems<RadioStation> =
        viewModel.radioStationsByCountry.collectAsLazyPagingItems()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShareLocation,
                            contentDescription = "Countries",
                            modifier = Modifier.padding(end = 8.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = country.replaceFirstChar { it.uppercaseChar() },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = radioStations.loadState.refresh) {
            is LoadState.Loading -> {
                TunifyLoader()
            }

            is LoadState.Error -> {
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
                if (radioStations.itemCount == 0) {
                    Box(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No stations available for \"$country\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            top = innerPadding.calculateTopPadding() + 16.dp,
                            bottom = 16.dp
                        ),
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
}
