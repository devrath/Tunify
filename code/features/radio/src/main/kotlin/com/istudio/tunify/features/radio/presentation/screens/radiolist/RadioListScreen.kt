@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import androidx.compose.foundation.lazy.grid.items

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
            LazyVerticalGrid(
                // Defines the grid structure. It will create as many columns as can fit,
                // ensuring each column is at least 160.dp wide. This makes it responsive.
                columns = GridCells.Adaptive(minSize = 160.dp),

                // Optional: Add padding around the entire grid.
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),

                // Optional: Add spacing between grid items vertically.
                verticalArrangement = Arrangement.spacedBy(16.dp),

                // Optional: Add spacing between grid items horizontally.
                horizontalArrangement = Arrangement.spacedBy(16.dp),

                modifier = Modifier.fillMaxSize()
            ) {
                items(stations) { station ->
                    // Use the immersive grid card for a better visual fit in a grid.
                    RadioStationGridCard(
                        stationName = station.name,
                        stationIconUrl = station.favicon,
                        onClick = { onStationClick(station) }
                    )
                }
            }
        }
    }
}