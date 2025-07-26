package com.istudio.tunify.features.radio.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.istudio.tunify.features.radio.presentation.composables.RadioStationCard
import androidx.compose.foundation.lazy.items

@Composable
fun RadioMainScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel: RadioMainScreenVm = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is UiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Error -> {
            val error = (uiState as UiState.Error).error
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Something went wrong: $error",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        is UiState.Success -> {
            val stations = (uiState as UiState.Success).countries
            LazyColumn(
                modifier = modifier.fillMaxSize()
            ) {
                items(stations) { station ->
                    RadioStationCard(
                        stationName = station.name,
                        countryName = station.country,
                        stationIconUrl = station.favicon,
                        onClick = {
                            // TODO: Navigate or Play
                        }
                    )
                }
            }
        }
    }
}