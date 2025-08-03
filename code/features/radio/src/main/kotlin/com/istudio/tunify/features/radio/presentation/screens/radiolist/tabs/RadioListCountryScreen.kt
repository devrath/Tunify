package com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.CountryCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioListCardContainer
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListRetry

@Composable
fun RadioListCountryScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    onCountryClick: (Country) -> Unit
) {
    val countries: LazyPagingItems<Country> =
        viewModel.countries.collectAsLazyPagingItems()

    when (val state = countries.loadState.refresh) {
        is LoadState.Loading -> {
            TunifyLoader()
        }

        is LoadState.Error -> {
            TunifyErrorScreen(message = state.error.localizedMessage ?: "Unknown error") {
                countries.retry()
            }
        }

        is LoadState.NotLoading -> {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier.fillMaxSize().background(
                    MaterialTheme.colorScheme.background
                )
            ) {
                items(
                    count = countries.itemCount,
                    key = countries.itemKey { it.countryCode }
                ) { index ->

                    val country = countries[index]

                    if (country != null) {
                        RadioListCardContainer(
                            onClick = { onCountryClick(country) },
                            content = {
                                CountryCard(country = country)
                            }
                        )
                    }
                }

                // Show loader at the bottom if appending
                if (countries.loadState.append is LoadState.Loading) {
                    item {
                        RadioListCardContainer(
                            onClick = {  },
                            content = { RadioStationListLoader() }
                        )
                    }
                }

                // Show retry at bottom if appending failed
                if (countries.loadState.append is LoadState.Error) {
                    item {
                        val message =
                            (countries.loadState.append as LoadState.Error).error.localizedMessage
                        RadioListCardContainer(
                            onClick = { countries.retry() },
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