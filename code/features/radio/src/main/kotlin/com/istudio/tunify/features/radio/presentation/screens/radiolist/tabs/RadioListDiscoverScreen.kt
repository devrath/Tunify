@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.common.error.AppErrorException
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.data.mappers.toUiError
import com.istudio.tunify.features.radio.presentation.screens.radiolist.DiscoverMode
import com.istudio.tunify.features.radio.presentation.screens.radiolist.DiscoverScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.NoStations
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioListCardContainer
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListCard
import java.util.Locale

@Composable
fun RadioListDiscoverScreen(
    modifier: Modifier = Modifier,
    viewModel: DiscoverScreenVm,
    isBuffering: Boolean,
    isPlaying: Boolean,
    currentPlayingStation: RadioStation?,
    onStationClick: (RadioStation) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DiscoverModeRow(
            mode = state.mode,
            onModeSelected = viewModel::onModeSelected
        )

        if (state.tags.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedTag == null,
                        onClick = { viewModel.onTagSelected(null) },
                        label = { Text(stringResource(R.string.str_genre_all)) }
                    )
                }
                items(state.tags, key = { it.name }) { tag ->
                    FilterChip(
                        selected = state.selectedTag == tag.name,
                        onClick = { viewModel.onTagSelected(tag.name) },
                        label = {
                            Text(
                                tag.name.replaceFirstChar {
                                    it.titlecase(Locale.getDefault())
                                }
                            )
                        }
                    )
                }
            }
        }

        val error = state.error
        when {
            state.isLoading -> TunifyLoader()

            error != null -> {
                val ui = AppErrorException(error).toUiError(LocalContext.current)
                TunifyErrorScreen(
                    title = stringResource(id = R.string.str_something_went_wrong),
                    message = ui.message,
                    errorCode = ui.code,
                    details = ui.details,
                    onRetryAction = viewModel::retry
                )
            }

            state.stations.isEmpty() -> NoStations(modifier)

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        count = state.stations.size,
                        key = { index -> state.stations[index].id }
                    ) { index ->
                        val station = state.stations[index]
                        val isCurrentPlaying =
                            (station.id == currentPlayingStation?.id) && isPlaying
                        val metaText = when (state.mode) {
                            DiscoverMode.TRENDING -> stringResource(
                                R.string.str_plays_count, formatCompactCount(station.clickCount)
                            )
                            DiscoverMode.TOP_VOTED -> stringResource(
                                R.string.str_votes_count, formatCompactCount(station.votes)
                            )
                        }

                        RadioListCardContainer(
                            onClick = { onStationClick(station) },
                            content = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .padding(start = 16.dp)
                                            .width(28.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        RadioStationListCard(
                                            stationName = station.name,
                                            stationIconUrl = station.favicon,
                                            countryName = station.country,
                                            metaText = metaText,
                                            modifier = Modifier.padding(end = 16.dp),
                                            isPlaying = isCurrentPlaying
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverModeRow(
    mode: DiscoverMode,
    onModeSelected: (DiscoverMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = mode == DiscoverMode.TRENDING,
            onClick = { onModeSelected(DiscoverMode.TRENDING) },
            label = { Text(stringResource(R.string.str_trending)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Whatshot,
                    contentDescription = null,
                    modifier = Modifier.width(18.dp)
                )
            }
        )
        FilterChip(
            selected = mode == DiscoverMode.TOP_VOTED,
            onClick = { onModeSelected(DiscoverMode.TOP_VOTED) },
            label = { Text(stringResource(R.string.str_top_voted)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.ThumbUp,
                    contentDescription = null,
                    modifier = Modifier.width(18.dp)
                )
            }
        )
    }
}

/** 1234 -> "1.2K", 5678901 -> "5.7M" — keeps list metadata short. */
private fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", count / 1_000f)
    else -> count.toString()
}
