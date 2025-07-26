@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.istudio.tunify.features.radio.presentation.composables.RadioStationCard
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.presentation.composables.CompactPlayerBar
import com.istudio.tunify.features.radio.presentation.composables.FullPlayerContent
import kotlinx.coroutines.launch

@Composable
fun RadioMainScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel: RadioMainScreenVm = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberBottomSheetScaffoldState()
    val coroutineScope = rememberCoroutineScope()
    var selectedStation by remember { mutableStateOf<RadioStation?>(null) }

    BottomSheetScaffold(
        scaffoldState = sheetState,
        sheetPeekHeight = if (selectedStation != null) 64.dp else 0.dp,
        sheetContent = {
            selectedStation?.let { station ->
                FullPlayerContent(
                    station = station,
                    onClose = {
                        coroutineScope.launch {
                            selectedStation = null
                            sheetState.bottomSheetState.partialExpand()
                        }
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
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
                                onClick = {
                                    selectedStation = station
                                    coroutineScope.launch {
                                        sheetState.bottomSheetState.expand()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Compact mini player
            if ( selectedStation != null &&
                sheetState.bottomSheetState.currentValue == SheetValue.PartiallyExpanded) {
                CompactPlayerBar(
                    station = selectedStation!!,
                    onExpand = {
                        coroutineScope.launch { sheetState.bottomSheetState.expand() }
                    },
                    onClose = {
                        coroutineScope.launch {
                            selectedStation = null
                            sheetState.bottomSheetState.partialExpand()
                        }
                    }
                )
            }
        }
    }
}