package com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.data.mappers.toUiError
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.CountryCard
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.LanguageCard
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
            val ui = state.error.toUiError(LocalContext.current)
            TunifyErrorScreen(
                title = stringResource(id = R.string.str_something_went_wrong),
                message = ui.message,
                errorCode = ui.code,
                details = ui.details,
                onRetryAction = {
                    countries.retry()
                }
            )
        }

        is LoadState.NotLoading -> {
            if(countries.itemCount==0){
                NoCountries(modifier)
            }else{
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    items(
                        count = countries.itemCount,
                        key = countries.itemKey { it.countryCode },
                        contentType = countries.itemContentType { "country" }
                    ) { index ->
                        val country = countries[index]
                        if (country != null) {
                            CountryCard(
                                country = country,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f) // square grid item
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(12.dp)
                                    .clickable { onCountryClick(country) }
                            )
                        }
                    }

                    if (countries.loadState.append is LoadState.Loading) {
                        item(span = { GridItemSpan(3) }) {
                            RadioStationListLoader()
                        }
                    }

                    if (countries.loadState.append is LoadState.Error) {
                        item(span = { GridItemSpan(3) }) {
                            val message = (countries.loadState.append as LoadState.Error).error.localizedMessage
                            RadioStationListRetry(message = message ?: "Failed to load more")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoCountries(modifier: Modifier) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = stringResource(id = R.string.str_no_countries),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}