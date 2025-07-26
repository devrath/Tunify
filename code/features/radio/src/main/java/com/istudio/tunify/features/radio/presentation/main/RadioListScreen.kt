@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.main

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.istudio.tunify.features.radio.presentation.composables.RadioStationCard
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader

@Composable
fun RadioListScreen(
    modifier: Modifier = Modifier,
    onStationClick : (RadioStation) -> Unit
) {
    val viewModel: RadioMainScreenVm = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is UiState.Loading -> TunifyLoader()

        is UiState.Error -> {
            val error = (uiState as UiState.Error).error.toString()
            TunifyErrorScreen(message = error) {
                viewModel.initialize()
            }
        }

        is UiState.Success -> {
            val stations = (uiState as UiState.Success).countries
            LazyColumn {
                items(stations) { station ->
                    RadioStationCard(
                        stationName = station.name,
                        countryName = station.country,
                        stationIconUrl = station.favicon,
                        onClick = { onStationClick(station) }
                    )
                }
            }
        }
    }
}